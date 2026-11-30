package me.ichun.mods.glass.client.core;

import me.ichun.mods.glass.GeneralLaymansAestheticSpyingScreen;
import me.ichun.mods.glass.client.render.GlassPipelines;
import me.ichun.mods.glass.client.render.TileEntityGlassRenderer;
import me.ichun.mods.glass.client.render.TileEntityGlassTerminalRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

@EventBusSubscriber(
   modid = "generallaymansaestheticspyingscreen",
   value = {Dist.CLIENT}
)
public class ClientModEvents {
   @SubscribeEvent
   public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
      event.registerBlockEntityRenderer(GeneralLaymansAestheticSpyingScreen.TE_GLASS_BASE.get(), ctx -> new TileEntityGlassRenderer<>(ctx));
      event.registerBlockEntityRenderer(GeneralLaymansAestheticSpyingScreen.TE_GLASS_MASTER.get(), ctx -> new TileEntityGlassRenderer<>(ctx));
      event.registerBlockEntityRenderer(GeneralLaymansAestheticSpyingScreen.TE_GLASS_WIRELESS.get(), ctx -> new TileEntityGlassRenderer<>(ctx));
      event.registerBlockEntityRenderer(GeneralLaymansAestheticSpyingScreen.TE_GLASS_TERMINAL.get(), TileEntityGlassTerminalRenderer::new);
   }

   @SubscribeEvent
   public static void onRegisterPipelines(RegisterRenderPipelinesEvent event) {
      event.registerPipeline(GlassPipelines.FEED);
      event.registerPipeline(GlassPipelines.FEED_BLEND);
   }
}
