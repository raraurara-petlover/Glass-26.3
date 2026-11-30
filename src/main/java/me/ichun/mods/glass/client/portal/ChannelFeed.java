package me.ichun.mods.glass.client.portal;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.renderpearl.api.GpuFormat;
import me.ichun.mods.glass.GeneralLaymansAestheticSpyingScreen;
import me.ichun.mods.glass.client.render.GlassRenderTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

public class ChannelFeed {
   private static int nextId = 0;

   public TextureTarget target;
   public boolean ready;
   public long lastUseFrame;
   public final Identifier textureId = Identifier.fromNamespaceAndPath(GeneralLaymansAestheticSpyingScreen.MOD_ID, "feed/" + nextId++);
   private final FeedTexture texture = new FeedTexture();
   private boolean registered;
   private RenderType opaqueType;
   private RenderType blendType;

   public void ensureSize(int width, int height) {
      if (this.target == null || this.target.width != width || this.target.height != height) {
         this.destroyTarget();
         this.target = new TextureTarget("glass_feed", width, height, GpuFormat.RGBA8_UNORM, GpuFormat.D32_FLOAT);
         this.texture.bind(this.target);
         if (!this.registered) {
            Minecraft.getInstance().getTextureManager().register(this.textureId, this.texture);
            this.registered = true;
         }
         this.ready = false;
      }
   }

   /** Render type that draws opaque quads sampling this feed. */
   public RenderType opaqueType() {
      if (this.opaqueType == null) {
         this.opaqueType = GlassRenderTypes.feed(this, false);
      }
      return this.opaqueType;
   }

   /** Render type that draws alpha-blended quads sampling this feed. */
   public RenderType blendType() {
      if (this.blendType == null) {
         this.blendType = GlassRenderTypes.feed(this, true);
      }
      return this.blendType;
   }

   private void destroyTarget() {
      if (this.target != null) {
         this.target.destroyBuffers();
         this.target = null;
      }
   }

   public void close() {
      this.destroyTarget();
      if (this.registered) {
         Minecraft.getInstance().getTextureManager().release(this.textureId);
         this.registered = false;
      }
      this.ready = false;
   }
}
