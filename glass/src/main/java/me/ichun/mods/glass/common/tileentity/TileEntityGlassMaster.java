package me.ichun.mods.glass.common.tileentity;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import java.util.ArrayList;
import me.ichun.mods.glass.GeneralLaymansAestheticSpyingScreen;
import me.ichun.mods.glass.client.core.ClientGuiHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityGlassMaster extends TileEntityGlassBase {
   public boolean powered;
   public String setChannel = "";
   public Direction placingFace;
   public ArrayList<BlockPos> wirelessPos;
   public float rotationBeacon;
   public float rotationBeaconPrev;
   public int wirelessTime;

   public TileEntityGlassMaster(BlockPos pos, BlockState state) {
      super((BlockEntityType)GeneralLaymansAestheticSpyingScreen.TE_GLASS_MASTER.get(), pos, state);
      this.placingFace = Direction.NORTH;
      this.wirelessPos = new ArrayList();
   }

   public void clientTrack() {
      ClientGuiHooks.addKnownMaster(this);
      if (this.active && !this.channel.isEmpty()) {
         ClientGuiHooks.addActiveGlass(this, this.channel);

         for(BlockPos pos : this.wirelessPos) {
            BlockEntity te = this.level.getBlockEntity(pos);
            if (te instanceof TileEntityGlassWireless) {
               TileEntityGlassWireless wireless = (TileEntityGlassWireless)te;
               ++wireless.users;
               ClientGuiHooks.addActiveGlass(wireless, this.channel);
            }
         }
      }

   }

   public void clientUntrack() {
      ClientGuiHooks.removeKnownMaster(this);
      if (this.active && !this.channel.isEmpty()) {
         ClientGuiHooks.removeActiveGlass(this, this.channel);

         for(BlockPos pos : this.wirelessPos) {
            BlockEntity te = this.level.getBlockEntity(pos);
            if (te instanceof TileEntityGlassWireless) {
               TileEntityGlassWireless wireless = (TileEntityGlassWireless)te;
               --wireless.users;
               ClientGuiHooks.removeActiveGlass(wireless, this.channel);
            }
         }
      }

   }

   public void tick() {
      super.tick();
      float rotationFactor = this.active && this.channel.equalsIgnoreCase(this.setChannel) ? 1.0F - 1.0F * (float)this.fadeoutTime / (float)FADEOUT_TIME : 1.0F * (float)this.fadeoutTime / (float)FADEOUT_TIME;
      this.rotationBeaconPrev = this.rotationBeacon;
      this.rotationBeacon += 20.0F * rotationFactor;
      if (this.wirelessPos.removeIf((pos) -> !(this.level.getBlockEntity(pos) instanceof TileEntityGlassWireless)) && !this.level.isClientSide()) {
         this.sync();
      }

      if (this.active && this.channel.equalsIgnoreCase(this.setChannel) && !this.wirelessPos.isEmpty()) {
         ++this.wirelessTime;
      } else {
         this.wirelessTime = 0;
      }

   }

   public void changeRedstoneState(boolean newState) {
      if (!this.setChannel.isEmpty() && (!this.active || this.channel.equalsIgnoreCase(this.setChannel))) {
         if (newState) {
            this.active = true;
            this.channel = this.setChannel;
            this.distance = 1;
            this.activeFaces.add(this.placingFace);
         } else {
            this.active = false;
         }

         this.fadeoutTime = TileEntityGlassBase.FADEOUT_TIME;
         this.propagateTime = TileEntityGlassBase.PROPAGATE_TIME;
         this.sync();
      }

   }

   public boolean canPropagate() {
      return this.wirelessPos.isEmpty() && super.canPropagate();
   }

   protected void saveAdditional(ValueOutput tag) {
      super.saveAdditional(tag);
      tag.putBoolean("powered", this.powered);
      tag.putString("setChannel", this.setChannel);
      tag.putInt("placingFace", this.placingFace.get3DDataValue());
      tag.putInt("wirelessPos", this.wirelessPos.size());

      for(int i = 0; i < this.wirelessPos.size(); ++i) {
         BlockPos pos = (BlockPos)this.wirelessPos.get(i);
         tag.putInt("wPx_" + i, pos.getX());
         tag.putInt("wPy_" + i, pos.getY());
         tag.putInt("wPz_" + i, pos.getZ());
      }

   }

   protected void loadAdditional(ValueInput tag) {
      super.loadAdditional(tag);
      this.powered = tag.getBooleanOr("powered", false);
      this.setChannel = tag.getStringOr("setChannel", "");
      this.placingFace = Direction.from3DDataValue(tag.getIntOr("placingFace", 0));
      this.wirelessPos.clear();
      int pos = tag.getIntOr("wirelessPos", 0);

      for(int i = 0; i < pos; ++i) {
         this.wirelessPos.add(new BlockPos(tag.getIntOr("wPx_" + i, 0), tag.getIntOr("wPy_" + i, 0), tag.getIntOr("wPz_" + i, 0)));
      }

   }
}
