package me.ichun.mods.glass.client.gui;

import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Random;
import me.ichun.mods.glass.GeneralLaymansAestheticSpyingScreen;
import me.ichun.mods.glass.common.packet.GlassNetwork;
import me.ichun.mods.glass.common.packet.PacketWirelessOrder;
import me.ichun.mods.glass.common.tileentity.TileEntityGlassMaster;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class GuiWirelessOrder extends Screen {
   public static final Identifier TEX_BACKGROUND = Identifier.fromNamespaceAndPath("generallaymansaestheticspyingscreen", "textures/gui/wireless_order.png");
   public final int xSize = 170;
   public final int ySize = 75;
   protected int guiLeft;
   protected int guiTop;
   public final TileEntityGlassMaster master;
   public int index = -1;
   public ArrayList<BlockPos> channels;
   public GuiGlassList trackList;
   public float rotateX = 0.0F;
   public float rotateY = 0.0F;
   public float scale = 1.0F;
   public boolean hasClicked = false;

   public GuiWirelessOrder(TileEntityGlassMaster master) {
      super(Component.translatable("glass.gui.wirelessExtensionOrder"));
      this.master = master;
   }

   protected void init() {
      int var10001 = this.width;
      Objects.requireNonNull(this);
      this.guiLeft = (var10001 - 170) / 2;
      var10001 = this.height;
      Objects.requireNonNull(this);
      this.guiTop = (var10001 - 75) / 2;
      this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), (b) -> this.confirmSelection()).bounds(this.guiLeft + 60, this.guiTop + 75 + 2, 50, 20).build());
      this.addRenderableWidget(Button.builder(Component.empty(), (b) -> this.minecraft.setScreenAndShow(new GuiChannelSetterProjector(this.master))).bounds(this.guiLeft + 170 + 1, this.guiTop, 20, 20).build());
      this.addRenderableWidget(Button.builder(Component.literal("^"), (b) -> this.moveUp()).bounds(this.guiLeft + 170 + 1, this.guiTop + 21, 20, 20).build());
      this.addRenderableWidget(Button.builder(Component.literal("v"), (b) -> this.moveDown()).bounds(this.guiLeft + 170 + 1, this.guiTop + 41, 20, 20).build());
      if (this.channels == null) {
         this.channels = new ArrayList(this.master.wirelessPos);
      }

      this.rebuildList();
      this.rotateX = 0.0F;
      this.rotateY = 0.0F;
   }

   private void rebuildList() {
      if (this.trackList != null) {
         this.removeWidget(this.trackList);
      }

      ArrayList<String> labels = new ArrayList();

      for(BlockPos pos : this.channels) {
         int var10001 = pos.getX();
         labels.add("(" + var10001 + ", " + pos.getY() + ", " + pos.getZ() + ")");
      }

      this.trackList = new GuiGlassList(this.minecraft, 83, 53, this.guiTop + 11, this.guiTop + 75 - 5, this.guiLeft + 5, 8, labels, (i) -> getRandomColourFromString((String)labels.get(i)), (i, doubleClick) -> this.index = i);
      this.trackList.setIndex(this.index);
      this.addWidget(this.trackList);
   }

   public static int getRandomColourFromString(String s) {
      return (new Random((long)s.hashCode())).nextInt(16777215);
   }

   private void moveUp() {
      if (this.index > 0 && this.index < this.channels.size()) {
         BlockPos pos = (BlockPos)this.channels.remove(this.index);
         this.channels.add(this.index - 1, pos);
         --this.index;
         this.rebuildList();
      }

   }

   private void moveDown() {
      if (this.index >= 0 && this.index < this.channels.size() - 1) {
         BlockPos pos = (BlockPos)this.channels.remove(this.index);
         this.channels.add(this.index + 1, pos);
         ++this.index;
         this.rebuildList();
      }

   }

   public void confirmSelection() {
      GlassNetwork.sendToServer(new PacketWirelessOrder(this.master.getBlockPos(), this.channels));
      this.onClose();
   }

   public void tick() {
      if (!this.hasClicked) {
         this.rotateX += 2.5F;
      }

   }

   public boolean keyPressed(KeyEvent event) {
      int keyCode = event.key();
      if (keyCode == 261 && this.index >= 0 && this.index < this.channels.size()) {
         this.channels.remove(this.index);
         --this.index;
         this.rebuildList();
         return true;
      } else {
         return super.keyPressed(event);
      }
   }

   private boolean inPreview(double mouseX, double mouseY) {
      return mouseX > (double)(this.guiLeft + 100) && mouseX < (double)(this.guiLeft + 165) && mouseY > (double)(this.guiTop + 5) && mouseY < (double)(this.guiTop + 70);
   }

   public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
      if (event.button() == 0 && this.inPreview(event.x(), event.y())) {
         this.hasClicked = true;
         this.rotateX += (float)dragX;
         this.rotateY += (float)dragY;
         return true;
      } else {
         return super.mouseDragged(event, dragX, dragY);
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double delta) {
      if (this.inPreview(mouseX, mouseY)) {
         this.scale += 0.1F * (float)delta;
         if (this.scale < 0.1F) {
            this.scale = 0.1F;
         }

         return true;
      } else {
         return super.mouseScrolled(mouseX, mouseY, deltaX, delta);
      }
   }

   public void extractBackground(GuiGraphicsExtractor gg, int mouseX, int mouseY, float partialTick) {
      this.extractTransparentBackground(gg);
      gg.blit(RenderPipelines.GUI_TEXTURED, TEX_BACKGROUND, this.guiLeft, this.guiTop, 0.0F, 0.0F, 170, 75, 256, 256);
   }

   public void extractRenderState(GuiGraphicsExtractor gg, int mouseX, int mouseY, float partialTick) {
      super.extractRenderState(gg, mouseX, mouseY, partialTick);
      this.trackList.extractRenderState(gg, mouseX, mouseY, partialTick);
      gg.fill(this.guiLeft + 100, this.guiTop + 5, this.guiLeft + 165, this.guiTop + 70, -12303292);
      if (!this.channels.isEmpty() && this.channels.size() != 1) {
         // 26.3 PORT NOTE: the original drew a rotating 3D preview with the removed Tesselator/BufferUploader
         // path. This is a flat projection of the same channel positions (white = projector).
         // TODO: restore the 3D preview on the new render pipeline.
         gg.enableScissor(this.guiLeft + 100, this.guiTop + 5, this.guiLeft + 165, this.guiTop + 70);
         Direction face = this.master.placingFace;
         BlockPos origin = this.master.getBlockPos();
         int cx = this.guiLeft + 135;
         int cy = this.guiTop + 40;
         float unit = 4.0F * this.scale;
         gg.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFFFFFFF);

         for(BlockPos pos : this.channels) {
            int dx = pos.getX() - origin.getX();
            int dy = pos.getY() - origin.getY();
            int dz = pos.getZ() - origin.getZ();
            float u;
            float v;
            switch (face.getAxis()) {
               case X -> { u = (float)dz; v = (float)(-dy); }
               case Y -> { u = (float)dx; v = (float)dz; }
               default -> { u = (float)dx; v = (float)(-dy); }
            }

            int px = cx + Math.round(u * unit);
            int py = cy + Math.round(v * unit);
            String name = "(" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")";
            gg.fill(px - 1, py - 1, px + 2, py + 2, 0xFF000000 | getRandomColourFromString(name));
         }

         gg.disableScissor();
      }

      gg.item(new ItemStack((ItemLike)GeneralLaymansAestheticSpyingScreen.ITEM_GLASS_MASTER.get()), this.guiLeft + 170 + 3, this.guiTop + 2);
      gg.pose().pushMatrix();
      gg.pose().scale(0.5F, 0.5F);
      gg.text(this.font, Component.translatable("glass.gui.wirelessExtensionOrder"), (int)((float)(this.guiLeft + 5) / 0.5F), (int)((float)(this.guiTop + 5) / 0.5F), 16777215, true);
      gg.pose().popMatrix();
   }

   public boolean isPauseScreen() {
      return true;
   }
}
