package me.ichun.mods.glass.client.gui;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.IntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class GuiGlassList extends ObjectSelectionList<GuiGlassList.GlassEntry> {
   private final BiConsumer<Integer, Boolean> clickCallback;

   public GuiGlassList(Minecraft mc, int width, int height, int top, int bottom, int left, int entryHeight, List<String> labels, IntFunction<Integer> colorProvider, BiConsumer<Integer, Boolean> clickCallback) {
      super(mc, width, bottom - top, top, entryHeight);
      this.clickCallback = clickCallback;
      this.setX(left);

      for(int i = 0; i < labels.size(); ++i) {
         this.addEntry(new GlassEntry(labels.get(i), colorProvider.apply(i), i));
      }
   }

   public void setIndex(int index) {
      if (index >= 0 && index < this.getItemCount()) {
         this.setSelected(this.children().get(index));
      }
   }

   @Override
   public int getRowWidth() {
      return this.width - 8;
   }

   @Override
   protected int scrollBarX() {
      return this.getX() + this.width - 5;
   }

   @Override
   public int getRowLeft() {
      return this.getX() + 2;
   }

   @Override
   protected void extractListBackground(GuiGraphicsExtractor gg) {
   }

   @Override
   protected void extractListSeparators(GuiGraphicsExtractor gg) {
   }

   public class GlassEntry extends ObjectSelectionList.Entry<GlassEntry> {
      public final String label;
      public final int color;
      public final int index;

      public GlassEntry(String label, int color, int index) {
         this.label = label;
         this.color = color;
         this.index = index;
      }

      @Override
      public void extractContent(GuiGraphicsExtractor gg, int mouseX, int mouseY, boolean hovered, float partialTick) {
         gg.pose().pushMatrix();
         gg.pose().scale(0.5F, 0.5F);
         String name = GuiGlassList.this.minecraft.font.plainSubstrByWidth(this.label, (this.getContentWidth() - 6) * 2);
         gg.text(GuiGlassList.this.minecraft.font, name, (this.getContentX() + 2) * 2, this.getContentY() * 2, this.color, true);
         gg.pose().popMatrix();
      }

      @Override
      public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
         GuiGlassList.this.setSelected(this);
         GuiGlassList.this.clickCallback.accept(this.index, doubleClick);
         return true;
      }

      @Override
      public Component getNarration() {
         return Component.literal(this.label);
      }
   }
}
