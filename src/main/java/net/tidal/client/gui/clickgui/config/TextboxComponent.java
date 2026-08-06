package net.tidal.client.gui.clickgui.config;

import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Formatting;
import net.tidal.client.api.config.Config;
import net.tidal.client.gui.Mouse;
import net.tidal.client.gui.clickgui.ClickGuiScreen;
import net.tidal.client.gui.clickgui.Frame;
import net.tidal.client.gui.clickgui.ModuleComponent;
import net.tidal.client.gui.clickgui.components.TextComponent;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Theme;

public class TextboxComponent extends ConfigComponent<String> {
   private final TextComponent textComponent;

   public TextboxComponent(Config<String> config, ModuleComponent moduleComponent, Frame frame, float x, float y, float frameWidth, float frameHeight) {
      super(config, moduleComponent, frame, x, y, frameWidth, frameHeight);
      Objects.requireNonNull(config);
      Supplier var10009 = config::getValue;
      Objects.requireNonNull(config);
      this.textComponent = new TextComponent(frame, x, y, frameWidth, frameHeight, 0, var10009, config::setValue);
      frame.getAllComponents().add(this.textComponent);
   }

   public void drawComponent(DrawContext context, float mouseX, float mouseY, float delta) {
      boolean hovering = Mouse.isHovering((double)mouseX, (double)mouseY, this.getTx(), this.getTy(), this.width, this.height);
      this.setHoverState(hovering);
      if (hovering) {
         ClickGuiScreen.INSTANCE.setDescriptionText(this.getConfig().getDescription());
      }

      Theme theme = ClickGuiScreen.INSTANCE.getTheme();
      this.textComponent.setYOffset(this.getYOffset());
      this.textComponent.setX(this.getTx());
      this.textComponent.setY(this.getTy());
      if (this.textComponent.isTyping()) {
         this.textComponent.drawComponent(context, mouseX, mouseY, delta);
      } else {
         int color = ColorUtil.brighten(6579300, 70, (float)this.hoverAnim.getFactor());
         this.drawRect(context, this.getTx(), this.getTy(), this.width, this.height, color);
         String var10000 = this.getConfig().getName();
         String formattedText = var10000 + " " + String.valueOf(Formatting.GRAY) + (String)this.getConfig().getValue();
         this.drawText(context, formattedText, this.getTx() + 3.0F, this.getTy() + 4.0F, theme.getTextColor());
      }

   }

   public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
      this.textComponent.mouseClicked(mouseX, mouseY, mouseButton);
   }

   public void mouseReleased(double mouseX, double mouseY, int button) {
   }

   public void keyPressed(int keyCode, int scanCode, int modifiers) {
      this.textComponent.keyPressed(keyCode, scanCode, modifiers);
   }

   public void charTyped(char chr, int modifiers) {
      this.textComponent.charTyped(chr, modifiers);
   }

   protected void onConfigUpdate(String value) {
      this.textComponent.updateBuffer(value);
   }
}
