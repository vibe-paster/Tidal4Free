package net.tidal.client.gui.clickgui;

import java.util.Objects;
import net.minecraft.client.gui.DrawContext;
import net.tidal.client.api.font.FontManager;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.gui.Mouse;
import net.tidal.client.gui.clickgui.components.ToggleComponent;
import net.tidal.client.gui.clickgui.config.ConfigComponent;
import net.tidal.client.gui.clickgui.config.picker.ExpandableComponent;
import net.tidal.client.impl.module.client.ClickGuiModule;
import net.tidal.client.impl.module.client.FontModule;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Theme;

public class ToggleModuleComponent extends ModuleComponent {
   private final ToggleComponent toggleComponent;
   private ConfigComponent<?> currentAnimation;

   public ToggleModuleComponent(Toggleable module, Frame frame, float x, float y, float frameWidth, float frameHeight) {
      super(module, frame, x, y, frameWidth, frameHeight);
      boolean var10008 = module.isEnabled();
      Objects.requireNonNull(module);
      this.toggleComponent = new ToggleComponent(frame, x, y, frameWidth, frameHeight, var10008, module::toggle, () -> ClickGuiScreen.INSTANCE.getTheme().getActiveModuleColor());
      module.getEnabled().addObserver(this::onModuleToggled);
   }

   public void drawComponent(DrawContext context, float mouseX, float mouseY, float delta) {
      boolean hovering = Mouse.isHovering((double)mouseX, (double)mouseY, this.getTx(), this.getTy(), this.width, this.height);
      this.setHoverState(hovering);
      if (hovering) {
         ClickGuiScreen.INSTANCE.setDescriptionText(this.getModule().getDescription());
      }

      Theme theme = ClickGuiScreen.INSTANCE.getTheme();
      float scale = ClickGuiModule.INSTANCE.getScale();
      this.toggleComponent.setYOffset(this.getYOffset());
      this.toggleComponent.setX(this.getTx());
      this.toggleComponent.setY(this.getTy());
      this.toggleComponent.drawComponent(context, mouseX, mouseY, delta);
      int textColor = ColorUtil.interpolateColor(1.0F - (float)this.toggleComponent.getFactor(), theme.getColor(-5592406, 1.0F), theme.getTextColor());
      if (hovering && ClickGuiModule.INSTANCE.shouldHighlight() && FontModule.INSTANCE.isEnabled()) {
         FontManager.FONT_RENDERER.drawGlowStringWithShadow(context, this.module.getName(), (double)(this.getTx() + 3.0F), (double)(this.getTy() + 4.0F), textColor, 2.0F, 1.0F);
      } else {
         this.drawText(context, this.module.getName(), this.getTx() + 3.0F, this.getTy() + 4.0F, textColor);
      }

      if (!this.components.isEmpty()) {
         String dotsText = "...";
         this.drawText(context, dotsText, this.getTx() + this.width - (float)this.getTextWidth(dotsText) - 1.0F, this.getTy() + 4.0F, textColor);
      }

      if (this.getCollapseAnim().getFactor() > (double)0.0F) {
         this.enableScissor(context, this.getTx(), this.getTy() + this.height, this.getTx() + this.width, this.getTy() + this.height + this.getScaledHeight() + 1.0F);
         int pending = 0;
         float configY = 2.0F * scale;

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
               component.setYOffset(configY);
               component.drawComponent(context, mouseX, mouseY, delta);
               configY += totalHeight;
               this.disableScissor(context);
            } else {
               component.reset();
            }

            if (!component.getDrawAnim().isFinished() || component.getConfig().isVisible() && component.getDrawAnim().getFactor() != (double)1.0F || !component.getConfig().isVisible() && component.getDrawAnim().getFactor() != (double)0.0F) {
               ++pending;
            }

            if (this.collapseAnim.getFactor() < (double)0.01F) {
               component.reset();
            }
         }

         if (this.currentAnimation != null) {
            this.currentAnimation.getDrawAnim().setLength(100.0F / (float)pending);
         }

         int color = ColorUtil.brighten(theme.getComponentColor(), 70, (float)this.toggleComponent.getHoverAnim().getFactor());
         this.drawRect(context, this.getTx() + this.getWidth() - 1.0F, this.getTy() + this.getHeight() + 0.1F, 1.0F, (float)((double)configY * this.collapseAnim.getFactor()), color);
         this.disableScissor(context);
      }

   }

   public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
      this.toggleComponent.mouseClicked(mouseX, mouseY, mouseButton);
      if (Mouse.isHovering(mouseX, mouseY, this.getTx(), this.getTy(), this.width, this.height) && mouseButton == 2) {
         Toggleable toggleable = (Toggleable)this.module;
         toggleable.setHidden(!toggleable.isHidden());
         String var10000 = toggleable.getName();
         String notification = var10000 + (toggleable.isHidden() ? " is now hidden" : " is now visible");
         ClickGuiScreen.INSTANCE.addNotification(notification, 1000);
      }

      super.mouseClicked(mouseX, mouseY, mouseButton);
   }

   private void onModuleToggled(boolean enabled) {
      this.toggleComponent.setState(enabled);
   }
}
