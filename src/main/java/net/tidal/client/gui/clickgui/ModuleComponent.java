package net.tidal.client.gui.clickgui;

import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import net.minecraft.client.gui.DrawContext;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.font.FontManager;
import net.tidal.client.api.module.Module;
import net.tidal.client.gui.Mouse;
import net.tidal.client.gui.clickgui.components.FrameComponent;
import net.tidal.client.gui.clickgui.config.ConfigComponent;
import net.tidal.client.gui.clickgui.config.picker.ExpandableComponent;
import net.tidal.client.impl.module.client.ClickGuiModule;
import net.tidal.client.impl.module.client.FontModule;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Easing;
import net.tidal.client.impl.render.Theme;
import net.tidal.client.impl.render.animation.Animation;

public class ModuleComponent extends FrameComponent {
   protected final Module module;
   private ConfigComponent<?> currentAnimation;
   protected final List<ConfigComponent<?>> components = new ArrayList();
   private boolean frameOpen;
   protected final Animation collapseAnim;

   public ModuleComponent(Module module, Frame frame, float x, float y, float frameWidth, float frameHeight) {
      super(frame, x, y, frameWidth, frameHeight);
      this.module = module;
      float scale = ClickGuiModule.INSTANCE.getScale();

      for(Config<?> config : module.getConfigs()) {
         if (config.getConfigGroup() == null) {
            ComponentFactory factory = frame.getComponentFactory();
            ConfigComponent<?> component = factory.createConfigComponent(config, this, frame, 2.0F * scale, 0.0F, (frameWidth - 2.0F) * scale, frameHeight * scale);
            this.components.add(component);
            frame.getAllComponents().add(component);
         }
      }

      this.collapseAnim = new Animation(false, 200.0F, Easing.CUBIC_IN_OUT);
   }

   public void drawComponent(DrawContext context, float mouseX, float mouseY, float delta) {
      boolean hovering = Mouse.isHovering((double)mouseX, (double)mouseY, this.getTx(), this.getTy(), this.width, this.height);
      this.setHoverState(hovering);
      if (hovering) {
         ClickGuiScreen.INSTANCE.setDescriptionText(this.getModule().getDescription());
      }

      Theme theme = ClickGuiScreen.INSTANCE.getTheme();
      float scale = ClickGuiModule.INSTANCE.getScale();
      int color = ColorUtil.brighten(theme.getActiveModuleColor(), 70, (float)this.hoverAnim.getFactor());
      this.drawShadedRect(context, this.getTx(), this.getTy(), this.width, this.height, color);
      if (hovering && ClickGuiModule.INSTANCE.shouldHighlight() && FontModule.INSTANCE.isEnabled()) {
         FontManager.FONT_RENDERER.drawGlowStringWithShadow(context, this.module.getName(), (double)(this.getTx() + 3.0F), (double)(this.getTy() + 4.0F), theme.getTextColor(), 2.0F, 1.0F);
      } else {
         this.drawText(context, this.module.getName(), this.getTx() + 3.0F, this.getTy() + 4.0F, theme.getTextColor());
      }

      if (!this.components.isEmpty()) {
         String dotsText = "...";
         this.drawText(context, dotsText, this.getTx() + this.width - (float)this.getTextWidth(dotsText) - 1.0F, this.getTy() + 4.0F, theme.getTextColor());
      }

      this.enableScissor(context, this.getTx(), this.getTy() + this.height, this.getTx() + this.width, this.getTy() + this.height + this.getScaledHeight());
      int pending = 0;
      float configY = scale * 2.0F;
      if (!(this.collapseAnim.getFactor() > (double)0.01F) && !this.frameOpen) {
         for(ConfigComponent<?> component : this.components) {
            component.reset();
         }
      } else {
         for(ConfigComponent<?> component : this.components) {
            if (this.currentAnimation == null) {
               component.getDrawAnim().setState(component.getConfig().isVisible());
               if (!component.getDrawAnim().isFinished()) {
                  this.currentAnimation = component;
               }
            } else if (this.currentAnimation.getDrawAnim().isFinished()) {
               this.currentAnimation = null;
            }

            if (component.getDrawAnim().getFactor() > 0.01) {
               float totalHeight = component.getHeight() + (float)Math.floor((double)scale);
               if (component instanceof ExpandableComponent) {
                  ExpandableComponent<?> c = (ExpandableComponent)component;
                  totalHeight += c.getComponentHeight();
               }

               totalHeight *= (float)component.getDrawAnim().getFactor();
               this.enableScissor(context, component.getTx(), component.getTy(), component.getTx() + component.getWidth(), component.getTy() + totalHeight);
               component.drawComponent(context, mouseX, mouseY, delta);
               component.setYOffset(configY);
               configY += totalHeight;
               component.setModuleOffset(configY);
               this.disableScissor(context);
            } else {
               component.reset();
            }

            if (!component.getDrawAnim().isFinished() || component.getConfig().isVisible() && component.getDrawAnim().getFactor() != (double)1.0F || !component.getConfig().isVisible() && component.getDrawAnim().getFactor() != (double)0.0F) {
               ++pending;
            }
         }
      }

      if (this.currentAnimation != null) {
         this.currentAnimation.getDrawAnim().setLength(100.0F / (float)pending);
      }

      this.drawRect(context, this.getTx() + this.getWidth() - 1.0F, this.getTy() + this.getHeight(), 1.0F, (float)((double)configY * this.collapseAnim.getFactor()), color);
      this.disableScissor(context);
   }

   public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
      if (Mouse.isHovering(mouseX, mouseY, this.getTx(), this.getTy(), this.width, this.height) && mouseButton == 1) {
         this.frameOpen = !this.frameOpen;
         this.collapseAnim.setState(this.frameOpen);
         this.collapseAnim.setEasing(this.frameOpen ? Easing.CUBIC_OUT : Easing.CUBIC_IN);
      }

      if (this.frameOpen) {
         for(ConfigComponent<?> component : this.components) {
            if (component.getConfig().isVisible() && component.getDrawAnim().getFactor() == (double)1.0F) {
               component.mouseClicked(mouseX, mouseY, mouseButton);
            }
         }
      }

   }

   public void mouseReleased(double mouseX, double mouseY, int button) {
      if (this.frameOpen) {
         for(ConfigComponent<?> component : this.components) {
            if (component.getConfig().isVisible() && component.getDrawAnim().getFactor() == (double)1.0F) {
               component.mouseReleased(mouseX, mouseY, button);
            }
         }
      }

   }

   public void keyPressed(int keyCode, int scanCode, int modifiers) {
      if (this.frameOpen) {
         for(ConfigComponent<?> component : this.components) {
            if (component.getConfig().isVisible() && component.getDrawAnim().getFactor() == (double)1.0F) {
               component.keyPressed(keyCode, scanCode, modifiers);
            }
         }
      }

   }

   public void charTyped(char chr, int modifiers) {
      if (this.frameOpen) {
         for(ConfigComponent<?> component : this.components) {
            if (component.getConfig().isVisible() && component.getDrawAnim().getFactor() == (double)1.0F) {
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
            float totalHeight = component.getHeight() + (float)Math.floor((double)scaling);
            if (component instanceof ExpandableComponent) {
               ExpandableComponent<?> c = (ExpandableComponent)component;
               totalHeight += c.getComponentHeight();
            }

            frameHeight += (float)((double)totalHeight * component.getDrawAnim().getFactor());
         }
      }

      return frameHeight;
   }

   public float getScaledHeight() {
      return (float)((double)this.getComponentHeight() * this.collapseAnim.getFactor());
   }

   @Generated
   public Module getModule() {
      return this.module;
   }

   @Generated
   public ConfigComponent<?> getCurrentAnimation() {
      return this.currentAnimation;
   }

   @Generated
   public List<ConfigComponent<?>> getComponents() {
      return this.components;
   }

   @Generated
   public boolean isFrameOpen() {
      return this.frameOpen;
   }

   @Generated
   public Animation getCollapseAnim() {
      return this.collapseAnim;
   }

   @Generated
   public void setFrameOpen(boolean frameOpen) {
      this.frameOpen = frameOpen;
   }
}
