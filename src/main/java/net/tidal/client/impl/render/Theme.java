package net.tidal.client.impl.render;

import java.awt.Color;
import lombok.Generated;
import net.tidal.client.impl.render.animation.Animation;

public class Theme {
   private final Animation fadeAnimation;
   private int titleColor;
   private int componentColor;
   private int textColor;
   private int backgroundColor;
   private int outlineColor;
   private int activeModuleColor;

   public void setTitleColor(Color color) {
      this.titleColor = color.getRGB();
   }

   public void setComponentColor(Color color) {
      this.componentColor = ColorUtil.withTransparency(color, 0.85F);
   }

   public void setTextColor(Color color) {
      this.textColor = color.getRGB();
   }

   public void setBackgroundColor(Color color) {
      this.backgroundColor = color.getRGB();
   }

   public void setOutlineColor(Color color) {
      this.outlineColor = color.getRGB();
   }

   public void setActiveModuleColor(Color color) {
      this.activeModuleColor = color.getRGB();
   }

   public int getTitleColor() {
      return this.getColor(this.titleColor, 1.0F);
   }

   public int getOutlineColor() {
      return this.getColor(this.outlineColor, 1.0F);
   }

   public int getActiveModuleColor() {
      return this.getColor(this.activeModuleColor, 1.0F);
   }

   public int getComponentColor() {
      return this.getComponentColor(1.0F);
   }

   public int getComponentColor(float transparency) {
      return this.getColor(this.componentColor, transparency);
   }

   public int getTextColor() {
      return this.getTextColor(1.0F);
   }

   public int getTextColor(float transparency) {
      return this.getColor(this.textColor, transparency);
   }

   public int getBackgroundColor() {
      return this.getColor(this.backgroundColor, 1.0F);
   }

   public int getColor(int color, float transparency) {
      return ColorUtil.withTransparency(color, (float)this.fadeAnimation.getFactor() * transparency);
   }

   @Generated
   public Theme(Animation fadeAnimation) {
      this.fadeAnimation = fadeAnimation;
   }
}
