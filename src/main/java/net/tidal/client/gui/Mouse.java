package net.tidal.client.gui;

import lombok.Generated;

public class Mouse {
   private float mouseX;
   private float mouseY;
   private boolean rightClicked;
   private boolean rightHeld;
   private boolean leftClicked;
   private boolean leftHeld;

   public boolean isHovering(float x1, float y1, float x2, float y2) {
      return isHovering((double)this.mouseX, (double)this.mouseY, x1, y1, x2, y2);
   }

   public static boolean isHovering(double mouseX, double mouseY, float x1, float y1, float x2, float y2) {
      return mouseX >= (double)x1 && mouseX <= (double)(x1 + x2) && mouseY >= (double)y1 && mouseY <= (double)(y1 + y2);
   }

   @Generated
   public float getMouseX() {
      return this.mouseX;
   }

   @Generated
   public float getMouseY() {
      return this.mouseY;
   }

   @Generated
   public boolean isRightClicked() {
      return this.rightClicked;
   }

   @Generated
   public boolean isRightHeld() {
      return this.rightHeld;
   }

   @Generated
   public boolean isLeftClicked() {
      return this.leftClicked;
   }

   @Generated
   public boolean isLeftHeld() {
      return this.leftHeld;
   }

   @Generated
   public void setMouseX(float mouseX) {
      this.mouseX = mouseX;
   }

   @Generated
   public void setMouseY(float mouseY) {
      this.mouseY = mouseY;
   }

   @Generated
   public void setRightClicked(boolean rightClicked) {
      this.rightClicked = rightClicked;
   }

   @Generated
   public void setRightHeld(boolean rightHeld) {
      this.rightHeld = rightHeld;
   }

   @Generated
   public void setLeftClicked(boolean leftClicked) {
      this.leftClicked = leftClicked;
   }

   @Generated
   public void setLeftHeld(boolean leftHeld) {
      this.leftHeld = leftHeld;
   }
}
