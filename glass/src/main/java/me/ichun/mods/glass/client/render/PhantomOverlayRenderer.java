package me.ichun.mods.glass.client.render;

import me.ichun.mods.glass.common.block.BlockGlass;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(
   modid = "generallaymansaestheticspyingscreen",
   value = {Dist.CLIENT}
)
public class PhantomOverlayRenderer {
   // 26.3 PORT NOTE: the original tiled the block's particle sprite across the screen at 40% alpha.
   // This draws a flat pale veil of the same tint instead (ARGB: 0.4 alpha, 0.9/0.9/0.95 colour).
   private static final int VEIL_COLOR = 0x66E6E6F2;

   @SubscribeEvent
   public static void onRenderGui(RenderGuiEvent.Pre event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null && mc.options.getCameraType() == CameraType.FIRST_PERSON) {
         Camera cam = mc.gameRenderer.mainCamera();
         BlockPos pos = BlockPos.containing(cam.position());
         BlockState state = mc.level.getBlockState(pos);
         if (state.getBlock() instanceof BlockGlass glass && glass.type == BlockGlass.Type.PHANTOM) {
            GuiGraphicsExtractor gg = event.getGuiGraphics();
            gg.fill(0, 0, gg.guiWidth(), gg.guiHeight(), VEIL_COLOR);
         }
      }
   }
}
