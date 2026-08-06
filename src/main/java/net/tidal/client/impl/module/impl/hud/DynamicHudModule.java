package net.tidal.client.impl.module.impl.hud;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import lombok.Generated;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.tidal.client.impl.module.client.HudGuiModule;
import net.tidal.client.impl.render.ColorUtil;

public abstract class DynamicHudModule extends HudModule {
   protected final List<DynamicEntry> hudEntries = new CopyOnWriteArrayList();
   protected float offset = 0.0F;
   protected float width = 0.0F;
   protected boolean left;
   protected boolean top;

   public DynamicHudModule(String name, String description, int x, int y) {
      super(name, description, (float)x, (float)y);
   }

   public abstract void loadEntries();

   public void onEnable() {
      this.loadEntries();
   }

   public void onDisable() {
      this.hudEntries.clear();
   }

   public void drawHudComponent(DrawContext context, float tickDelta) {
      this.drawEntries(context, tickDelta);
      this.cacheWidth();
      float center = (float)mc.getWindow().getScaledHeight() / 2.0F;
      this.top = !(this.getY() + this.getHeight() / 2.0F > center);
      this.left = this.getX() + this.getWidth() / 2.0F < (float)mc.getWindow().getScaledWidth() / 2.0F;
   }

   public float getWidth() {
      return this.width;
   }

   public float getHeight() {
      return this.offset;
   }

   public void drawEntries(DrawContext context, float tickDelta) {
      this.offset = 0.0F;
      this.sortEntries();

      for(DynamicEntry entry : this.getHudEntries()) {
         if (entry.isDrawing() || !entry.isDone()) {
            entry.draw(context, this.getX() + (this.isLeft() ? 0.0F : this.getWidth()), this.getY(), this.offset, tickDelta);
         }
      }

   }

   public void sortEntries() {
      this.getHudEntries().sort(Comparator.comparingDouble((entry) -> (double)(this.getTextWidth((String)entry.getText().get()) * (this.top ? -1 : 1))));
   }

   public void cacheWidth() {
      int result = 0;

      for(DynamicEntry entry : this.getHudEntries()) {
         if (entry.isDrawing() || !entry.isDone()) {
            result = Math.max(result, this.getTextWidth((String)entry.getText().get()));
         }
      }

      this.width = (float)result;
   }

   public void drawTextTransparency(MatrixStack matrices, String text, float x, float y, float transparency) {
      this.drawTextTransparency(matrices, text, x, y, HudGuiModule.INSTANCE.getColor((int)y), transparency);
   }

   public void drawTextTransparency(MatrixStack matrices, String text, float x, float y, int color, float transparency) {
      int c = ColorUtil.withTransparency(color, transparency);
      this.drawText(matrices, text, x, y, c);
   }

   @Generated
   public List<DynamicEntry> getHudEntries() {
      return this.hudEntries;
   }

   @Generated
   public float getOffset() {
      return this.offset;
   }

   @Generated
   public boolean isLeft() {
      return this.left;
   }

   @Generated
   public boolean isTop() {
      return this.top;
   }

   @Generated
   public void setOffset(float offset) {
      this.offset = offset;
   }

   @Generated
   public void setWidth(float width) {
      this.width = width;
   }

   @Generated
   public void setLeft(boolean left) {
      this.left = left;
   }

   @Generated
   public void setTop(boolean top) {
      this.top = top;
   }
}
