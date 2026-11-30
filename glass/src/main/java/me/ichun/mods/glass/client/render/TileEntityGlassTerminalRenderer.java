package me.ichun.mods.glass.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import me.ichun.mods.glass.client.portal.FeedRenderManager;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassTerminal;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public class TileEntityGlassTerminalRenderer implements BlockEntityRenderer<TileEntityGlassTerminal, TileEntityGlassTerminalRenderer.State> {
   public static class State extends BlockEntityRenderState {
      public boolean hidden;
      public Direction facing = Direction.NORTH;
      public MovingBlockRenderState obsidian;
      public MovingBlockRenderState glass;
   }

   public TileEntityGlassTerminalRenderer(BlockEntityRendererProvider.Context context) {
   }

   @Override
   public State createRenderState() {
      return new State();
   }

   @Override
   public void extractRenderState(TileEntityGlassTerminal te, State state, float partialTick, Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay crumbling) {
      BlockEntityRenderer.super.extractRenderState(te, state, partialTick, cameraPos, crumbling);
      state.hidden = FeedRenderManager.renderingFeed;
      state.facing = te.facing;
      ClientLevel level = Minecraft.getInstance().level;
      state.obsidian = movingBlock(level, te.getBlockPos(), Blocks.OBSIDIAN.defaultBlockState());
      state.glass = movingBlock(level, te.getBlockPos(), Blocks.GLASS.defaultBlockState());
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

   @Override
   public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
      if (!state.hidden) {
         pose.pushPose();
         collector.submitMovingBlock(pose, state.obsidian, 0);
         pose.pushPose();
         float scale = 0.25F;
         Direction facing = state.facing;
         pose.translate(0.5D, 0.5D, 0.5D);
         pose.rotate((new Quaternionf()).setAngleAxis((float)Math.toRadians(45.0D), (float)facing.getStepX(), (float)facing.getStepY(), (float)facing.getStepZ()));
         pose.translate(-0.5D, -0.5D, -0.5D);
         pose.translate(0.375D, 0.375D, 0.375D);
         pose.translate((double)facing.getStepX() * -0.4D, (double)facing.getStepY() * -0.4D, (double)facing.getStepZ() * -0.4D);
         pose.scale(scale, scale, scale);
         collector.submitMovingBlock(pose, state.glass, 0);
         pose.popPose();
         pose.popPose();
      }
   }
}
