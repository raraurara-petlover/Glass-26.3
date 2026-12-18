package me.ichun.mods.glass.client.portal;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import me.ichun.mods.glass.GeneralLaymansAestheticSpyingScreen;
import me.ichun.mods.glass.client.core.EventHandlerClient;
import me.ichun.mods.glass.client.core.IrisCompat;
import me.ichun.mods.glass.client.sound.SoundGlassAmbience;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassBase;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.TextureFilteringMethod;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Vector4f;

/**
 * Renders each active channel's remote view into its own texture, ahead of the main frame.
 *
 * 26.x splits a frame into extract (game state -> GameRenderState) and render (GameRenderState -> GPU).
 * RenderFrameEvent.Pre fires after the main extract and just before GameRenderer.render(), so a feed pass is:
 *   1. swap the camera entity for a dummy placed at the remote location,
 *   2. GameRenderer.update + extract (builds the remote camera's state),
 *   3. GameRenderer.renderLevel() into the main target, copy the result into the feed's target,
 *   4. restore the real camera entity and extract again so the main frame is built from the real camera.
 * This is the same call sequence vanilla uses for panorama screenshots (Minecraft#grabPanoramixScreenshot).
 */
@EventBusSubscriber(
   modid = "generallaymansaestheticspyingscreen",
   value = {Dist.CLIENT}
)
public class FeedRenderManager {
   public static final int MAX_FEEDS_PER_FRAME = 4;
   /** True while a feed pass is extracting/rendering; renderers read it (at extract time) to avoid recursion. */
   public static boolean renderingFeed = false;
   public static float feedRoll = 0.0F;
   private static final HashMap<String, ChannelFeed> feeds = new HashMap<>();
   private static ArmorStand cameraDummy;
   private static long frameCounter;

   @SubscribeEvent
   public static void onRenderFramePre(RenderFrameEvent.Pre event) {
      Minecraft mc = Minecraft.getInstance();
      ++frameCounter;
      if (renderingFeed || mc.level == null || mc.player == null || !mc.isGameLoadFinished()) {
         return;
      }

      GameRenderState grs = mc.gameRenderer.gameRenderState();
      if (!grs.shouldRenderLevel) {
         return;
      }

      if (IrisCompat.shaderPackActive()) {
         // Iris would skip our feed pipeline anyway; don't pay for feed passes, and drop the textures.
         if (!feeds.isEmpty()) {
            releaseAll();
         }
         return;
      }

      ArrayList<String> candidates = new ArrayList<>();
      for(Map.Entry<String, HashSet<TileEntityGlassBase>> e : EventHandlerClient.activeGLASS.entrySet()) {
         for(TileEntityGlassBase base : e.getValue()) {
            if (base.active && base.lastDraw > 0) {
               candidates.add(e.getKey());
               break;
            }
         }
      }

      DeltaTracker delta = event.getPartialTick();
      int rendered = 0;
      for(String channel : candidates) {
         if (rendered >= MAX_FEEDS_PER_FRAME) {
            break;
         }

         TerminalPlacement placement = EventHandlerClient.getTerminalPlacement(channel);
         if (placement != null && placement.isValid()) {
            if (renderFeed(mc, channel, placement, delta)) {
               ++rendered;
            }
         }
      }

      Iterator<Map.Entry<String, ChannelFeed>> ite = feeds.entrySet().iterator();
      while(ite.hasNext()) {
         Map.Entry<String, ChannelFeed> e = ite.next();
         if (frameCounter - e.getValue().lastUseFrame > 600L) {
            e.getValue().close();
            ite.remove();
         }
      }

      if (rendered > 0) {
         // The feed passes overwrote the shared GameRenderState; rebuild it from the real camera.
         mc.gameRenderer.update(delta);
         mc.gameRenderer.extract(delta, true);
      }
   }

   private static boolean renderFeed(Minecraft mc, String channel, TerminalPlacement placement, DeltaTracker delta) {
      GameRenderer gr = mc.gameRenderer;
      RenderTarget main = gr.mainRenderTarget();
      ChannelFeed feed = feeds.computeIfAbsent(channel, (c) -> new ChannelFeed());
      feed.ensureSize(main.width, main.height);
      feed.lastUseFrame = frameCounter;

      float partialTick = delta.getGameTimeDeltaPartialTick(false);
      Entity viewEntity = mc.getCameraEntity() == null ? mc.player : mc.getCameraEntity();
      double eyeOffset = viewEntity.getEyeHeight();
      double ex = net.minecraft.util.Mth.lerp((double)partialTick, viewEntity.xo, viewEntity.getX());
      double ey = net.minecraft.util.Mth.lerp((double)partialTick, viewEntity.yo, viewEntity.getY()) + eyeOffset;
      double ez = net.minecraft.util.Mth.lerp((double)partialTick, viewEntity.zo, viewEntity.getZ());
      float yaw = viewEntity.getViewYRot(partialTick);
      float pitch = viewEntity.getViewXRot(partialTick);
      float[] appliedOffset = placement.transform.applyPositionalRotation(new float[]{(float)(ex - placement.masterCenter.x), (float)(ey - placement.masterCenter.y), (float)(ez - placement.masterCenter.z)});
      float[] appliedRotation = placement.transform.applyRotationalRotation(new float[]{yaw, pitch, 0.0F});
      double camX = placement.destCenter.x + (double)appliedOffset[0];
      double camEyeY = placement.destCenter.y + (double)appliedOffset[1];
      double camZ = placement.destCenter.z + (double)appliedOffset[2];
      float camYaw = yaw + appliedRotation[0];
      float camPitch = pitch + appliedRotation[1];

      if (cameraDummy == null || cameraDummy.level() != mc.level) {
         cameraDummy = new ArmorStand(mc.level, 0.0D, 0.0D, 0.0D);
      }

      ArmorStand dummy = cameraDummy;
      double feet = camEyeY - eyeOffset;
      dummy.snapTo(camX, feet, camZ, camYaw, camPitch);
      dummy.xo = camX;
      dummy.yo = feet;
      dummy.zo = camZ;
      dummy.yRotO = camYaw;
      dummy.xRotO = camPitch;
      dummy.setYHeadRot(camYaw);
      dummy.yHeadRotO = camYaw;

      boolean ok = false;
      Entity prevCamEntity = mc.getCameraEntity();
      renderingFeed = true;
      feedRoll = appliedRotation[2];

      try {
         mc.setCameraEntity(dummy);
         gr.update(delta);
         gr.extract(delta, true);

         GameRenderState grs = gr.gameRenderState();
         grs.levelRenderState.playerRenderState.reset(); // no first-person hand / screen effects in the feed
         refreshGlobals(gr, grs);

         RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(main.getColorTexture(), new Vector4f(0.0F, 0.0F, 0.0F, 1.0F), main.getDepthTexture(), 0.0);
         gr.renderLevel();
         feed.target.copyColorFrom(main);
         feed.ready = true;
         ok = true;
      } catch (Throwable t) {
         // A broken feed must never take the game down; drop it and keep rendering the world.
         feed.ready = false;
         if (!feedFailureLogged) {
            feedFailureLogged = true;
            org.apache.logging.log4j.LogManager.getLogger("GLASS").error("Feed render failed; disabling this feed for the frame", t);
         }
      } finally {
         renderingFeed = false;
         feedRoll = 0.0F;
         mc.setCameraEntity(prevCamEntity);
      }

      if (ok && !placement.playedAmbience) {
         placement.playedAmbience = true;
         mc.getSoundManager().play(new SoundGlassAmbience(GeneralLaymansAestheticSpyingScreen.SOUND_AMB.get(), SoundSource.BLOCKS, 0.015F, 0.6F, placement));
      }
      return ok;
   }

   private static boolean feedFailureLogged = false;

   /** Mirrors the Globals refresh at the top of GameRenderer.render() so the feed camera gets its own camera offset. */
   private static void refreshGlobals(GameRenderer gr, GameRenderState grs) {
      gr.globalSettingsUniform.update(
         grs.windowRenderState.width,
         grs.windowRenderState.height,
         grs.optionsRenderState.glintStrength,
         grs.levelRenderState.gameTime,
         grs.levelRenderState.worldPartialTicks,
         grs.optionsRenderState.menuBackgroundBlurriness,
         grs.levelRenderState.cameraRenderState.pos,
         grs.optionsRenderState.textureFiltering == TextureFilteringMethod.RGSS
      );
   }

   /** Fog colour of the camera currently being extracted (the feed camera, while a feed pass runs). */
   public static float[] currentFogColor() {
      CameraRenderState cs = Minecraft.getInstance().gameRenderer.gameRenderState().levelRenderState.cameraRenderState;
      if (cs != null && cs.fogData != null && cs.fogData.color != null) {
         Vector4f c = cs.fogData.color;
         return new float[]{c.x, c.y, c.z, 1.0F};
      }
      return new float[]{0.0F, 0.0F, 0.0F, 1.0F};
   }

   @SubscribeEvent
   public static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
      if (renderingFeed) {
         event.setRoll(feedRoll);
      }
   }

   public static ChannelFeed getReadyFeed(String channel) {
      ChannelFeed feed = feeds.get(channel);
      if (feed != null && feed.ready && feed.target != null) {
         feed.lastUseFrame = frameCounter;
         return feed;
      }
      return null;
   }

   public static void releaseFeed(String channel) {
      ChannelFeed feed = feeds.remove(channel);
      if (feed != null) {
         Minecraft.getInstance().execute(feed::close);
      }
   }

   public static void releaseAll() {
      for(ChannelFeed feed : feeds.values()) {
         Minecraft.getInstance().execute(feed::close);
      }

      feeds.clear();
      cameraDummy = null;
   }
}
