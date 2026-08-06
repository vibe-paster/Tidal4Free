package net.tidal.client.gui.clickgui.config;

import java.math.BigDecimal;
import java.math.RoundingMode;
import lombok.Generated;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.gui.Mouse;
import net.tidal.client.gui.clickgui.ClickGuiScreen;
import net.tidal.client.gui.clickgui.Frame;
import net.tidal.client.gui.clickgui.ModuleComponent;
import net.tidal.client.gui.clickgui.components.TextComponent;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Theme;
import net.tidal.client.impl.render.animation.Smoother;

public class SliderComponent<T extends Number> extends ConfigComponent<T> {
   private final TextComponent textComponent;
   private final Smoother smoother = new Smoother();
   private boolean dragging;

   public SliderComponent(Config<T> config, ModuleComponent moduleComponent, Frame frame, float x, float y, float frameWidth, float frameHeight) {
      super(config, moduleComponent, frame, x, y, frameWidth, frameHeight);
      this.textComponent = new TextComponent(frame, x, y, frameWidth, frameHeight, 1, (c) -> c >= 48 && c <= 57 || c == 46 || c == 45, () -> String.valueOf(config.getValue()), (value) -> {
         try {
            if (config.getValue() instanceof Integer) {
               ((NumberConfig)config).setValue(Integer.parseInt(value));
            } else if (config.getValue() instanceof Float) {
               ((NumberConfig)config).setValue(Float.parseFloat(value));
            } else if (config.getValue() instanceof Double) {
               ((NumberConfig)config).setValue(Double.parseDouble(value));
            }
         } catch (NumberFormatException var3) {
         }

      });
      frame.getAllComponents().add(this.textComponent);
   }

   public void drawComponent(DrawContext context, float mouseX, float mouseY, float delta) {
      boolean hovering = Mouse.isHovering((double)mouseX, (double)mouseY, this.getTx(), this.getTy(), this.width, this.height);
      this.setHoverState(hovering);
      if (hovering) {
         ClickGuiScreen.INSTANCE.setDescriptionText(this.getConfig().getDescription());
      }

      this.textComponent.setYOffset(this.getYOffset());
      this.textComponent.setX(this.getTx());
      this.textComponent.setY(this.getTy());
      Theme theme = ClickGuiScreen.INSTANCE.getTheme();
      if (this.textComponent.isTyping()) {
         this.textComponent.drawComponent(context, mouseX, mouseY, delta);
      } else {
         Mouse mouse = ClickGuiScreen.INSTANCE.getMouse();
         NumberConfig<T> numberConfig = (NumberConfig)this.getConfig();
         Number min = numberConfig.getMin();
         Number max = numberConfig.getMax();
         if (mouse.isHovering(this.getTx(), this.getTy(), this.width, this.height) && mouse.isLeftHeld() && this.dragging) {
            this.setSliderValue((double)mouseX, min, max);
         }

         float fill = (((Number)this.getConfig().getValue()).floatValue() - min.floatValue()) / (max.floatValue() - min.floatValue());
         int color = ColorUtil.brighten(theme.getActiveModuleColor(), 70, (float)this.hoverAnim.getFactor());
         int color1 = ColorUtil.brighten(6579300, 70, (float)this.hoverAnim.getFactor());
         float sliderWidth = (float)this.smoother.smooth((double)(fill * this.width), (double)1.0F, (double)delta);
         this.drawShadedRect(context, this.getTx(), this.getTy(), sliderWidth, this.height, color);
         this.drawShadedRect(context, this.getTx() + sliderWidth, this.getTy(), this.width - sliderWidth, this.height, color1);
         boolean isInt = this.getConfig().getValue() instanceof Integer || numberConfig.getRoundingPlaces() == 0;
         String numberText = isInt ? String.valueOf(((Number)this.getConfig().getValue()).intValue()) : String.valueOf(this.getConfig().getValue());
         String var10000 = this.getConfig().getName();
         String formattedText = var10000 + " " + String.valueOf(Formatting.GRAY) + numberText;
         if (numberConfig.getFormat() != null) {
            formattedText = formattedText + numberConfig.getFormat();
         }

         this.drawText(context, formattedText, this.getTx() + 3.0F, this.getTy() + 4.0F, theme.getTextColor());
      }
   }

   public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
      if (Mouse.isHovering(mouseX, mouseY, this.getTx(), this.getTy(), this.width, this.height) && mouseButton == 0) {
         this.setDragging(true);
         this.setSliderValue(mouseX, ((NumberConfig)this.getConfig()).getMin(), ((NumberConfig)this.getConfig()).getMax());
      }

      this.textComponent.mouseClicked(mouseX, mouseY, mouseButton);
   }

   public void mouseReleased(double mouseX, double mouseY, int button) {
      this.setDragging(false);
   }

   public void keyPressed(int keyCode, int scanCode, int modifiers) {
      this.textComponent.keyPressed(keyCode, scanCode, modifiers);
   }

   public void charTyped(char chr, int modifiers) {
      this.textComponent.charTyped(chr, modifiers);
   }

   protected void onConfigUpdate(Number value) {
      this.textComponent.updateBuffer(String.valueOf(value));
   }

   private void setSliderValue(double mouseX, Number min, Number max) {
      double fill = (mouseX - (double)this.getTx()) / (double)this.width;
      int rounding = ((NumberConfig)this.getConfig()).getRoundingPlaces();
      if (this.getConfig().getValue() instanceof Integer) {
         double val = (double)min.floatValue() + fill * (double)(max.intValue() - min.intValue());
         int bval = (int)MathHelper.clamp(val, (double)min.intValue(), (double)max.intValue());
         ((NumberConfig)this.getConfig()).setValue(bval);
      } else if (this.getConfig().getValue() instanceof Float) {
         float val = MathHelper.clamp(min.floatValue() + (float)fill * (max.floatValue() - min.floatValue()), min.floatValue(), max.floatValue());
         ((NumberConfig)this.getConfig()).setValue(this.round(rounding, (double)val).floatValue());
      } else if (this.getConfig().getValue() instanceof Double) {
         double val = MathHelper.clamp(min.doubleValue() + fill * (max.doubleValue() - min.doubleValue()), min.doubleValue(), max.doubleValue());
         ((NumberConfig)this.getConfig()).setValue(this.round(rounding, val).doubleValue());
      }

   }

   public void reset() {
      this.smoother.clear();
   }

   private BigDecimal round(int places, double val) {
      BigDecimal bigDecimal = new BigDecimal(val);
      return bigDecimal.setScale(places, RoundingMode.HALF_UP);
   }

   @Generated
   public void setDragging(boolean dragging) {
      this.dragging = dragging;
   }
}
