package me.ichun.mods.glass.common.block;

import me.ichun.mods.glass.client.core.ClientGuiHooks;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassTerminal;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

public class BlockGlassTerminal extends Block implements EntityBlock {
   public BlockGlassTerminal(Properties properties) {
      super(properties);
   }

   public static Properties makeProperties() {
      return Properties.of().mapColor(MapColor.COLOR_BLACK).strength(50.0F, 2000.0F).sound(SoundType.STONE).pushReaction(PushReaction.IMMOVEABLE).noOcclusion().isRedstoneConductor((state, level, pos) -> false).isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos, box) -> false);
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (level.isClientSide()) {
         BlockEntity te = level.getBlockEntity(pos);
         if (te instanceof TileEntityGlassTerminal) {
            TileEntityGlassTerminal terminal = (TileEntityGlassTerminal)te;
            ClientGuiHooks.openTerminalGui(terminal);
         }
      }

      return InteractionResult.SUCCESS;
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
      super.setPlacedBy(level, pos, state, placer, stack);
      if (!level.isClientSide() && placer != null) {
         BlockEntity te = level.getBlockEntity(pos);
         if (te instanceof TileEntityGlassTerminal) {
            TileEntityGlassTerminal terminal = (TileEntityGlassTerminal)te;
            terminal.facing = BlockGlass.getDirectionFromEntity(pos, placer);
            terminal.setChanged();
         }
      }

   }

   public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TileEntityGlassTerminal(pos, state);
   }
}
