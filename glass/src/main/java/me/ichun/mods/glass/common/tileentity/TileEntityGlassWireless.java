package me.ichun.mods.glass.common.tileentity;

import me.ichun.mods.glass.GeneralLaymansAestheticSpyingScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityGlassWireless extends TileEntityGlassBase {
   public int ticks;
   public int users;

   public TileEntityGlassWireless(BlockPos pos, BlockState state) {
      super((BlockEntityType)GeneralLaymansAestheticSpyingScreen.TE_GLASS_WIRELESS.get(), pos, state);
   }

   public void tick() {
      super.tick();
      ++this.ticks;
   }
}
