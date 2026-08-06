package net.tidal.client.gui.clickgui.config;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Formatting;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.gui.Mouse;
import net.tidal.client.gui.clickgui.ClickGuiScreen;
import net.tidal.client.gui.clickgui.Frame;
import net.tidal.client.gui.clickgui.ModuleComponent;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Theme;
import net.tidal.client.util.text.Formatter;

public class SelectorComponent extends ConfigComponent<Enum<?>> {
   private int index;

   public SelectorComponent(Config<Enum<?>> config, ModuleComponent moduleComponent, Frame frame, float x, float y, float frameWidth, float frameHeight) {
      super(config, moduleComponent, frame, x, y, frameWidth, frameHeight);
      this.index = ((EnumConfig)config).getIndex();
   }

   public void drawComponent(DrawContext context, float mouseX, float mouseY, float delta) {
      boolean hovering = Mouse.isHovering((double)mouseX, (double)mouseY, this.getTx(), this.getTy(), this.width, this.height);
      this.setHoverState(hovering);
      if (hovering) {
         ClickGuiScreen.INSTANCE.setDescriptionText(this.getConfig().getDescription());
      }

      Theme theme = ClickGuiScreen.INSTANCE.getTheme();
      int color = ColorUtil.brighten(6579300, 70, (float)this.hoverAnim.getFactor());
      this.drawRect(context, this.getTx(), this.getTy(), this.width, this.height, color);
      String selectorText = Formatter.formatEnum((Enum)this.getConfig().getValue());
      String var10000 = this.getConfig().getName();
      String formattedText = var10000 + " " + String.valueOf(Formatting.GRAY) + selectorText;
      this.drawText(context, formattedText, this.getTx() + 3.0F, this.getTy() + 4.0F, theme.getTextColor());
   }

   public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
      if (Mouse.isHovering(mouseX, mouseY, this.getTx(), this.getTy(), this.width, this.height)) {
         Enum<?>[] values = ((EnumConfig)this.getConfig()).getValues();
         if (mouseButton == 0) {
            this.index = (this.index + 1) % values.length;
            this.getConfig().setValue(values[this.index]);
         } else if (mouseButton == 1) {
            this.index = (this.index - 1 + values.length) % values.length;
            this.getConfig().setValue(values[this.index]);
         }
      }

   }

   public void mouseReleased(double mouseX, double mouseY, int button) {
   }

   public void keyPressed(int keyCode, int scanCode, int modifiers) {
   }

   public void charTyped(char chr, int modifiers) {
   }

   protected void onConfigUpdate(Enum<?> value) {
      this.index = value.ordinal();
   }
}
