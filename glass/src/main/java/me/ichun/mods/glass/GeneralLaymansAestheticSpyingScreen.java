package me.ichun.mods.glass;

import me.ichun.mods.glass.common.CommandGlassTest;
import me.ichun.mods.glass.common.block.BlockGlass;
import me.ichun.mods.glass.common.block.BlockGlassTerminal;
import me.ichun.mods.glass.common.packet.GlassNetwork;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassBase;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassMaster;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassTerminal;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassWireless;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(GeneralLaymansAestheticSpyingScreen.MOD_ID)
public class GeneralLaymansAestheticSpyingScreen {
   public static final String MOD_NAME = "GeneralLaymansAestheticSpyingScreen";
   public static final String MOD_ID = "generallaymansaestheticspyingscreen";

   private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
   private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
   private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MOD_ID);
   private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, MOD_ID);

   // Block.Properties and Item.Properties now need their registry id set before construction;
   // registerBlock / registerSimpleBlockItem do that for us.
   public static final DeferredBlock<BlockGlass> BLOCK_GLASS = BLOCKS.registerBlock("block_glass", p -> new BlockGlass(BlockGlass.Type.BASE, p), () -> BlockGlass.makeProperties(BlockGlass.Type.BASE));
   public static final DeferredBlock<BlockGlass> BLOCK_GLASS_MASTER = BLOCKS.registerBlock("block_glass_projector", p -> new BlockGlass(BlockGlass.Type.MASTER, p), () -> BlockGlass.makeProperties(BlockGlass.Type.MASTER));
   public static final DeferredBlock<BlockGlass> BLOCK_GLASS_WIRELESS = BLOCKS.registerBlock("block_glass_wireless", p -> new BlockGlass(BlockGlass.Type.WIRELESS, p), () -> BlockGlass.makeProperties(BlockGlass.Type.WIRELESS));
   public static final DeferredBlock<BlockGlass> BLOCK_GLASS_PHANTOM = BLOCKS.registerBlock("block_glass_phantom", p -> new BlockGlass(BlockGlass.Type.PHANTOM, p), () -> BlockGlass.makeProperties(BlockGlass.Type.PHANTOM));
   public static final DeferredBlock<BlockGlassTerminal> BLOCK_GLASS_TERMINAL = BLOCKS.registerBlock("block_glass_terminal", BlockGlassTerminal::new, BlockGlassTerminal::makeProperties);

   public static final DeferredItem<BlockItem> ITEM_GLASS = ITEMS.registerSimpleBlockItem("block_glass", BLOCK_GLASS);
   public static final DeferredItem<BlockItem> ITEM_GLASS_MASTER = ITEMS.registerSimpleBlockItem("block_glass_projector", BLOCK_GLASS_MASTER);
   public static final DeferredItem<BlockItem> ITEM_GLASS_WIRELESS = ITEMS.registerSimpleBlockItem("block_glass_wireless", BLOCK_GLASS_WIRELESS);
   public static final DeferredItem<BlockItem> ITEM_GLASS_PHANTOM = ITEMS.registerSimpleBlockItem("block_glass_phantom", BLOCK_GLASS_PHANTOM);
   public static final DeferredItem<BlockItem> ITEM_GLASS_TERMINAL = ITEMS.registerSimpleBlockItem("block_glass_terminal", BLOCK_GLASS_TERMINAL);

   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityGlassBase>> TE_GLASS_BASE = BLOCK_ENTITIES.register("glass_base", () -> new BlockEntityType<>(TileEntityGlassBase::new, BLOCK_GLASS.get(), BLOCK_GLASS_PHANTOM.get()));
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityGlassMaster>> TE_GLASS_MASTER = BLOCK_ENTITIES.register("glass_master", () -> new BlockEntityType<>(TileEntityGlassMaster::new, BLOCK_GLASS_MASTER.get()));
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityGlassWireless>> TE_GLASS_WIRELESS = BLOCK_ENTITIES.register("glass_wireless", () -> new BlockEntityType<>(TileEntityGlassWireless::new, BLOCK_GLASS_WIRELESS.get()));
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityGlassTerminal>> TE_GLASS_TERMINAL = BLOCK_ENTITIES.register("glass_terminal", () -> new BlockEntityType<>(TileEntityGlassTerminal::new, BLOCK_GLASS_TERMINAL.get()));

   public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_AMB = SOUNDS.register("amb", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(MOD_ID, "amb")));

   public GeneralLaymansAestheticSpyingScreen(IEventBus modBus) {
      BLOCKS.register(modBus);
      ITEMS.register(modBus);
      BLOCK_ENTITIES.register(modBus);
      SOUNDS.register(modBus);
      modBus.addListener(this::onBuildCreativeTabs);
      modBus.addListener(GlassNetwork::onRegisterPayloads);
      if (Boolean.getBoolean("glass.devtest")) {
         NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> CommandGlassTest.register(e.getDispatcher()));
      }
   }

   private void onBuildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
      if (event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) {
         event.accept(ITEM_GLASS_MASTER.get());
         event.accept(ITEM_GLASS_WIRELESS.get());
         event.accept(ITEM_GLASS.get());
         event.accept(ITEM_GLASS_PHANTOM.get());
         event.accept(ITEM_GLASS_TERMINAL.get());
      }
   }
}
