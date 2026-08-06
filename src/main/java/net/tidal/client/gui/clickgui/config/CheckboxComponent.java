package net.tidal.client.gui.clickgui.config;

import net.minecraft.client.gui.DrawContext;
import net.tidal.client.api.config.Config;
import net.tidal.client.gui.Mouse;
import net.tidal.client.gui.clickgui.ClickGuiScreen;
import net.tidal.client.gui.clickgui.Frame;
import net.tidal.client.gui.clickgui.ModuleComponent;
import net.tidal.client.gui.clickgui.components.ToggleComponent;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Theme;

public class CheckboxComponent extends ConfigComponent<Boolean> {
   private final ToggleComponent toggleComponent;

   public CheckboxComponent(Config<Boolean> config, ModuleComponent moduleComponent, Frame frame, float x, float y, float frameWidth, float frameHeight) {
      super(config, moduleComponent, frame, x, y, frameWidth, frameHeight);
      this.toggleComponent = new ToggleComponent(frame, x, y, frameWidth, frameHeight, (Boolean)config.getValue(), () -> {
         boolean val = !(Boolean)config.getValue();
         config.setValue(val);
         return val;
      });
   }

   public void drawComponent(DrawContext context, float mouseX, float mouseY, float delta) {
      boolean hovering = Mouse.isHovering((double)mouseX, (double)mouseY, this.getTx(), this.getTy(), this.width, this.height);
      this.setHoverState(hovering);
      if (hovering) {
         ClickGuiScreen.INSTANCE.setDescriptionText(this.getConfig().getDescription());
      }

      Theme theme = ClickGuiScreen.INSTANCE.getTheme();
      this.toggleComponent.setYOffset(this.getYOffset());
      this.toggleComponent.setX(this.getTx());
      this.toggleComponent.setY(this.getTy());
      this.toggleComponent.drawComponent(context, mouseX, mouseY, delta);
      int textColor = ColorUtil.interpolateColor(1.0F - (float)this.toggleComponent.getFactor(), theme.getColor(-5592406, 1.0F), theme.getTextColor());
      this.drawText(context, this.getConfig().getName(), this.getTx() + 3.0F, this.getTy() + 4.0F, textColor);
   }

   public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
      this.toggleComponent.mouseClicked(mouseX, mouseY, mouseButton);
   }

   public void mouseReleased(double mouseX, double mouseY, int button) {
   }

   public void keyPressed(int keyCode, int scanCode, int modifiers) {
   }

   public void charTyped(char chr, int modifiers) {
   }

   protected void onConfigUpdate(Boolean value) {
      this.toggleComponent.setState(value);
   }
}
