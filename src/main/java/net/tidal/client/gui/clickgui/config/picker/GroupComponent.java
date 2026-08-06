package net.tidal.client.gui.clickgui.config.picker;

import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import net.minecraft.client.gui.DrawContext;
import net.tidal.client.api.config.Config;
import net.tidal.client.gui.Mouse;
import net.tidal.client.gui.clickgui.ClickGuiScreen;
import net.tidal.client.gui.clickgui.Frame;
import net.tidal.client.gui.clickgui.ModuleComponent;
import net.tidal.client.gui.clickgui.config.ConfigComponent;
import net.tidal.client.impl.module.client.ClickGuiModule;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Easing;
import net.tidal.client.impl.render.Theme;

public class GroupComponent extends ExpandableComponent<Void> {
   private final List<ConfigComponent<?>> components = new ArrayList();

   public GroupComponent(Config<Void> config, ModuleComponent moduleComponent, Frame frame, float x, float y, float frameWidth, float frameHeight) {
      super(config, moduleComponent, frame, x, y, frameWidth, frameHeight);
   }

   public void drawComponent(DrawContext context, float mouseX, float mouseY, float delta) {
      boolean hovering = Mouse.isHovering((double)mouseX, (double)mouseY, this.getTx(), this.getTy(), this.width, this.height);
      this.setHoverState(hovering);
      Theme theme = ClickGuiScreen.INSTANCE.getTheme();
      float scale = ClickGuiModule.INSTANCE.getScale();
      int color = ColorUtil.brighten(theme.getActiveModuleColor(), 70, (float)this.hoverAnim.getFactor());
      this.drawShadedRect(context, this.getTx(), this.getTy(), this.width, this.height, color);
      this.drawText(context, this.getConfig().getName(), this.getTx() + 3.0F, this.getTy() + 4.0F, theme.getTextColor());
      String dotsText = "...";
      this.drawText(context, dotsText, this.getTx() + this.width - (float)this.getTextWidth(dotsText) - 1.0F, this.getTy() + 4.0F, theme.getTextColor());
      this.enableScissor(context, this.getTx(), this.getTy() + this.height, this.getTx() + this.width, this.getTy() + this.height + this.getComponentHeight());
      float configY = this.height + 2.0F;
      if (this.collapseAnim.getFactor() > (double)0.01F) {
         for(ConfigComponent<?> component : this.components) {
            component.getDrawAnim().setState(component.getConfig().isVisible());
            if (component.getDrawAnim().getFactor() > 0.01) {
               float totalHeight = component.getHeight() + (float)Math.floor((double)ClickGuiModule.INSTANCE.getScale());
               if (component instanceof ExpandableComponent) {
                  ExpandableComponent<?> c = (ExpandableComponent)component;
                  totalHeight += c.getComponentHeight();
               }

               totalHeight *= (float)component.getDrawAnim().getFactor();
               this.enableScissor(context, component.getTx(), component.getTy(), component.getTx() + component.getWidth(), component.getTy() + totalHeight);
               component.setY(this.getYOffset());
               component.drawComponent(context, mouseX, mouseY, delta);
               component.setYOffset(configY);
               configY += totalHeight;
               component.setModuleOffset(configY);
               this.disableScissor(context);
            } else {
               component.reset();
            }
         }
      } else {
         for(ConfigComponent<?> component : this.components) {
            component.reset();
         }
      }

      this.drawRect(context, this.getTx() + this.getWidth() - 1.0F, this.getTy() + this.getHeight(), 1.0F, configY, color);
      this.disableScissor(context);
   }

   public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
      if (Mouse.isHovering(mouseX, mouseY, this.getTx(), this.getTy(), this.width, this.height) && mouseButton == 1) {
         this.pickerOpen = !this.pickerOpen;
         this.collapseAnim.setState(this.pickerOpen);
         this.collapseAnim.setEasing(this.pickerOpen ? Easing.CUBIC_OUT : Easing.CUBIC_IN);
      }

      if (this.pickerOpen) {
         for(ConfigComponent<?> component : this.components) {
            if (component.getConfig().isVisible()) {
               component.mouseClicked(mouseX, mouseY, mouseButton);
            }
         }
      }

   }

   public void mouseReleased(double mouseX, double mouseY, int button) {
      if (this.pickerOpen) {
         for(ConfigComponent<?> component : this.components) {
            if (component.getConfig().isVisible()) {
               component.mouseReleased(mouseX, mouseY, button);
            }
         }
      }

   }

   public void keyPressed(int keyCode, int scanCode, int modifiers) {
      if (this.pickerOpen) {
         for(ConfigComponent<?> component : this.components) {
            if (component.getConfig().isVisible()) {
               component.keyPressed(keyCode, scanCode, modifiers);
            }
         }
      }

   }

   public void charTyped(char chr, int modifiers) {
      if (this.pickerOpen) {
         for(ConfigComponent<?> component : this.components) {
            if (component.getConfig().isVisible()) {
               component.charTyped(chr, modifiers);
            }
         }
      }

   }

   public float getComponentHeight() {
      float scaling = ClickGuiModule.INSTANCE.getScale();
      float frameHeight = scaling * 2.0F;

      for(ConfigComponent<?> component : this.components) {
         if (component.getDrawAnim().getFactor() > 0.01) {
            float totalHeight = component.getHeight();
            if (component instanceof ExpandableComponent) {
               ExpandableComponent<?> c = (ExpandableComponent)component;
               totalHeight += c.getComponentHeight();
            }

            frameHeight += (float)((double)totalHeight * component.getDrawAnim().getFactor()) + scaling;
         }
      }

      return (float)((double)frameHeight * this.collapseAnim.getFactor());
   }

   @Generated
   public List<ConfigComponent<?>> getComponents() {
      return this.components;
   }
}
