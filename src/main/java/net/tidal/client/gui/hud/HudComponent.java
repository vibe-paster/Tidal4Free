package net.tidal.client.gui.hud;

import lombok.Generated;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.Window;
import net.minecraft.util.math.MathHelper;
import net.tidal.client.gui.DrawableComponent;
import net.tidal.client.gui.Interactable;
import net.tidal.client.gui.Mouse;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.module.impl.hud.HudModule;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Easing;
import net.tidal.client.impl.render.animation.Animation;

public class HudComponent extends DrawableComponent implements Interactable {
   private final HudModule hudModule;
   private float x;
   private float y;
   private float px;
   private float py;
   private float width;
   private float height;
   private boolean dragging;
   protected final Animation hoverAnim;

   public HudComponent(HudModule hudModule, int x, int y) {
      this.hudModule = hudModule;
      this.x = (float)x;
      this.y = (float)y;
      this.hoverAnim = new Animation(false, 150.0F, Easing.LINEAR);
   }

   public float getX() {
      return this.x - this.hudModule.getHitboxPaddingLeft();
   }

   public float getWidth() {
      return this.width + this.hudModule.getHitboxPaddingLeft() + this.hudModule.getHitboxPaddingRight();
   }

   public void drawComponent(DrawContext context, float mouseX, float mouseY, float delta) {
      Mouse mouse = HudGuiScreen.INSTANCE.getMouse();
      if (this.isDragging()) {
         this.x += (float)((int)(mouse.getMouseX() - this.px));
         this.y += (float)((int)(mouse.getMouseY() - this.py));
         int screenWidth = context.getScaledWindowWidth();
         int screenHeight = context.getScaledWindowHeight();
         this.x = MathHelper.clamp(this.x, this.hudModule.getHitboxPaddingLeft(), (float)screenWidth - this.width - this.hudModule.getHitboxPaddingRight());
         this.y = MathHelper.clamp(this.y, 0.0F, (float)screenHeight - this.height);
         this.updateAnchor();
         this.checkHovered();
      }

      this.hoverAnim.setState(Mouse.isHovering((double)mouseX, (double)mouseY, this.getX(), this.y, this.getWidth(), this.height));
      int color = ColorUtil.brighten(6579300, 70, (float)this.hoverAnim.getFactor());
      this.drawRect(context, this.getX(), this.y, this.getWidth(), this.height, color);
      this.hudModule.setX(this.x);
      this.hudModule.setY(this.y);
      this.hudModule.drawGuiComponent(context, delta);
      this.width = this.hudModule.getWidth();
      this.height = this.hudModule.getHeight();
      this.px = mouse.getMouseX();
      this.py = mouse.getMouseY();
   }

   public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
   }

   public void mouseReleased(double mouseX, double mouseY, int button) {
      this.dragging = false;
   }

   public void keyPressed(int keyCode, int scanCode, int modifiers) {
   }

   public void charTyped(char chr, int modifiers) {
   }

   private boolean checkHovered() {
      for(HudModule element : Managers.MODULES.getHudModules()) {
         if (element.getAnchor() != Anchor.None) {
            float ex = element.getX();
            float ey = element.getY();
            float ew = element.getWidth();
            float eh = element.getHeight();
            boolean overlaps = this.getX() + this.getWidth() >= ex && this.getX() <= ex + ew && this.getY() + this.getHeight() >= ey && this.getY() <= ey + eh;
            if (overlaps) {
               this.getHudModule().setIndex(element.getIndex() + 1);
               this.getHudModule().setAnchor(element.getAnchor());
               return false;
            }
         }
      }

      return true;
   }

   private void updateAnchor() {
      Window resolution = mc.getWindow();
      float offset = 10.0F;
      float x = this.getX();
      float y = this.getY();
      float width = this.getWidth();
      float height = this.getHeight();
      float screenWidth = (float)resolution.getScaledWidth();
      float screenHeight = (float)resolution.getScaledHeight();
      boolean nearLeft = x <= offset;
      boolean nearRight = x >= screenWidth - width - offset;
      boolean nearTop = y <= offset;
      boolean nearBottom = y >= screenHeight - height - offset;
      float centerX = screenWidth / 2.0F;
      boolean nearTopMiddle = nearTop && !nearLeft && !nearRight && Math.abs(x + width / 2.0F - centerX) <= offset;
      Anchor found;
      if (nearLeft && nearTop) {
         found = Anchor.Top_Left;
      } else if (nearRight && nearTop) {
         found = Anchor.Top_Right;
      } else if (nearLeft && nearBottom) {
         found = Anchor.Bottom_Left;
      } else if (nearRight && nearBottom) {
         found = Anchor.Bottom_Right;
      } else {
         if (!nearTopMiddle) {
            this.getHudModule().setIndex(0);
            this.getHudModule().setAnchor(Anchor.None);
            return;
         }

         found = Anchor.Middle;
      }

      this.getHudModule().setIndex(Integer.MAX_VALUE);
      this.getHudModule().setAnchor(found);
   }

   public void setX(boolean module, float x) {
      if (module) {
         this.getHudModule().setX(x);
      } else {
         this.x = x;
      }

   }

   public void setY(boolean module, float y) {
      if (module) {
         this.getHudModule().setY(y);
      } else {
         this.y = y;
      }

   }

   @Generated
   public HudModule getHudModule() {
      return this.hudModule;
   }

   @Generated
   public float getY() {
      return this.y;
   }

   @Generated
   public float getPx() {
      return this.px;
   }

   @Generated
   public float getPy() {
      return this.py;
   }

   @Generated
   public float getHeight() {
      return this.height;
   }

   @Generated
   public boolean isDragging() {
      return this.dragging;
   }

   @Generated
   public Animation getHoverAnim() {
      return this.hoverAnim;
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
   public void setPx(float px) {
      this.px = px;
   }

   @Generated
   public void setPy(float py) {
      this.py = py;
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
   public void setDragging(boolean dragging) {
      this.dragging = dragging;
   }
}
