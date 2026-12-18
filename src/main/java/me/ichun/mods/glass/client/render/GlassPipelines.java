package me.ichun.mods.glass.client.render;

import net.minecraft.client.renderer.BindGroupLayouts;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import me.ichun.mods.glass.GeneralLaymansAestheticSpyingScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * Custom pipelines. They are registered from ClientModEvents via RegisterRenderPipelinesEvent.
 *
 * Both pipelines reuse vanilla's position_color vertex shader and our own glass_feed fragment shader
 * (assets/generallaymansaestheticspyingscreen/shaders/core/glass_feed.fsh), which samples the feed
 * texture in screen space using the Globals.ScreenSize uniform.
 */
public class GlassPipelines {
   private static final Identifier FEED_SHADER = Identifier.fromNamespaceAndPath(GeneralLaymansAestheticSpyingScreen.MOD_ID, "core/glass_feed");

   /** Opaque feed quads (one per active glass face). */
   public static final RenderPipeline FEED = RenderPipeline.builder(new RenderPipeline.Snippet[]{RenderPipelines.GLOBALS_SNIPPET})
      .withLocation(Identifier.fromNamespaceAndPath(GeneralLaymansAestheticSpyingScreen.MOD_ID, "pipeline/glass_feed"))
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
      .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
      .withVertexShader("core/position_color")
      .withFragmentShader(FEED_SHADER)
      .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .withColorTargetState(ColorTargetState.DEFAULT) // required: the render pass has 1 colour attachment
      .withDepthStencilState(DepthStencilState.DEFAULT)
      .build();

   /** Same, but alpha-blended; used for the wireless projector's staged fan reveal. */
   public static final RenderPipeline FEED_BLEND = RenderPipeline.builder(new RenderPipeline.Snippet[]{RenderPipelines.GLOBALS_SNIPPET})
      .withLocation(Identifier.fromNamespaceAndPath(GeneralLaymansAestheticSpyingScreen.MOD_ID, "pipeline/glass_feed_blend"))
      .withBindGroupLayout(BindGroupLayouts.PROJECTION)
      .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
      .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
      .withVertexShader("core/position_color")
      .withFragmentShader(FEED_SHADER)
      .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
      .withPrimitiveTopology(PrimitiveTopology.QUADS)
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .withDepthStencilState(DepthStencilState.DEFAULT)
      .build();
}
