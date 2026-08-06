package net.tidal.client.gui.clickgui.config;

import lombok.Generated;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Formatting;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.MacroConfig;
import net.tidal.client.api.macro.HoldKeybind;
import net.tidal.client.api.macro.Macro;
import net.tidal.client.api.macro.ModuleKeybind;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.gui.Mouse;
import net.tidal.client.gui.clickgui.ClickGuiScreen;
import net.tidal.client.gui.clickgui.Frame;
import net.tidal.client.gui.clickgui.ModuleComponent;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Theme;
import net.tidal.client.util.Keyboard;

public class KeyListenerComponent extends ConfigComponent<Macro> {
   private boolean listening;

   public KeyListenerComponent(Config<Macro> config, ModuleComponent moduleComponent, Frame frame, float x, float y, float frameWidth, float frameHeight) {
      super(config, moduleComponent, frame, x, y, frameWidth, frameHeight);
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
      String keyText = this.listening ? "..." : Keyboard.getKeyName(((Macro)this.getConfig().getValue()).getKeycode()).toUpperCase();
      String var10000 = this.getConfig().getName();
      String formattedText = var10000 + " " + String.valueOf(Formatting.GRAY) + keyText;
      this.drawText(context, formattedText, this.getTx() + 3.0F, this.getTy() + 4.0F, theme.getTextColor());
   }

   public void cancelListening() {
      this.listening = false;
   }

   public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
      if (Mouse.isHovering(mouseX, mouseY, this.getTx(), this.getTy(), this.width, this.height)) {
         MacroConfig config = (MacroConfig)this.getConfig();
         if (mouseButton == 0) {
            this.listening = !this.listening;
         } else if (mouseButton == 1 && !this.listening) {
            int keyCode = ((Macro)config.getValue()).getKeycode();
            boolean hold = config.getValue() instanceof HoldKeybind;
            if (hold) {
               config.setValue((Macro)(new ModuleKeybind(keyCode, (Toggleable)this.getModuleComponent().getModule())));
            } else {
               config.setValue((Macro)(new HoldKeybind(keyCode, (Toggleable)this.getModuleComponent().getModule())));
            }

            ClickGuiScreen.INSTANCE.addNotification(String.format("Bind set to %s", !hold ? "Hold" : "Toggle"), 1000);
         } else if (this.listening) {
            if (mouseButton != 1) {
               config.setValue((Macro)(new ModuleKeybind(348 + mouseButton, (Toggleable)this.getModuleComponent().getModule())));
            }

            this.listening = false;
         }
      }

   }

   public void mouseReleased(double mouseX, double mouseY, int button) {
   }

   public void keyPressed(int keyCode, int scanCode, int modifiers) {
      if (this.listening) {
         MacroConfig config = (MacroConfig)this.getConfig();
         if (keyCode != 256 && keyCode != 259) {
            config.setValue((Macro)(new ModuleKeybind(keyCode, (Toggleable)this.getModuleComponent().getModule())));
         } else {
            config.setValue((Macro)(new ModuleKeybind(-1, (Toggleable)this.getModuleComponent().getModule())));
         }

         this.listening = false;
      }

   }

   public void charTyped(char chr, int modifiers) {
   }

   @Generated
   public boolean isListening() {
      return this.listening;
   }
}
