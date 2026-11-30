package me.ichun.mods.glass.client.core;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import me.ichun.mods.glass.client.portal.FeedRenderManager;
import me.ichun.mods.glass.client.portal.TerminalPlacement;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassBase;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassMaster;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassTerminal;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

@EventBusSubscriber(
   modid = "generallaymansaestheticspyingscreen",
   value = {Dist.CLIENT}
)
public class EventHandlerClient {
   public static BlockPos clickedPos;
   public static final HashMap<String, BlockPos> terminalLocations;
   public static final HashMap<String, HashSet<TileEntityGlassBase>> activeGLASS;
   public static final HashMap<String, TerminalPlacement> terminalPlacements;
   public static final HashMap<String, Integer> terminalPlacementCreationTimeout;
   public static final HashSet<TileEntityGlassMaster> knownMasters;

   @SubscribeEvent
   public static void onClientTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null && !mc.isPaused()) {
         if (!clickedPos.equals(BlockPos.ZERO)) {
            label53: {
               BlockEntity te = mc.level.getBlockEntity(clickedPos);
               if (te instanceof TileEntityGlassBase) {
                  TileEntityGlassBase base = (TileEntityGlassBase)te;
                  if (base.active && mc.gameMode != null && mc.gameMode.isDestroying()) {
                     if (base.fadeoutTime < TileEntityGlassBase.FADEOUT_TIME - TileEntityGlassBase.PROPAGATE_TIME) {
                        base.fadeoutTime = TileEntityGlassBase.FADEOUT_TIME;
                        base.fadePropagate = TileEntityGlassBase.PROPAGATE_TIME;
                        base.fadeDistance = 2;
                        base.fadePropagate();
                     }
                     break label53;
                  }
               }

               clickedPos = BlockPos.ZERO;
            }
         }

         Iterator<Map.Entry<String, Integer>> ite = terminalPlacementCreationTimeout.entrySet().iterator();

         while(ite.hasNext()) {
            Map.Entry<String, Integer> e = (Map.Entry)ite.next();
            e.setValue((Integer)e.getValue() - 1);
            if ((Integer)e.getValue() < 0) {
               ite.remove();
            }
         }

         Iterator<Map.Entry<String, TerminalPlacement>> ite1 = terminalPlacements.entrySet().iterator();

         while(ite1.hasNext()) {
            Map.Entry<String, TerminalPlacement> e = (Map.Entry)ite1.next();
            if (!((TerminalPlacement)e.getValue()).isValid()) {
               FeedRenderManager.releaseFeed((String)e.getKey());
               ite1.remove();
            }
         }
      }

   }

   @SubscribeEvent
   public static void onClientDisconnect(ClientPlayerNetworkEvent.LoggingOut event) {
      Minecraft.getInstance().execute(EventHandlerClient::clearAll);
   }

   @SubscribeEvent
   public static void onLevelUnload(LevelEvent.Unload event) {
      if (event.getLevel().isClientSide()) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null) {
            terminalLocations.entrySet().removeIf((ex) -> !(mc.level.getBlockEntity((BlockPos)ex.getValue()) instanceof TileEntityGlassTerminal));
            Iterator<Map.Entry<String, HashSet<TileEntityGlassBase>>> ite1 = activeGLASS.entrySet().iterator();

            while(ite1.hasNext()) {
               Map.Entry<String, HashSet<TileEntityGlassBase>> e = (Map.Entry)ite1.next();
               ((HashSet<TileEntityGlassBase>)e.getValue()).removeIf((base) -> base.getLevel() != mc.level || !base.active);
               if (((HashSet)e.getValue()).isEmpty()) {
                  ite1.remove();
               }
            }
         } else {
            clearAll();
         }
      }

   }

   public static void clearAll() {
      terminalLocations.clear();
      activeGLASS.clear();
      terminalPlacements.clear();
      terminalPlacementCreationTimeout.clear();
      knownMasters.clear();
      clickedPos = BlockPos.ZERO;
      FeedRenderManager.releaseAll();
   }

   public static TerminalPlacement getTerminalPlacement(String channel) {
      if (!terminalPlacementCreationTimeout.containsKey(channel)) {
         if (terminalPlacements.containsKey(channel)) {
            return (TerminalPlacement)terminalPlacements.get(channel);
         }

         if (terminalLocations.containsKey(channel)) {
            Minecraft mc = Minecraft.getInstance();
            BlockEntity te = mc.level.getBlockEntity((BlockPos)terminalLocations.get(channel));
            if (!(te instanceof TileEntityGlassTerminal)) {
               terminalLocations.remove(channel);
            } else {
               TileEntityGlassTerminal terminal = (TileEntityGlassTerminal)te;
               TileEntityGlassMaster master = null;

               for(TileEntityGlassBase base : getActiveGlass(channel)) {
                  if (base.active && base.distance == 1 && base.channel.equalsIgnoreCase(channel) && base instanceof TileEntityGlassMaster) {
                     TileEntityGlassMaster m = (TileEntityGlassMaster)base;
                     master = m;
                     break;
                  }
               }

               if (master != null) {
                  TerminalPlacement placement = new TerminalPlacement(mc.level, master, terminal, getActiveGlass(channel));
                  terminalPlacements.put(channel, placement);
                  return placement;
               }
            }
         }

         terminalPlacementCreationTimeout.put(channel, 13);
      }

      return null;
   }

   public static HashSet<TileEntityGlassBase> getActiveGlass(String channel) {
      return !channel.isEmpty() && activeGLASS.containsKey(channel) ? (HashSet)activeGLASS.get(channel) : new HashSet();
   }

   public static void addGlass(TileEntityGlassBase base, String channel) {
      HashSet<TileEntityGlassBase> bases = (HashSet)activeGLASS.computeIfAbsent(channel, (v) -> new HashSet());
      bases.add(base);
   }

   public static void removeGlass(TileEntityGlassBase base, String channel) {
      HashSet<TileEntityGlassBase> bases = (HashSet)activeGLASS.get(channel);
      if (bases != null) {
         bases.remove(base);
         if (bases.isEmpty()) {
            activeGLASS.remove(channel);
            terminalPlacements.remove(channel);
            terminalPlacementCreationTimeout.remove(channel);
            FeedRenderManager.releaseFeed(channel);
         }
      }

   }

   static {
      clickedPos = BlockPos.ZERO;
      terminalLocations = new HashMap();
      activeGLASS = new HashMap();
      terminalPlacements = new HashMap();
      terminalPlacementCreationTimeout = new HashMap();
      knownMasters = new HashSet();
   }
}
