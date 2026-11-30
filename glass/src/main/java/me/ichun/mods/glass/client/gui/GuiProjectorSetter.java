package me.ichun.mods.glass.client.gui;

import net.minecraft.client.renderer.RenderPipelines;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Objects;
import me.ichun.mods.glass.client.core.EventHandlerClient;
import me.ichun.mods.glass.common.packet.GlassNetwork;
import me.ichun.mods.glass.common.packet.PacketSetProjector;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassMaster;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassWireless;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class GuiProjectorSetter extends Screen {
   public static final Identifier TEX_BACKGROUND = Identifier.fromNamespaceAndPath("generallaymansaestheticspyingscreen", "textures/gui/channel_set.png");
   public final int xSize = 93;
   public final int ySize = 75;
   protected int guiLeft;
   protected int guiTop;
   public final TileEntityGlassWireless wireless;
   public int index = -1;
   public ArrayList<TileEntityGlassMaster> channels;
   public GuiGlassList trackList;

   public GuiProjectorSetter(TileEntityGlassWireless wireless) {
      super(Component.translatable("glass.gui.availableProjectors"));
      this.wireless = wireless;
   }

   protected void init() {
      int var10001 = this.width;
      Objects.requireNonNull(this);
      this.guiLeft = (var10001 - 93) / 2;
      var10001 = this.height;
      Objects.requireNonNull(this);
      this.guiTop = (var10001 - 75) / 2;
      this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), (b) -> this.confirmSelection(false)).bounds(this.guiLeft + 21, this.guiTop + 75 + 2, 50, 20).build());
      this.channels = new ArrayList();
      String playerName = this.minecraft.player.getGameProfile().name();

      for(TileEntityGlassMaster master : EventHandlerClient.knownMasters) {
         if (!master.isRemoved() && (master.setChannel.isEmpty() || master.setChannel.startsWith("public:") || master.setChannel.startsWith(playerName))) {
            this.channels.add(master);
         }
      }

      this.channels.sort(Comparator.comparing((m) -> m.getBlockPos().toShortString()));
      ArrayList<String> labels = new ArrayList();

      for(TileEntityGlassMaster channel : this.channels) {
         String var10000 = channel.setChannel.isEmpty() ? I18n.get("glass.gui.notSet", new Object[0]) : (channel.setChannel.startsWith("public") ? I18n.get("glass.gui.public", new Object[0]) : "");
         String var11;
         if (!channel.setChannel.isEmpty()) {
            var11 = channel.setChannel;
            var11 = " " + var11.substring(channel.setChannel.indexOf(":") + 1);
         } else {
            var11 = "";
         }

         String info = var10000 + var11;
         info = info + " (" + channel.getBlockPos().getX() + ", " + channel.getBlockPos().getY() + ", " + channel.getBlockPos().getZ() + ")";
         labels.add(info);
      }

      this.index = -1;
      this.trackList = new GuiGlassList(this.minecraft, 83, 53, this.guiTop + 11, this.guiTop + 75 - 5, this.guiLeft + 5, 8, labels, (i) -> i % 2 == 0 ? 16777215 : 11184810, (i, doubleClick) -> {
         this.index = i;
         if (doubleClick) {
            this.confirmSelection(true);
         }

      });
      this.addWidget(this.trackList);
   }

   public void confirmSelection(boolean doubleClick) {
      if (this.index >= 0 && this.index < this.channels.size()) {
         GlassNetwork.sendToServer(new PacketSetProjector(this.wireless.getBlockPos(), ((TileEntityGlassMaster)this.channels.get(this.index)).getBlockPos()));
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
      gg.pose().pushMatrix();
      gg.pose().scale(0.5F, 0.5F);
      gg.text(this.font, Component.translatable("glass.gui.availableProjectors"), (int)((float)(this.guiLeft + 5) / 0.5F), (int)((float)(this.guiTop + 5) / 0.5F), 16777215, true);
      gg.pose().popMatrix();
   }

   public boolean isPauseScreen() {
      return true;
   }
}
