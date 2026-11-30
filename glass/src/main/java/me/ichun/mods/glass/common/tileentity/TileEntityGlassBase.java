package me.ichun.mods.glass.common.tileentity;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import me.ichun.mods.glass.GeneralLaymansAestheticSpyingScreen;
import me.ichun.mods.glass.client.core.ClientGuiHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Direction.Axis;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class TileEntityGlassBase extends BlockEntity {
   public static final HashMap<Direction, ArrayList<Direction>> PROPAGATION_FACES = new HashMap();
   public static int FADEOUT_TIME;
   public static int PROPAGATE_TIME;
   public int fadeoutTime;
   public ArrayList<Direction> activeFaces;
   public boolean active;
   public String channel;
   public int distance;
   public int propagateTime;
   public int fadePropagate;
   public int fadeDistance;
   public int lastDraw;

   public TileEntityGlassBase(BlockPos pos, BlockState state) {
      this((BlockEntityType)GeneralLaymansAestheticSpyingScreen.TE_GLASS_BASE.get(), pos, state);
   }

   protected TileEntityGlassBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
      this.fadeoutTime = 0;
      this.activeFaces = new ArrayList();
      this.active = false;
      this.channel = "";
      this.distance = 0;
      this.propagateTime = 0;
   }

   public void onLoad() {
      super.onLoad();
      if (this.level != null && this.level.isClientSide()) {
         this.clientTrack();
      }

   }

   public void clientTrack() {
      if (this.active && !this.channel.isEmpty()) {
         ClientGuiHooks.addActiveGlass(this, this.channel);
      }

   }

   public void clientUntrack() {
      if (this.active && !this.channel.isEmpty()) {
         ClientGuiHooks.removeActiveGlass(this, this.channel);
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

   public void tick() {
      if (this.fadeoutTime > 0) {
         --this.fadeoutTime;
         if (this.fadeoutTime == 0) {
            if (!this.active) {
               this.activeFaces.clear();
            }

            if (this.fadeDistance > 0) {
               this.fadeDistance = 0;
            }
         }
      }

      if (this.propagateTime > 0) {
         --this.propagateTime;
         if (!this.level.isClientSide() && this.propagateTime == 0) {
            this.propagate();
         }
      }

      if (this.fadePropagate > 0) {
         --this.fadePropagate;
         if (this.level.isClientSide() && this.fadePropagate == 0) {
            this.fadePropagate();
         }
      }

      if (this.lastDraw > 0) {
         --this.lastDraw;
      }

   }

   public void fadePropagate() {
      if (this.fadeDistance > 0 && this.active) {
         HashSet<Direction> propagationFaces = new HashSet();

         for(Direction facing : this.activeFaces) {
            propagationFaces.addAll((Collection)PROPAGATION_FACES.get(facing));
         }

         for(Direction facing : propagationFaces) {
            BlockPos pos = this.getBlockPos().relative(facing);
            BlockEntity te = this.level.getBlockEntity(pos);
            if (te instanceof TileEntityGlassBase) {
               TileEntityGlassBase base = (TileEntityGlassBase)te;
               if (base.active && base.channel.equalsIgnoreCase(this.channel) && base.fadeDistance <= this.fadeDistance) {
                  base.fadeoutTime = FADEOUT_TIME;
                  base.fadePropagate = PROPAGATE_TIME;
                  base.fadeDistance = this.fadeDistance - 1;
               }
            }
         }

      }
   }

   public boolean canPropagate() {
      return this.distance < 40;
   }

   public void propagate() {
      if (this.canPropagate()) {
         HashSet<Direction> propagationFaces = new HashSet();

         for(Direction facing : this.activeFaces) {
            propagationFaces.addAll((Collection)PROPAGATION_FACES.get(facing));
         }

         for(Direction facing : propagationFaces) {
            BlockPos pos = this.getBlockPos().relative(facing);
            BlockEntity te = this.level.getBlockEntity(pos);
            if (te instanceof TileEntityGlassBase) {
               TileEntityGlassBase base = (TileEntityGlassBase)te;
               base.bePropagatedTo(this, this.channel, this.active);
            }
         }

         if (!this.active) {
            this.channel = "";
            this.distance = 0;
            this.sync();
         }

      }
   }

   public void sync() {
      this.setChanged();
      BlockState state = this.level.getBlockState(this.getBlockPos());
      this.level.sendBlockUpdated(this.getBlockPos(), state, state, 3);
   }

   public void bePropagatedTo(TileEntityGlassBase base, String newChannel, boolean activate) {
      boolean flag = false;
      if (this.active && activate && this.channel.equalsIgnoreCase(newChannel) && this.distance > base.distance + 1) {
         this.distance = base.distance + 1;
         this.checkFacesToTurnOn(base);
         flag = true;
      }

      if (activate && !this.active && (this.distance > base.distance || this.distance == 0)) {
         this.active = true;
         this.channel = newChannel;
         this.distance = base.distance + 1;
         this.checkFacesToTurnOn(base);
         flag = true;
      }

      if (!activate && this.active && this.channel.equalsIgnoreCase(newChannel)) {
         if (this.distance <= base.distance && base != this) {
            this.propagateTime = PROPAGATE_TIME + 1;
            this.sync();
         } else {
            this.active = false;
            flag = true;
         }
      }

      if (flag) {
         this.fadeoutTime = FADEOUT_TIME;
         this.propagateTime = PROPAGATE_TIME;
         this.sync();
      }

   }

   public void checkFacesToTurnOn(TileEntityGlassBase origin) {
      if (origin != this) {
         this.activeFaces.clear();
         this.activeFaces.addAll(origin.activeFaces);
         if (this.activeFaces.size() > 1) {
            for(int i = this.activeFaces.size() - 1; i >= 0; --i) {
               Direction facing = (Direction)this.activeFaces.get(i);
               BlockPos facePos = this.getBlockPos().relative(facing, -1);
               BlockEntity te = this.level.getBlockEntity(facePos);
               if (te instanceof TileEntityGlassBase) {
                  TileEntityGlassBase other = (TileEntityGlassBase)te;
                  if (other.active && other.channel.equalsIgnoreCase(this.channel) && other.distance < this.distance) {
                     this.activeFaces.remove(i);
                     continue;
                  }
               }

               facePos = this.getBlockPos().relative(facing);
               te = this.level.getBlockEntity(facePos);
               if (te instanceof TileEntityGlassBase) {
                  TileEntityGlassBase other = (TileEntityGlassBase)te;
                  if (other.active && other.channel.equalsIgnoreCase(this.channel) && other.distance < this.distance) {
                     this.activeFaces.remove(i);
                  }
               }
            }
         }

         HashSet<Direction> newFaces = new HashSet();

         for(Direction facing : this.activeFaces) {
            BlockPos facePos = this.getBlockPos().relative(facing);
            BlockEntity te = this.level.getBlockEntity(facePos);
            if (te instanceof TileEntityGlassBase) {
               BlockPos originPos = origin.getBlockPos().relative(facing);
               Direction newFace = Direction.getApproximateNearest((float)(originPos.getX() - facePos.getX()), (float)(originPos.getY() - facePos.getY()), (float)(originPos.getZ() - facePos.getZ()));
               newFaces.add(newFace);
            } else {
               facePos = this.getBlockPos().relative(facing, -1);
               te = this.level.getBlockEntity(facePos);
               if (te instanceof TileEntityGlassBase) {
                  if (origin.getBlockPos().getY() != this.getBlockPos().getY()) {
                     for(Direction newFacing : PROPAGATION_FACES.get(facing)) {
                        if (newFacing.getAxis() != Axis.Y) {
                           BlockPos newPos = this.getBlockPos().relative(newFacing);
                           BlockEntity te1 = this.level.getBlockEntity(newPos);
                           if (te1 instanceof TileEntityGlassBase) {
                              TileEntityGlassBase other = (TileEntityGlassBase)te1;
                              if (other.activeFaces.contains(facing)) {
                                 origin = other;
                              }
                           }
                        }
                     }
                  }

                  BlockPos originPos = origin.getBlockPos().relative(facing, -1);
                  Direction newFace = Direction.getApproximateNearest((float)(facePos.getX() - originPos.getX()), (float)(facePos.getY() - originPos.getY()), (float)(facePos.getZ() - originPos.getZ()));
                  newFaces.add(newFace);
               }
            }
         }

         this.activeFaces.addAll(newFaces);
         this.sync();
      }

   }

   protected void saveAdditional(ValueOutput tag) {
      super.saveAdditional(tag);
      tag.putInt("activeFaces", this.activeFaces.size());

      for(int i = 0; i < this.activeFaces.size(); ++i) {
         tag.putInt("activeFace_" + i, ((Direction)this.activeFaces.get(i)).get3DDataValue());
      }

      tag.putBoolean("active", this.active);
      tag.putString("channel", this.channel);
      tag.putInt("distance", this.distance);
      tag.putInt("propagateTime", this.propagateTime);
      tag.putInt("fadeoutTime", this.fadeoutTime);
   }

   protected void loadAdditional(ValueInput tag) {
      super.loadAdditional(tag);
      this.activeFaces.clear();
      int faceCount = tag.getIntOr("activeFaces", 0);

      for(int i = 0; i < faceCount; ++i) {
         this.activeFaces.add(Direction.from3DDataValue(tag.getIntOr("activeFace_" + i, 0)));
      }

      this.active = tag.getBooleanOr("active", false);
      this.channel = tag.getStringOr("channel", "");
      this.distance = tag.getIntOr("distance", 0);
      this.propagateTime = tag.getIntOr("propagateTime", 0);
      this.fadeoutTime = tag.getIntOr("fadeoutTime", 0);
   }

   public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
      return this.saveCustomOnly(registries);
   }

   public @Nullable ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public void onDataPacket(Connection net, ValueInput input) {
      this.clientUntrack();
      this.loadCustomOnly(input);
      this.clientTrack();
   }

   public void handleUpdateTag(ValueInput input) {
      this.clientUntrack();
      this.loadCustomOnly(input);
      this.clientTrack();
   }

   static {
      for(Direction face : Direction.values()) {
         ArrayList<Direction> faces = (ArrayList)PROPAGATION_FACES.computeIfAbsent(face, (v) -> new ArrayList());

         for(Direction face1 : Direction.values()) {
            if (!face1.getAxis().equals(face.getAxis())) {
               faces.add(face1);
            }
         }
      }

      FADEOUT_TIME = 12;
      PROPAGATE_TIME = 2;
   }
}
