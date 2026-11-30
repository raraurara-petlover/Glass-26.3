package me.ichun.mods.glass.client.portal;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.renderer.texture.AbstractTexture;

/**
 * Exposes a feed's RenderTarget colour attachment to the TextureManager so a RenderType can bind it by Identifier.
 * The RenderTarget owns the GPU textures; this wrapper must never destroy them.
 */
public class FeedTexture extends AbstractTexture {
   public void bind(RenderTarget target) {
      this.texture = target.getColorTexture();
      this.textureView = target.getColorTextureView();
      this.sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
   }

   @Override
   protected void releaseTextures() {
      this.texture = null;
      this.textureView = null;
      this.sampler = null;
   }

   @Override
   public void close() {
      this.releaseTextures();
   }
}
