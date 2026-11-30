package me.ichun.mods.glass.common;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.ichun.mods.glass.GeneralLaymansAestheticSpyingScreen;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassMaster;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassTerminal;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CommandGlassTest {
   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      LiteralArgumentBuilder<CommandSourceStack> cmd = (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("glasstest").requires(Commands.hasPermission(Commands.LEVEL_ALL))).executes((ctx) -> {
         setup(((CommandSourceStack)ctx.getSource()).getLevel(), new BlockPos(0, -60, 0));
         ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal("GLASS test scene built at the autotest spot"), false);
         return 1;
      })).then(Commands.literal("here").executes((ctx) -> {
         BlockPos anchor = BlockPos.containing(((CommandSourceStack)ctx.getSource()).getPosition());
         setup(((CommandSourceStack)ctx.getSource()).getLevel(), anchor);
         ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal("GLASS test scene built - face east (+X): screen wall ahead, camera scene beyond it"), false);
         return 1;
      }));
      dispatcher.register(cmd);
   }

   private static void set(ServerLevel level, BlockPos anchor, int x, int y, int z, BlockState state) {
      level.setBlock(anchor.offset(x, y + 60, z), state, 3);
   }

   public static void setup(ServerLevel level, BlockPos anchor) {
      for(int x = -4; x <= 30; ++x) {
         for(int y = -60; y <= -50; ++y) {
            for(int z = -8; z <= 8; ++z) {
               set(level, anchor, x, y, z, Blocks.AIR.defaultBlockState());
            }
         }
      }

      for(int x = -4; x <= 30; ++x) {
         for(int z = -8; z <= 8; ++z) {
            set(level, anchor, x, -61, z, Blocks.SMOOTH_STONE.defaultBlockState());
         }
      }

      for(int y = -61; y <= -54; ++y) {
         for(int z = -4; z <= 4; ++z) {
            set(level, anchor, 9, y, z, Blocks.CONCRETE.black().defaultBlockState());
         }
      }

      BlockState glass = ((Block)GeneralLaymansAestheticSpyingScreen.BLOCK_GLASS.get()).defaultBlockState();

      for(int y = -59; y <= -57; ++y) {
         for(int z = -1; z <= 1; ++z) {
            set(level, anchor, 6, y, z, glass);
         }
      }

      set(level, anchor, 6, -58, 0, ((Block)GeneralLaymansAestheticSpyingScreen.BLOCK_GLASS_MASTER.get()).defaultBlockState());
      set(level, anchor, 20, -58, 0, ((Block)GeneralLaymansAestheticSpyingScreen.BLOCK_GLASS_TERMINAL.get()).defaultBlockState());

      for(int y = -60; y <= -55; ++y) {
         set(level, anchor, 25, y, 0, Blocks.DIAMOND_BLOCK.defaultBlockState());
      }

      for(int y = -60; y <= -57; ++y) {
         set(level, anchor, 24, y, -3, Blocks.GOLD_BLOCK.defaultBlockState());
         set(level, anchor, 24, y, 3, Blocks.EMERALD_BLOCK.defaultBlockState());
      }

      for(int z = -4; z <= 4; ++z) {
         for(int y = -61; y <= -53; ++y) {
            set(level, anchor, 28, y, z, Blocks.WOOL.red().defaultBlockState());
         }
      }

      set(level, anchor, 23, -60, 1, Blocks.GLOWSTONE.defaultBlockState());
      set(level, anchor, 23, -60, -1, Blocks.GLOWSTONE.defaultBlockState());
      BlockEntity te = level.getBlockEntity(anchor.offset(20, 2, 0));
      if (te instanceof TileEntityGlassTerminal terminal) {
         terminal.channelName = "public:test";
         terminal.facing = Direction.WEST;
         terminal.setChanged();
         BlockState st = level.getBlockState(terminal.getBlockPos());
         level.sendBlockUpdated(terminal.getBlockPos(), st, st, 3);
      }

      te = level.getBlockEntity(anchor.offset(6, 2, 0));
      if (te instanceof TileEntityGlassMaster master) {
         master.setChannel = "public:test";
         master.placingFace = Direction.WEST;
         master.setChanged();
         BlockState st = level.getBlockState(master.getBlockPos());
         level.sendBlockUpdated(master.getBlockPos(), st, st, 3);
      }

      set(level, anchor, 7, -58, 0, Blocks.REDSTONE_BLOCK.defaultBlockState());
   }
}
