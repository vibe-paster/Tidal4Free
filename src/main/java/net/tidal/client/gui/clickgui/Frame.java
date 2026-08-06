package net.tidal.client.gui.clickgui;

import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Formatting;
import net.tidal.client.gui.DrawableComponent;
import net.tidal.client.gui.Interactable;
import net.tidal.client.gui.Mouse;
import net.tidal.client.gui.clickgui.components.FrameComponent;
import net.tidal.client.impl.module.client.ClickGuiModule;
import net.tidal.client.impl.render.Easing;
import net.tidal.client.impl.render.Theme;
import net.tidal.client.impl.render.animation.Animation;

public class Frame extends DrawableComponent implements Interactable {
   private final String title;
   private float x;
   private float y;
   private float px;
   private float py;
   private float width;
   private float titleHeight;
   private boolean frameOpen;
   private boolean dragging;
   private final Animation collapseAnim;
   private final ComponentFactory componentFactory = new ComponentFactory();
   protected final List<FrameComponent> components = new ArrayList();
   protected final List<FrameComponent> allComponents = new ArrayList();

   public Frame(String title, float x, float y, float width, float titleHeight) {
      this.title = title;
      this.x = x;
      this.y = y;
      this.width = width;
      this.titleHeight = titleHeight;
      this.frameOpen = true;
      this.collapseAnim = new Animation(true, 150.0F, Easing.CUBIC_IN_OUT);
   }

   public void drawComponent(DrawContext context, float mouseX, float mouseY, float delta) {
      Mouse mouse = ClickGuiScreen.INSTANCE.getMouse();
      if (this.isDragging()) {
         this.x += mouse.getMouseX() - this.px;
         this.y += mouse.getMouseY() - this.py;
      }

      Theme theme = ClickGuiScreen.INSTANCE.getTheme();
      float frameHeight = this.getComponentHeight() + ClickGuiModule.INSTANCE.getScale();
      this.drawOutline(context, this.x, this.y, this.width, this.titleHeight + (float)((int)((double)frameHeight * this.collapseAnim.getFactor())), 0.6F, theme.getOutlineColor());
      this.drawShadedRect(context, this.x, this.y, this.width, this.titleHeight, theme.getBackgroundColor());
      this.drawShadedRect(context, this.x, this.y, this.width, this.titleHeight, theme.getTitleColor());
      this.drawText(context, this.title, this.x + 3.0F, this.y + 5.0F, theme.getTextColor());
      if (ClickGuiModule.INSTANCE.shouldShowCount()) {
         String var10000 = String.valueOf(Formatting.GRAY);
         String sizeText = var10000 + "[" + String.valueOf(Formatting.RESET) + this.components.size() + String.valueOf(Formatting.GRAY) + "]";
         this.drawText(context, sizeText, this.x + this.width - (float)this.getTextWidth(sizeText) - 2.0F, this.y + 5.0F, theme.getTextColor());
      }

      if (this.collapseAnim.getFactor() > (double)0.0F) {
         this.enableScissor(context, this.x, this.y + this.titleHeight, this.x + this.width, this.y + this.titleHeight + (float)((int)((double)frameHeight * this.collapseAnim.getFactor())));
         this.drawShadedRect(context, this.x, this.y + this.titleHeight, this.width, frameHeight, theme.getBackgroundColor());
         float yOffset = 0.0F;

         for(FrameComponent component : this.components) {
            component.setYOffset(yOffset);
            component.drawComponent(context, mouseX, mouseY, delta);
            if (component instanceof ModuleComponent) {
               ModuleComponent component1 = (ModuleComponent)component;
               if (component instanceof ModuleComponent) {
                  ModuleComponent c1 = (ModuleComponent)component;
                  yOffset += c1.getScaledHeight();
               }
            }
         }

         this.disableScissor(context);
      }

      this.px = mouse.getMouseX();
      this.py = mouse.getMouseY();
   }

   public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
      if (Mouse.isHovering(mouseX, mouseY, this.x, this.y, this.width, this.titleHeight) && mouseButton == 1) {
         this.frameOpen = !this.frameOpen;
         this.collapseAnim.setState(this.frameOpen);
         this.collapseAnim.setEasing(this.frameOpen ? Easing.CUBIC_OUT : Easing.CUBIC_IN);
      }

      if (this.frameOpen) {
         for(FrameComponent component : this.components) {
            component.mouseClicked(mouseX, mouseY, mouseButton);
         }
      }

   }

   public void mouseReleased(double mouseX, double mouseY, int button) {
      if (this.frameOpen) {
         for(FrameComponent component : this.components) {
            component.mouseReleased(mouseX, mouseY, button);
         }
      }

   }

   public void keyPressed(int keyCode, int scanCode, int modifiers) {
      if (this.frameOpen) {
         for(FrameComponent component : this.components) {
            component.keyPressed(keyCode, scanCode, modifiers);
         }
      }

   }

   public void charTyped(char chr, int modifiers) {
      if (this.frameOpen) {
         for(FrameComponent component : this.components) {
            component.charTyped(chr, modifiers);
         }
      }

   }

   public float getComponentHeight() {
      float frameHeight = 2.0F;

      for(FrameComponent component : this.components) {
         float height = component.getHeight() + 1.0F;
         if (component instanceof ModuleComponent c1) {
            height += c1.getScaledHeight();
         }

         frameHeight += height;
      }

      return frameHeight;
   }

   @Generated
   public String getTitle() {
      return this.title;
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
   public float getPx() {
      return this.px;
   }

   @Generated
   public float getPy() {
      return this.py;
   }

   @Generated
   public float getWidth() {
      return this.width;
   }

   @Generated
   public float getTitleHeight() {
      return this.titleHeight;
   }

   @Generated
   public boolean isFrameOpen() {
      return this.frameOpen;
   }

   @Generated
   public boolean isDragging() {
      return this.dragging;
   }

   @Generated
   public Animation getCollapseAnim() {
      return this.collapseAnim;
   }

   @Generated
   public ComponentFactory getComponentFactory() {
      return this.componentFactory;
   }

   @Generated
   public List<FrameComponent> getComponents() {
      return this.components;
   }

   @Generated
   public List<FrameComponent> getAllComponents() {
      return this.allComponents;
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
   public void setTitleHeight(float titleHeight) {
      this.titleHeight = titleHeight;
   }

   @Generated
   public void setFrameOpen(boolean frameOpen) {
      this.frameOpen = frameOpen;
   }

   @Generated
   public void setDragging(boolean dragging) {
      this.dragging = dragging;
   }
}
