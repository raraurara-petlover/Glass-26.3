package me.ichun.mods.glass.client.gui;

import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.input.KeyEvent;
import java.util.Objects;
import me.ichun.mods.glass.common.packet.GlassNetwork;
import me.ichun.mods.glass.common.packet.PacketSetChannel;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassTerminal;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class GuiChannelSetter extends Screen {
   public static final Identifier TEX_BACKGROUND = Identifier.fromNamespaceAndPath("generallaymansaestheticspyingscreen", "textures/gui/channel_set.png");
   public final int xSize = 93;
   public final int ySize = 75;
   protected int guiLeft;
   protected int guiTop;
   public final TileEntityGlassTerminal terminal;
   public EditBox channelName;
   public boolean isPublicChannel;
   private Button publicButton;

   public GuiChannelSetter(TileEntityGlassTerminal terminal) {
      super(Component.translatable("glass.gui.channelName"));
      this.terminal = terminal;
   }

   protected void init() {
      int var10001 = this.width;
      Objects.requireNonNull(this);
      this.guiLeft = (var10001 - 93) / 2;
      var10001 = this.height;
      Objects.requireNonNull(this);
      this.guiTop = (var10001 - 75) / 2;
      Font var10003 = this.font;
      int var10004 = this.guiLeft + 7;
      int var10005 = this.guiTop + 17;
      Objects.requireNonNull(this.font);
      this.channelName = new EditBox(var10003, var10004, var10005, 80, 9 + 4, Component.empty());
      this.channelName.setMaxLength(15);
      this.channelName.setTextColor(16777215);
      this.channelName.setValue(this.terminal.channelName.isEmpty() ? "" : this.terminal.channelName.substring(this.terminal.channelName.indexOf(":") + 1));
      this.addRenderableWidget(this.channelName);
      this.setInitialFocus(this.channelName);
      this.isPublicChannel = !this.terminal.channelName.isEmpty() && this.terminal.channelName.contains("public");
      this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), (b) -> this.confirm()).bounds(this.guiLeft + 21, this.guiTop + 75 + 2, 50, 20).build());
      this.publicButton = (Button)this.addRenderableWidget(Button.builder(Component.translatable(this.isPublicChannel ? "gui.yes" : "gui.no"), (b) -> this.togglePublic()).bounds(this.guiLeft + 6, this.guiTop + 47, 82, 20).build());
   }

   private void togglePublic() {
      this.isPublicChannel = !this.isPublicChannel;
      this.publicButton.setMessage(Component.translatable(this.isPublicChannel ? "gui.yes" : "gui.no"));
   }

   public boolean keyPressed(KeyEvent event) {
      int keyCode = event.key();
      if (keyCode == 258 && this.channelName.isFocused()) {
         this.togglePublic();
         return true;
      } else if (keyCode != 257 && keyCode != 335) {
         if (keyCode == 256 && this.channelName.isFocused() && !this.channelName.getValue().isEmpty()) {
            this.channelName.setValue("");
            this.channelName.setFocused(false);
            return true;
         } else {
            return super.keyPressed(event);
         }
      } else {
         this.confirm();
         return true;
      }
   }

   public void extractBackground(GuiGraphicsExtractor gg, int mouseX, int mouseY, float partialTick) {
      this.extractTransparentBackground(gg);
      gg.blit(RenderPipelines.GUI_TEXTURED, TEX_BACKGROUND, this.guiLeft, this.guiTop, 0.0F, 0.0F, 93, 75, 256, 256);
   }

   public void extractRenderState(GuiGraphicsExtractor gg, int mouseX, int mouseY, float partialTick) {
      super.extractRenderState(gg, mouseX, mouseY, partialTick);
      gg.text(this.font, Component.translatable("glass.gui.channelName"), this.guiLeft + 8, this.guiTop + 6, 16777215, true);
      gg.text(this.font, Component.translatable("glass.gui.publicChannel"), this.guiLeft + 8, this.guiTop + 37, 16777215, true);
   }

   public void confirm() {
      BlockPos var10002 = this.terminal.getBlockPos();
      String var10003 = this.isPublicChannel ? "public:" : this.minecraft.player.getGameProfile().name() + ":";
      GlassNetwork.sendToServer(new PacketSetChannel(var10002, var10003 + this.channelName.getValue()));
      this.onClose();
   }

   public boolean isPauseScreen() {
      return true;
   }
}
