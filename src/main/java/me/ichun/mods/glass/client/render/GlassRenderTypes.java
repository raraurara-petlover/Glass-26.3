package me.ichun.mods.glass.client.render;

import me.ichun.mods.glass.client.portal.ChannelFeed;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public class GlassRenderTypes {
   /**
    * Translucent position-colour quads (vanilla's debug-quads type: alpha blended, no depth write).
    * Replaces the old PLANES and PLANES_STRIP types; strips are emitted as degenerate quads
    * (a, b, c, c) so a single vanilla pipeline covers both.
    */
   public static RenderType planes() {
      return RenderTypes.debugQuads();
   }

   public static RenderType feed(ChannelFeed feed, boolean blend) {
      RenderSetup setup = RenderSetup.builder(blend ? GlassPipelines.FEED_BLEND : GlassPipelines.FEED)
         .withTexture("Sampler0", feed.textureId)
         .createRenderSetup();
      return RenderType.create("glass_feed_" + feed.textureId.getPath().replace('/', '_') + (blend ? "_blend" : ""), setup);
   }
}
