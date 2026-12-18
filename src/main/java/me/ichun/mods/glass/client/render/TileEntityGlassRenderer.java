package me.ichun.mods.glass.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import me.ichun.mods.glass.client.portal.ChannelFeed;
import me.ichun.mods.glass.client.portal.FeedRenderManager;
import me.ichun.mods.glass.common.block.BlockGlass;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassBase;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassMaster;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassWireless;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.crystal.EndCrystalModel;
import net.minecraft.client.renderer.entity.state.EndCrystalRenderState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public class TileEntityGlassRenderer<T extends TileEntityGlassBase> implements BlockEntityRenderer<T, GlassRenderState> {
   public static final Identifier ENDER_CRYSTAL_TEXTURES = Identifier.withDefaultNamespace("textures/entity/end_crystal/end_crystal.png");
   private static final float SIN_45 = (float)Math.sin((Math.PI / 4D));
   private static final float HALF_SIZE = 0.501F;
   private final EndCrystalModel crystalModel;

   public TileEntityGlassRenderer(BlockEntityRendererProvider.Context context) {
      // 26.3: the crystal is a nested model (outer_glass > inner_glass > cube) driven by EndCrystalModel#setupAnim.
      this.crystalModel = new EndCrystalModel(context.bakeLayer(ModelLayers.END_CRYSTAL));
   }

   @Override
   public GlassRenderState createRenderState() {
      return new GlassRenderState();
   }

   // ------------------------------------------------------------------ extract

   @Override
   public void extractRenderState(T te, GlassRenderState state, float partialTick, Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay crumbling) {
      BlockEntityRenderer.super.extractRenderState(te, state, partialTick, cameraPos, crumbling);
      Minecraft mc = Minecraft.getInstance();
      ClientLevel level = mc.level;

      te.lastDraw = 8; // marks this block as drawn this frame so its channel's feed gets rendered

      boolean isMaster = te instanceof TileEntityGlassMaster;
      TileEntityGlassMaster master = isMaster ? (TileEntityGlassMaster)te : null;

      if (isMaster) {
         state.kind = GlassRenderState.Kind.MASTER;
         state.placingFace = master.placingFace;
         state.beaconRotation = Mth.lerp(partialTick, master.rotationBeaconPrev, master.rotationBeacon);
         state.beacon = movingBlock(level, te.getBlockPos(), Blocks.BEACON.defaultBlockState());
      } else if (te instanceof TileEntityGlassWireless wireless) {
         state.kind = GlassRenderState.Kind.WIRELESS;
         state.crystalSpin = ((float)wireless.ticks + partialTick) * (1.2F + (float)wireless.users * 10.0F);
         if (state.crystal == null) {
            state.crystal = new EndCrystalRenderState();
         }
         // EndCrystalModel spins at ageInTicks * 3 degrees; keep the old spin rate (crystalSpin degrees).
         state.crystal.ageInTicks = state.crystalSpin / 3.0F;
         state.crystal.showsBottom = false;
         state.crystal.lightCoords = state.lightCoords;
      } else {
         state.kind = GlassRenderState.Kind.BASE;
      }

      state.feedFogPlanes = null;
      state.feedPlanes = null;
      state.feed = null;

      if (te.active) {
         if (FeedRenderManager.renderingFeed) {
            float[] fog = FeedRenderManager.currentFogColor();
            state.feedFogPlanes = planes(te, fog[0], fog[1], fog[2], 1.0F, 0.501, partialTick);
         } else {
            ChannelFeed feed = FeedRenderManager.getReadyFeed(te.channel);
            if (feed != null) {
               state.feed = feed;
               state.feedPlanes = feedPlanes(te);
            }
         }
      }

      double outerPush = isMaster && !master.wirelessPos.isEmpty() ? 0.501 : 0.502;
      state.outerPlanes = planes(te, 1.0F, 1.0F, 1.0F, -1.0F, outerPush, partialTick);
   }

   private static MovingBlockRenderState movingBlock(ClientLevel level, BlockPos pos, BlockState blockState) {
      MovingBlockRenderState s = new MovingBlockRenderState();
      s.randomSeedPos = pos;
      s.blockPos = pos;
      s.blockState = blockState;
      s.biome = level.getBiome(pos);
      s.cardinalLighting = level.cardinalLighting();
      s.lightEngine = level.getLightEngine();
      return s;
   }

   public static boolean faceHidden(TileEntityGlassBase te, Direction face) {
      BlockPos neighbour = te.getBlockPos().relative(face);
      return te.getLevel() != null && te.getLevel().getBlockState(neighbour).getBlock() instanceof BlockGlass;
   }

   private static boolean isWirelessFan(TileEntityGlassBase te) {
      return te instanceof TileEntityGlassMaster master && !master.wirelessPos.isEmpty() && master.setChannel.equalsIgnoreCase(master.channel);
   }

   /** The planes drawn over the world (colour/alpha as given; alpha == -1 means "compute the fade-out alpha"). */
   private static GlassRenderState.Planes planes(TileEntityGlassBase te, float r, float g, float b, float alpha, double pushback, float partialTick) {
      boolean calcAlpha = alpha == -1.0F;
      if (calcAlpha) {
         alpha = (float)Math.pow((double)Mth.clamp(((float)te.fadeoutTime - partialTick) / (float)TileEntityGlassBase.FADEOUT_TIME, 0.0F, 1.0F), 0.5D);
      }

      GlassRenderState.Planes p = new GlassRenderState.Planes();
      p.r = r;
      p.g = g;
      p.b = b;
      p.pushback = pushback;
      p.alpha = alpha;

      if (isWirelessFan(te)) {
         TileEntityGlassMaster master = (TileEntityGlassMaster)te;
         if (master.wirelessPos.size() == 1) {
            return p; // nothing to draw
         }

         Direction face = master.placingFace;
         int n = master.wirelessPos.size();
         p.stripPositions = new float[(n + 1) * 3];
         p.stripAlpha = new float[n + 1];
         p.stripPositions[0] = (float)((double)face.getStepX() * pushback);
         p.stripPositions[1] = (float)((double)face.getStepY() * pushback);
         p.stripPositions[2] = (float)((double)face.getStepZ() * pushback);
         p.stripAlpha[0] = alpha;

         for(int i = 0; i < n; ++i) {
            float vAlpha;
            if (master.active && master.wirelessTime > (i - 1) * TileEntityGlassBase.PROPAGATE_TIME) {
               vAlpha = calcAlpha ? (float)Math.pow((double)Mth.clamp(1.0F - ((float)master.wirelessTime + partialTick - (float)((i - 1) * TileEntityGlassBase.PROPAGATE_TIME)) / (float)TileEntityGlassBase.FADEOUT_TIME, 0.0F, 1.0F), 0.5D) : alpha;
            } else if (!master.active) {
               vAlpha = alpha;
            } else {
               vAlpha = 0.0F;
            }

            writeStripVertex(master, face, pushback, master.wirelessPos.get(i), p.stripPositions, (i + 1) * 3);
            p.stripAlpha[i + 1] = vAlpha;
         }

         return p;
      }

      for(Direction face : te.activeFaces) {
         if (!faceHidden(te, face)) {
            p.faces.add(face);
         }
      }
      return p;
   }

   /** Planes that show the remote feed: white, fully opaque (strip uses 0/1 per-vertex alpha for the staged reveal). */
   private static GlassRenderState.Planes feedPlanes(TileEntityGlassBase te) {
      GlassRenderState.Planes p = new GlassRenderState.Planes();
      p.pushback = 0.501;

      if (isWirelessFan(te)) {
         TileEntityGlassMaster master = (TileEntityGlassMaster)te;
         if (master.wirelessPos.size() > 1) {
            Direction face = master.placingFace;
            int n = master.wirelessPos.size();
            p.stripPositions = new float[(n + 1) * 3];
            p.stripAlpha = new float[n + 1];
            p.stripPositions[0] = (float)((double)face.getStepX() * p.pushback);
            p.stripPositions[1] = (float)((double)face.getStepY() * p.pushback);
            p.stripPositions[2] = (float)((double)face.getStepZ() * p.pushback);
            p.stripAlpha[0] = 1.0F;

            for(int i = 0; i < n; ++i) {
               writeStripVertex(master, face, p.pushback, master.wirelessPos.get(i), p.stripPositions, (i + 1) * 3);
               p.stripAlpha[i + 1] = master.wirelessTime > (i - 1) * TileEntityGlassBase.PROPAGATE_TIME ? 1.0F : 0.0F;
            }
         }
         return p;
      }

      for(Direction face : te.activeFaces) {
         if (!faceHidden(te, face)) {
            p.faces.add(face);
         }
      }
      return p;
   }

   private static void writeStripVertex(TileEntityGlassMaster master, Direction face, double pushback, BlockPos pos, float[] out, int at) {
      float pX = (float)((double)face.getStepX() * pushback * (face.getStepX() > 0 && pos.getX() > master.getBlockPos().getX() ? -1.0D : 1.0D));
      float pY = (float)((double)face.getStepY() * pushback * (face.getStepY() > 0 && pos.getY() > master.getBlockPos().getY() ? -1.0D : 1.0D));
      float pZ = (float)((double)face.getStepZ() * pushback * (face.getStepZ() > 0 && pos.getZ() > master.getBlockPos().getZ() ? -1.0D : 1.0D));
      out[at] = (float)(pos.getX() - master.getBlockPos().getX()) + pX;
      out[at + 1] = (float)(pos.getY() - master.getBlockPos().getY()) + pY;
      out[at + 2] = (float)(pos.getZ() - master.getBlockPos().getZ()) + pZ;
   }

   // ------------------------------------------------------------------ submit

   @Override
   public void submit(GlassRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
      pose.pushPose();
      pose.translate(0.5D, 0.5D, 0.5D);

      if (state.kind == GlassRenderState.Kind.MASTER) {
         pose.pushPose();
         float scale = 0.5F;
         Direction face = state.placingFace;
         if (face == Direction.DOWN) {
            pose.rotate(Axis.XP.rotationDegrees(180.0F));
         } else if (face.get2DDataValue() >= 0) {
            int horiOrient = face.get2DDataValue();
            pose.rotate(Axis.YP.rotationDegrees((float)(-horiOrient) * 90.0F));
            pose.rotate(Axis.XP.rotationDegrees(90.0F));
         }

         pose.rotate(Axis.YP.rotationDegrees(state.beaconRotation));
         pose.translate(-0.25D, -0.35D, -0.25D);
         pose.scale(scale, scale, scale);
         collector.submitMovingBlock(pose, state.beacon, 0);
         pose.popPose();
      } else if (state.kind == GlassRenderState.Kind.WIRELESS) {
         pose.pushPose();
         // The model's outer glass sits about 1 block above its origin (bobbing +-0.2); centre it near the block middle.
         pose.translate(0.0D, -0.45D, 0.0D);
         pose.scale(0.3F, 0.3F, 0.3F);
         collector.submitModel(this.crystalModel, state.crystal, pose, ENDER_CRYSTAL_TEXTURES, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
         pose.popPose();
      }

      if (state.feedFogPlanes != null) {
         drawPlanes(state.feedFogPlanes, pose, collector, GlassRenderTypes.planes(), GlassRenderTypes.planes());
      }

      if (state.feedPlanes != null && state.feed != null) {
         drawPlanes(state.feedPlanes, pose, collector, state.feed.opaqueType(), state.feed.blendType());
      }

      drawPlanes(state.outerPlanes, pose, collector, GlassRenderTypes.planes(), GlassRenderTypes.planes());
      pose.popPose();
   }

   /** Draws either the per-face quads (quadType) or the strip fan (stripType). */
   private static void drawPlanes(GlassRenderState.Planes p, PoseStack pose, SubmitNodeCollector collector, RenderType quadType, RenderType stripType) {
      if (p == null) {
         return;
      }

      if (p.stripPositions != null) {
         final float[] pos = p.stripPositions;
         final float[] a = p.stripAlpha;
         final float r = p.r;
         final float g = p.g;
         final float b = p.b;
         collector.submitCustomGeometry(pose, stripType, (pp, vc) -> {
            // GL triangle strip -> triangles (i, i+1, i+2) with alternating winding, each emitted as a degenerate quad.
            for(int i = 0; i + 2 < a.length; ++i) {
               int i0 = i;
               int i1 = (i & 1) == 0 ? i + 1 : i + 2;
               int i2 = (i & 1) == 0 ? i + 2 : i + 1;
               vertex(pp, vc, pos, a, i0, r, g, b);
               vertex(pp, vc, pos, a, i1, r, g, b);
               vertex(pp, vc, pos, a, i2, r, g, b);
               vertex(pp, vc, pos, a, i2, r, g, b);
            }
         });
         return;
      }

      for(Direction face : p.faces) {
         pose.pushPose();
         int horiOrient = (face.getAxis() == Direction.Axis.Y ? Direction.UP : face).getOpposite().get2DDataValue();
         pose.rotate(Axis.YP.rotationDegrees((face.get3DDataValue() > 0 ? 180.0F : 0.0F) + (float)(-horiOrient) * 90.0F));
         if (face.getAxis() == Direction.Axis.Y) {
            pose.rotate(Axis.XP.rotationDegrees(face == Direction.UP ? -90.0F : 90.0F));
         }

         pose.translate(0.0D, 0.0D, p.pushback);
         final float r = p.r;
         final float g = p.g;
         final float b = p.b;
         final float alpha = p.alpha;
         collector.submitCustomGeometry(pose, quadType, (pp, vc) -> {
            vc.addVertex(pp, -HALF_SIZE, HALF_SIZE, 0.0F).setColor(r, g, b, alpha);
            vc.addVertex(pp, -HALF_SIZE, -HALF_SIZE, 0.0F).setColor(r, g, b, alpha);
            vc.addVertex(pp, HALF_SIZE, -HALF_SIZE, 0.0F).setColor(r, g, b, alpha);
            vc.addVertex(pp, HALF_SIZE, HALF_SIZE, 0.0F).setColor(r, g, b, alpha);
         });
         pose.popPose();
      }
   }

   private static void vertex(PoseStack.Pose pp, com.mojang.blaze3d.vertex.VertexConsumer vc, float[] pos, float[] alpha, int i, float r, float g, float b) {
      vc.addVertex(pp, pos[i * 3], pos[i * 3 + 1], pos[i * 3 + 2]).setColor(r, g, b, alpha[i]);
   }

   @Override
   public boolean shouldRenderOffScreen() {
      return true;
   }

   @Override
   public AABB getRenderBoundingBox(T te) {
      if (te instanceof TileEntityGlassMaster master) {
         if (master.active && master.channel.equalsIgnoreCase(master.setChannel) && !master.wirelessPos.isEmpty()) {
            int minX = te.getBlockPos().getX();
            int minY = te.getBlockPos().getY();
            int minZ = te.getBlockPos().getZ();
            int maxX = minX;
            int maxY = minY;
            int maxZ = minZ;

            for(BlockPos pos : master.wirelessPos) {
               minX = Math.min(minX, pos.getX());
               minY = Math.min(minY, pos.getY());
               minZ = Math.min(minZ, pos.getZ());
               maxX = Math.max(maxX, pos.getX());
               maxY = Math.max(maxY, pos.getY());
               maxZ = Math.max(maxZ, pos.getZ());
            }

            return new AABB((double)(minX - 1), (double)(minY - 1), (double)(minZ - 1), (double)(maxX + 2), (double)(maxY + 2), (double)(maxZ + 2));
         }
      }

      return new AABB((double)(te.getBlockPos().getX() - 1), (double)(te.getBlockPos().getY() - 1), (double)(te.getBlockPos().getZ() - 1), (double)(te.getBlockPos().getX() + 2), (double)(te.getBlockPos().getY() + 2), (double)(te.getBlockPos().getZ() + 2));
   }
}
