package me.ichun.mods.glass.client.portal;

import java.util.HashSet;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassBase;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassMaster;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassTerminal;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class TerminalPlacement {
   public final Level level;
   public final TileEntityGlassMaster master;
   public final TileEntityGlassTerminal terminal;
   public final HashSet<TileEntityGlassBase> activeBlocks;
   public final Vec3 masterCenter;
   public final Vec3 destCenter;
   public final PortalQuaternion.Formula transform;
   public boolean playedAmbience;

   public TerminalPlacement(Level level, TileEntityGlassMaster master, TileEntityGlassTerminal terminal, HashSet<TileEntityGlassBase> activeBlocks) {
      this.level = level;
      this.master = master;
      this.terminal = terminal;
      this.activeBlocks = activeBlocks;
      this.masterCenter = Vec3.atCenterOf(master.getBlockPos());
      this.destCenter = Vec3.atCenterOf(terminal.getBlockPos().relative(terminal.facing, -1));
      this.transform = PortalQuaternion.Formula.createFromPlanes(master.placingFace, Direction.UP, terminal.facing.getOpposite(), Direction.UP);
   }

   public String channel() {
      return this.master.channel;
   }

   public boolean isValid() {
      return !this.master.isRemoved() && !this.terminal.isRemoved() && this.master.active && !this.master.channel.isEmpty() && this.terminal.channelName.equalsIgnoreCase(this.master.channel);
   }
}
