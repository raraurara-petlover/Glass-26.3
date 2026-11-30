package me.ichun.mods.glass.client.gui;

import net.minecraft.client.renderer.RenderPipelines;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;
import me.ichun.mods.glass.GeneralLaymansAestheticSpyingScreen;
import me.ichun.mods.glass.client.core.EventHandlerClient;
import me.ichun.mods.glass.common.packet.GlassNetwork;
import me.ichun.mods.glass.common.packet.PacketSetChannel;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassMaster;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class GuiChannelSetterProjector extends Screen {
   public static final Identifier TEX_BACKGROUND = Identifier.fromNamespaceAndPath("generallaymansaestheticspyingscreen", "textures/gui/channel_set.png");
   public final int xSize = 93;
   public final int ySize = 75;
   protected int guiLeft;
   protected int guiTop;
   public final TileEntityGlassMaster master;
   public int index = -1;
   public ArrayList<String> channels;
   public GuiGlassList trackList;

   public GuiChannelSetterProjector(TileEntityGlassMaster master) {
      super(Component.translatable("glass.gui.availableChannels"));
      this.master = master;
   }

   protected void init() {
      int var10001 = this.width;
      Objects.requireNonNull(this);
      this.guiLeft = (var10001 - 93) / 2;
      var10001 = this.height;
      Objects.requireNonNull(this);
      this.guiTop = (var10001 - 75) / 2;
      this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), (b) -> this.confirmSelection(false)).bounds(this.guiLeft + 21, this.guiTop + 75 + 2, 50, 20).build());
      this.addRenderableWidget(Button.builder(Component.empty(), (b) -> this.minecraft.setScreenAndShow(new GuiWirelessOrder(this.master))).bounds(this.guiLeft + 93 + 1, this.guiTop, 20, 20).build());
      this.channels = new ArrayList();

      for(String s : EventHandlerClient.terminalLocations.keySet()) {
         if (s.startsWith("public:") || s.startsWith(this.minecraft.player.getGameProfile().name() + ":")) {
            this.channels.add(s);
         }
      }

      Collections.sort(this.channels);
      this.index = -1;

      for(int i = 0; i < this.channels.size(); ++i) {
         if (((String)this.channels.get(i)).equalsIgnoreCase(this.master.setChannel)) {
            this.index = i;
            break;
         }
      }

      ArrayList<String> labels = new ArrayList();

      for(String channel : this.channels) {
         String name = channel.substring(channel.indexOf(":") + 1);
         if (channel.startsWith("public:")) {
            String var10000 = I18n.get("glass.gui.public", new Object[0]);
            name = var10000 + " " + name;
         }

         labels.add(name);
      }

      this.trackList = new GuiGlassList(this.minecraft, 83, 53, this.guiTop + 11, this.guiTop + 75 - 5, this.guiLeft + 5, 8, labels, (i) -> i % 2 == 0 ? 16777215 : 11184810, (i, doubleClick) -> {
         this.index = i;
         if (doubleClick) {
            this.confirmSelection(true);
         }

      });
      this.trackList.setIndex(this.index);
      this.addWidget(this.trackList);
   }

   public void confirmSelection(boolean doubleClick) {
      if (this.index >= 0 && this.index < this.channels.size()) {
         GlassNetwork.sendToServer(new PacketSetChannel(this.master.getBlockPos(), (String)this.channels.get(this.index)));
         this.onClose();
      }
   }

   public void extractBackground(GuiGraphicsExtractor gg, int mouseX, int mouseY, float partialTick) {
      this.extractTransparentBackground(gg);
      gg.blit(RenderPipelines.GUI_TEXTURED, TEX_BACKGROUND, this.guiLeft, this.guiTop, 0.0F, 0.0F, 93, 75, 256, 256);
   }

   public void extractRenderState(GuiGraphicsExtractor gg, int mouseX, int mouseY, float partialTick) {
      super.extractRenderState(gg, mouseX, mouseY, partialTick);
      this.trackList.extractRenderState(gg, mouseX, mouseY, partialTick);
      gg.item(new ItemStack((ItemLike)GeneralLaymansAestheticSpyingScreen.ITEM_GLASS_WIRELESS.get()), this.guiLeft + 93 + 3, this.guiTop + 2);
      gg.pose().pushMatrix();
      gg.pose().scale(0.5F, 0.5F);
      gg.text(this.font, Component.translatable("glass.gui.availableChannels"), (int)((float)(this.guiLeft + 5) / 0.5F), (int)((float)(this.guiTop + 5) / 0.5F), 16777215, true);
      gg.pose().popMatrix();
   }

   public boolean isPauseScreen() {
      return true;
   }
}
