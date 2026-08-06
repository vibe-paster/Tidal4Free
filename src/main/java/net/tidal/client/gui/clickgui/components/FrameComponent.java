package net.tidal.client.gui.clickgui.components;

import lombok.Generated;
import net.tidal.client.gui.DrawableComponent;
import net.tidal.client.gui.Interactable;
import net.tidal.client.gui.clickgui.Frame;
import net.tidal.client.impl.render.Easing;
import net.tidal.client.impl.render.animation.Animation;

public abstract class FrameComponent extends DrawableComponent implements Interactable {
   protected final Frame frame;
   protected float x;
   protected float y;
   protected float width;
   protected float height;
   protected float yOffset;
   protected final Animation hoverAnim;
   protected final Animation drawAnim;

   public FrameComponent(Frame frame, float x, float y, float width, float height) {
      this.frame = frame;
      this.x = x;
      this.y = y;
      this.width = width;
      this.height = height;
      this.hoverAnim = new Animation(false, 150.0F, Easing.LINEAR);
      this.drawAnim = new Animation(true, 100.0F, Easing.LINEAR);
   }

   public void setHoverState(boolean state) {
      this.hoverAnim.setState(state);
   }

   public float getTx() {
      return this.frame.getX() + this.x;
   }

   public float getTy() {
      return this.frame.getY() + this.y + this.yOffset;
   }

   public float getDrawHeight() {
      return (float)((double)this.height * this.drawAnim.getFactor());
   }

   @Generated
   public Frame getFrame() {
      return this.frame;
   }

   @Generated
   public float getX() {
      return this.x;
   }

   @Generated
   public float getY() {
      return this.y;
   }

   @Generated
   public float getWidth() {
      return this.width;
   }

   @Generated
   public float getHeight() {
      return this.height;
   }

   @Generated
   public float getYOffset() {
      return this.yOffset;
   }

   @Generated
   public Animation getHoverAnim() {
      return this.hoverAnim;
   }

   @Generated
   public Animation getDrawAnim() {
      return this.drawAnim;
   }

   @Generated
   public void setX(float x) {
      this.x = x;
   }

   @Generated
   public void setY(float y) {
      this.y = y;
   }

   @Generated
   public void setWidth(float width) {
      this.width = width;
   }

   @Generated
   public void setHeight(float height) {
      this.height = height;
   }

   @Generated
   public void setYOffset(float yOffset) {
      this.yOffset = yOffset;
   }
}
