package net.tidal.client.impl.module.impl.hud;

import java.util.function.Supplier;
import lombok.Generated;
import net.minecraft.client.gui.DrawContext;
import net.tidal.client.impl.render.Easing;
import net.tidal.client.impl.render.animation.Animation;
import net.tidal.client.impl.render.animation.Smoother;
import net.tidal.client.impl.render.animation.UnboundAnimation;

public class DynamicEntry {
   private final DynamicHudModule module;
   private final Supplier<String> text;
   private final UnboundAnimation animation;
   protected final Animation yAnimation;
   private Supplier<Boolean> drawing;
   private boolean lastState;
   private float lastWidth;
   private float height;
   private final Smoother ySmoother = new Smoother();
   private boolean ySeeded;

   public DynamicEntry(DynamicHudModule mod, Supplier<String> text, Supplier<Boolean> drawing) {
      this.module = mod;
      this.text = text;
      this.drawing = drawing;
      this.lastState = (Boolean)drawing.get();
      this.animation = new UnboundAnimation(450, Easing.SINE_OUT);
      this.yAnimation = new Animation(false, 240.0F);
      this.height = 10.0F;
   }

   public void draw(DrawContext context, float x, float y, float currentOffset, float tickDelta) {
      if ((Boolean)this.drawing.get() || !this.isDone()) {
         boolean left = this.getModule().isLeft();
         boolean top = this.getModule().isTop();
         float paddingX = left ? 2.0F : -2.0F;
         float paddingY = top ? 2.0F : 0.0F;
         this.getModule().setOffset((float)((double)currentOffset + (double)this.height * this.yAnimation.getFactor()));
         if (!this.ySeeded) {
            this.ySmoother.setSmoothedValue((double)currentOffset);
            this.ySeeded = true;
         }

         double renderOffset = this.ySmoother.smooth((double)currentOffset, (double)10.0F, (double)tickDelta * 0.05);
         String current = (String)this.text.get();
         float width = (float)this.getModule().getTextWidth(current);
         float renderX = (float)((int)(x - (left ? width : 0.0F))) + paddingX;
         float renderY = (float)((int)((double)y + renderOffset)) + paddingY;
         boolean drawing = (Boolean)this.drawing.get();
         if (this.lastState != drawing) {
            this.animation.setPrev(this.animation.get());
         }

         this.lastState = drawing;
         if (drawing) {
            width = left ? width : -width;
            this.animation.setEasing(width > this.lastWidth ? Easing.SMOOTH_STEP : Easing.SINE_OUT);
            this.lastWidth = width;
            renderX += this.animation.get(width);
            this.yAnimation.setState(true);
         } else if (!this.isDone()) {
            this.animation.setEasing(Easing.SINE_IN);
            renderX += this.animation.get(left ? -width + width - 2.0F : 2.0F);
            if (this.animation.getFactor() > 0.1) {
               this.yAnimation.setState(false);
            }
         }

         this.drawText(context, current, renderX, renderY);
      }
   }

   public void drawText(DrawContext context, String string, float x, float y) {
      this.getModule().drawTextTransparency(context.getMatrices(), string, x, y, (float)this.yAnimation.getFactor());
   }

   public boolean isDrawing() {
      return (Boolean)this.drawing.get();
   }

   public boolean isDone() {
      return this.yAnimation.getFactor() < 0.01;
   }

   @Generated
   public DynamicHudModule getModule() {
      return this.module;
   }

   @Generated
   public Supplier<String> getText() {
      return this.text;
   }

   @Generated
   public UnboundAnimation getAnimation() {
      return this.animation;
   }

   @Generated
   public Animation getYAnimation() {
      return this.yAnimation;
   }

   @Generated
   public Supplier<Boolean> getDrawing() {
      return this.drawing;
   }

   @Generated
   public boolean isLastState() {
      return this.lastState;
   }

   @Generated
   public float getLastWidth() {
      return this.lastWidth;
   }

   @Generated
   public float getHeight() {
      return this.height;
   }

   @Generated
   public Smoother getYSmoother() {
      return this.ySmoother;
   }

   @Generated
   public boolean isYSeeded() {
      return this.ySeeded;
   }

   @Generated
   public void setDrawing(Supplier<Boolean> drawing) {
      this.drawing = drawing;
   }

   @Generated
   public void setLastState(boolean lastState) {
      this.lastState = lastState;
   }

   @Generated
   public void setLastWidth(float lastWidth) {
      this.lastWidth = lastWidth;
   }

   @Generated
   public void setHeight(float height) {
      this.height = height;
   }

   @Generated
   public void setYSeeded(boolean ySeeded) {
      this.ySeeded = ySeeded;
   }
}
