package me.ichun.mods.glass.common.block;

import java.util.Collection;
import java.util.HashSet;
import me.ichun.mods.glass.client.core.ClientGuiHooks;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassBase;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassMaster;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassWireless;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

public class BlockGlass extends TransparentBlock implements EntityBlock {
   public final Type type;

   public BlockGlass(Type type, BlockBehaviour.Properties properties) {
      super(properties);
      this.type = type;
   }

   public static BlockBehaviour.Properties makeProperties(Type type) {
      BlockBehaviour.Properties props = Properties.of().mapColor(MapColor.NONE).strength(0.8F).sound(SoundType.GLASS).noOcclusion().isValidSpawn((state, level, pos, entityType) -> false).isRedstoneConductor((state, level, pos) -> false).isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos, box) -> false);
      if (type == BlockGlass.Type.PHANTOM) {
         props = props.noCollision();
      }

      return props;
   }

   public boolean skipRendering(BlockState state, BlockState adjacentState, Direction dir) {
      return adjacentState.getBlock() instanceof BlockGlass || super.skipRendering(state, adjacentState, dir);
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      BlockEntity te = level.getBlockEntity(pos);
      if (te instanceof TileEntityGlassMaster master) {
         if (!master.active) {
            if (level.isClientSide()) {
               ClientGuiHooks.openMasterGui(master);
            }

            return InteractionResult.SUCCESS;
         }
      }

      if (te instanceof TileEntityGlassWireless wireless) {
         if (!wireless.active) {
            if (level.isClientSide()) {
               ClientGuiHooks.openWirelessGui(wireless);
            }

            return InteractionResult.SUCCESS;
         }
      }

      return InteractionResult.PASS;
   }

   public void attack(BlockState state, Level level, BlockPos pos, Player player) {
      if (level.isClientSide()) {
         BlockEntity te = level.getBlockEntity(pos);
         if (te instanceof TileEntityGlassBase) {
            TileEntityGlassBase base = (TileEntityGlassBase)te;
            if (base.active) {
               ClientGuiHooks.onGlassClicked(base, pos);
            }
         }
      }

   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
      super.setPlacedBy(level, pos, state, placer, stack);
      if (!level.isClientSide() && placer != null) {
         BlockEntity te = level.getBlockEntity(pos);
         if (te instanceof TileEntityGlassMaster) {
            TileEntityGlassMaster master = (TileEntityGlassMaster)te;
            master.placingFace = getDirectionFromEntity(pos, placer);
            master.setChanged();
         }
      }

   }

   public static Direction getDirectionFromEntity(BlockPos pos, LivingEntity placer) {
      if (Math.abs(placer.getX() - ((double)pos.getX() + (double)0.5F)) < (double)2.0F && Math.abs(placer.getZ() - ((double)pos.getZ() + (double)0.5F)) < (double)2.0F) {
         double eye = placer.getY() + (double)placer.getEyeHeight();
         if (eye - (double)pos.getY() > (double)2.0F) {
            return Direction.UP;
         }

         if ((double)pos.getY() - eye > (double)0.0F) {
            return Direction.DOWN;
         }
      }

      return placer.getDirection().getOpposite();
   }

   // 26.3: neighborChanged no longer receives the changed neighbour's position (only a nullable redstone Orientation),
   // so part 1 below, which used `fromPos`, now checks all six neighbours.
   @Override
   protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, @Nullable Orientation orientation, boolean movedByPiston) {
      if (!level.isClientSide()) {
         BlockEntity tileentity = level.getBlockEntity(pos);
         if (tileentity instanceof TileEntityGlassBase) {
            TileEntityGlassBase base = (TileEntityGlassBase)tileentity;
            for(Direction fromDir : Direction.values()) {
            BlockPos fromPos = pos.relative(fromDir);
            BlockEntity tileentity1 = level.getBlockEntity(fromPos);
            if (tileentity1 instanceof TileEntityGlassBase) {
               TileEntityGlassBase base1 = (TileEntityGlassBase)tileentity1;
               if (base.active) {
                  HashSet<Direction> propagationFaces = new HashSet();

                  for(Direction facing : base.activeFaces) {
                     propagationFaces.addAll((Collection)TileEntityGlassBase.PROPAGATION_FACES.get(facing));
                  }

                  for(Direction facing : propagationFaces) {
                     BlockPos pos1 = pos.relative(facing, -1);
                     BlockEntity te = level.getBlockEntity(pos1);
                     if (te instanceof TileEntityGlassBase) {
                        TileEntityGlassBase base2 = (TileEntityGlassBase)te;
                        if (base2.active && base2.channel.equals(base.channel) && base2.distance < base.distance) {
                           base.checkFacesToTurnOn(base2);
                           if (!base1.active || base1.channel.equals(base.channel)) {
                              base1.bePropagatedTo(base, base.channel, base.active);
                           }
                        }
                     }
                  }
               }
            }
            }

            if (neighborBlock instanceof BlockGlass && base.active) {
               int distance = base.distance;
               HashSet<Direction> propagationFaces = new HashSet();

               for(Direction facing : base.activeFaces) {
                  propagationFaces.addAll((Collection)TileEntityGlassBase.PROPAGATION_FACES.get(facing));
               }

               for(Direction facing : propagationFaces) {
                  BlockPos pos1 = pos.relative(facing);
                  BlockEntity te = level.getBlockEntity(pos1);
                  if (te instanceof TileEntityGlassBase) {
                     TileEntityGlassBase base1 = (TileEntityGlassBase)te;
                     if (base1.active && base1.channel.equalsIgnoreCase(base.channel) && base1.distance < distance) {
                        distance = base1.distance;
                     }
                  }
               }

               if (distance == base.distance) {
                  base.bePropagatedTo(base, base.channel, false);
               } else {
                  for(Direction facing : propagationFaces) {
                     BlockPos pos1 = pos.relative(facing, -1);
                     BlockEntity te = level.getBlockEntity(pos1);
                     if (te instanceof TileEntityGlassBase) {
                        TileEntityGlassBase base2 = (TileEntityGlassBase)te;
                        if (base2.active && base2.channel.equals(base.channel) && base2.distance < base.distance) {
                           base.checkFacesToTurnOn(base2);
                        }
                     }
                  }
               }
            }

            if (base instanceof TileEntityGlassMaster) {
               TileEntityGlassMaster master = (TileEntityGlassMaster)base;
               boolean flag = level.hasNeighborSignal(pos);
               if (master.powered != flag) {
                  master.changeRedstoneState(flag);
                  master.powered = flag;
               }
            }
         }
      }

   }

   public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      Object var10000;
      switch (this.type.ordinal()) {
         case 0:
         case 3:
            var10000 = new TileEntityGlassBase(pos, state);
            break;
         case 1:
            var10000 = new TileEntityGlassMaster(pos, state);
            break;
         case 2:
            var10000 = new TileEntityGlassWireless(pos, state);
            break;
         default:
            throw new MatchException((String)null, (Throwable)null);
      }

      return (BlockEntity)var10000;
   }

   public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> beType) {
      return (lvl, pos, st, be) -> {
         if (be instanceof TileEntityGlassBase base) {
            base.tick();
         }

      };
   }

   public static enum Type {
      BASE,
      MASTER,
      WIRELESS,
      PHANTOM;

      // $FF: synthetic method
      private static Type[] $values() {
         return new Type[]{BASE, MASTER, WIRELESS, PHANTOM};
      }
   }
}
