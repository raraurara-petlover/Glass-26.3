package me.ichun.mods.glass.common.tileentity;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import me.ichun.mods.glass.GeneralLaymansAestheticSpyingScreen;
import me.ichun.mods.glass.client.core.ClientGuiHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class TileEntityGlassTerminal extends BlockEntity {
   public String channelName = "";
   public Direction facing;

   public TileEntityGlassTerminal(BlockPos pos, BlockState state) {
      super((BlockEntityType)GeneralLaymansAestheticSpyingScreen.TE_GLASS_TERMINAL.get(), pos, state);
      this.facing = Direction.UP;
   }

   public void onLoad() {
      super.onLoad();
      if (this.level != null && this.level.isClientSide()) {
         this.clientTrack();
      }

   }

   public void clientTrack() {
      if (!this.channelName.isEmpty()) {
         ClientGuiHooks.addTerminal(this);
      }

   }

   public void clientUntrack() {
      if (!this.channelName.isEmpty()) {
         ClientGuiHooks.removeTerminal(this);
      }

   }

   public void onChunkUnloaded() {
      super.onChunkUnloaded();
      if (this.level != null && this.level.isClientSide()) {
         this.clientUntrack();
      }

   }

   public void setRemoved() {
      if (this.level != null && this.level.isClientSide()) {
         this.clientUntrack();
      }

      super.setRemoved();
   }

   protected void saveAdditional(ValueOutput tag) {
      super.saveAdditional(tag);
      tag.putString("channelName", this.channelName);
      tag.putInt("facing", this.facing.get3DDataValue());
   }

   protected void loadAdditional(ValueInput tag) {
      super.loadAdditional(tag);
      this.channelName = tag.getStringOr("channelName", "");
      this.facing = Direction.from3DDataValue(tag.getIntOr("facing", 0));
   }

   public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
      return this.saveCustomOnly(registries);
   }

   public @Nullable ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public void onDataPacket(Connection net, ValueInput input) {
      if (this.level != null && this.level.isClientSide()) {
         this.clientUntrack();
      }

      this.loadCustomOnly(input);
      if (this.level != null && this.level.isClientSide()) {
         this.clientTrack();
      }

   }

   public void handleUpdateTag(ValueInput input) {
      if (this.level != null && this.level.isClientSide()) {
         this.clientUntrack();
      }

      this.loadCustomOnly(input);
      if (this.level != null && this.level.isClientSide()) {
         this.clientTrack();
      }

   }
}
