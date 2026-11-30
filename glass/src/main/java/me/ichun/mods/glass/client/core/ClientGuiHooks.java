package me.ichun.mods.glass.client.core;

import me.ichun.mods.glass.client.gui.GuiChannelSetter;
import me.ichun.mods.glass.client.gui.GuiChannelSetterProjector;
import me.ichun.mods.glass.client.gui.GuiProjectorSetter;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassBase;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassMaster;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassTerminal;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassWireless;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

public class ClientGuiHooks {
   public static void openTerminalGui(TileEntityGlassTerminal terminal) {
      Minecraft.getInstance().setScreenAndShow(new GuiChannelSetter(terminal));
   }

   public static void openMasterGui(TileEntityGlassMaster master) {
      Minecraft.getInstance().setScreenAndShow(new GuiChannelSetterProjector(master));
   }

   public static void openWirelessGui(TileEntityGlassWireless wireless) {
      Minecraft.getInstance().setScreenAndShow(new GuiProjectorSetter(wireless));
   }

   public static void onGlassClicked(TileEntityGlassBase base, BlockPos pos) {
      EventHandlerClient.clickedPos = pos;
      base.fadeoutTime = TileEntityGlassBase.FADEOUT_TIME;
      base.fadePropagate = TileEntityGlassBase.PROPAGATE_TIME;
      base.fadeDistance = 2;
      base.fadePropagate();
   }

   public static void addActiveGlass(TileEntityGlassBase base, String channel) {
      EventHandlerClient.addGlass(base, channel);
   }

   public static void removeActiveGlass(TileEntityGlassBase base, String channel) {
      EventHandlerClient.removeGlass(base, channel);
   }

   public static void addTerminal(TileEntityGlassTerminal terminal) {
      EventHandlerClient.terminalLocations.put(terminal.channelName, terminal.getBlockPos());
   }

   public static void removeTerminal(TileEntityGlassTerminal terminal) {
      EventHandlerClient.terminalLocations.remove(terminal.channelName);
   }

   public static void addKnownMaster(TileEntityGlassMaster master) {
      EventHandlerClient.knownMasters.add(master);
   }

   public static void removeKnownMaster(TileEntityGlassMaster master) {
      EventHandlerClient.knownMasters.remove(master);
   }
}
