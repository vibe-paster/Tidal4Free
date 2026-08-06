package net.tidal.client.gui.clickgui.config.picker;

import java.awt.Color;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.util.Identifier;
import net.tidal.client.api.config.ColorConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.gui.Mouse;
import net.tidal.client.gui.clickgui.ClickGuiScreen;
import net.tidal.client.gui.clickgui.Frame;
import net.tidal.client.gui.clickgui.ModuleComponent;
import net.tidal.client.gui.clickgui.components.TextComponent;
import net.tidal.client.impl.imixin.IDrawContext;
import net.tidal.client.impl.module.client.ThemeModule;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Easing;
import net.tidal.client.impl.render.Theme;
import net.tidal.client.impl.render.animation.Animation;
import net.tidal.client.impl.render.animation.Smoother;
import org.joml.Matrix4f;

public class ColorPickerComponent extends ExpandableComponent<Color> {
   private final ColorConfig colorConfig;
   private final Smoother colorSmootherX;
   private final Smoother colorSmootherY;
   private final Smoother hueSmootherY;
   private final Smoother alphaSmoother;
   private float[] selectedColor;
   private boolean draggingHue;
   private boolean draggingPicker;
   private boolean draggingTransparency;
   private final float pickerLength;
   private boolean pickerOpen;
   private final Animation collapseAnim;
   private final TextComponent hexComponent;

   public ColorPickerComponent(Config<Color> config, ModuleComponent moduleComponent, Frame frame, float x, float y, float frameWidth, float frameHeight) {
      super(config, moduleComponent, frame, x, y, frameWidth, frameHeight);
      this.collapseAnim = new Animation(false, 200.0F, Easing.CUBIC_OUT);
      this.colorConfig = (ColorConfig)config;
      this.colorSmootherX = new Smoother();
      this.colorSmootherY = new Smoother();
      this.hueSmootherY = new Smoother();
      this.alphaSmoother = new Smoother();
      this.pickerLength = this.width - 14.0F;
      float[] hsb = this.colorConfig.getHsb();
      this.selectedColor = new float[]{hsb[0], hsb[1], hsb[2], hsb[3]};
      this.hexComponent = new TextComponent(frame, x, y, frameWidth, frameHeight, 0, (ch) -> ch >= 48 && ch <= 57 || ch >= 65 && ch <= 70 || ch >= 97 && ch <= 102, () -> "#" + Integer.toHexString(this.colorConfig.getRGB()), (c) -> this.colorConfig.setValue(new Color((int)Long.parseLong(c, 16), true)));
      frame.getAllComponents().add(this.hexComponent);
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
      this.drawText(context, this.getConfig().getName(), this.getTx() + 3.0F, this.getTy() + 4.0F, theme.getTextColor());
      this.drawOutline(context, this.getTx() + this.getWidth() - 14.0F, this.getTy() + 1.5F, 12.0F, 12.0F, 0.5F, theme.getColor(0, 0.33F));
      this.drawBackground(context, this.getTx() + this.getWidth() - 14.0F, this.getTy() + 1.5F, this.getTx() + this.getWidth() - 2.0F, this.getTy() + 13.5F, 2.0F, theme);
      this.drawRect(context, this.getTx() + this.getWidth() - 14.0F, this.getTy() + 1.5F, 12.0F, 12.0F, theme.getColor(((Color)this.getConfig().getValue()).getRGB(), 1.0F));
      if (this.collapseAnim.getFactor() > 0.001) {
         this.enableScissor(context, this.getTx() + 3.0F, this.getTy() + this.height + 4.0F, this.getTx() + this.width - 1.0F, this.getTy() + this.height + this.getComponentHeight() + 2.0F);

         for(int i = 0; (float)i < this.pickerLength - 1.0F; ++i) {
            float hue = (float)i / this.pickerLength;
            this.drawRect(context, this.getTx() + this.pickerLength + 3.0F, this.getTy() + (float)i + this.height + 3.0F, 11.0F, 1.0F, theme.getColor(Color.getHSBColor(hue, 1.0F, 1.0F).getRGB(), 1.0F));
         }

         int clr = theme.getColor(Color.HSBtoRGB(this.colorConfig.getHsb()[0], 1.0F, 1.0F), 1.0F);
         int configColor = theme.getColor((new Color(this.colorConfig.getRGB(), false)).getRGB(), 1.0F);
         this.drawGradientRect(context, this.getTx() + 2.0F, this.getTy() + this.height + 4.0F, this.getTx() + this.pickerLength, this.getTy() + this.height + this.pickerLength + 2.0F, theme.getColor(-1, 1.0F), clr, true);
         this.drawGradientRect(context, this.getTx() + 2.0F, this.getTy() + this.height + 4.0F, this.getTx() + this.pickerLength, this.getTy() + this.height + this.pickerLength + 2.0F, 0, theme.getColor(-16777216, 1.0F), false);
         this.drawOutline(context, this.getTx() + 3.0F, this.getTy() + this.height + this.pickerLength + 6.0F, this.pickerLength - 24.0F, 13.0F, 1.0F, theme.getComponentColor());
         this.hexComponent.setYOffset(this.getYOffset());
         this.hexComponent.setX(this.getTx() + 3.0F);
         this.hexComponent.setY(this.getTy() + this.height + this.pickerLength + 5.0F);
         this.hexComponent.setWidth(this.pickerLength - 24.0F);
         this.hexComponent.setHeight(13.0F);
         this.hexComponent.drawComponent(context, mouseX, mouseY, delta);
         Identifier resetSprite = Identifier.of("tidal", "icon/reset_clickgui.png");
         float resetX = this.getTx() + this.pickerLength - 18.0F;
         float resetY = this.getTy() + this.height + this.pickerLength + 5.0F;
         this.drawRect(context, resetX, resetY, 15.0F, 15.0F, theme.getComponentColor());
         this.drawTexturedRect(context, resetSprite, resetX + 2.0F, resetY + 1.0F, 12.0F, 12.0F, theme.getColor(-1, 1.0F));
         Identifier syncSprite = Identifier.of("tidal", "icon/sync_clickgui.png");
         float syncX = this.getTx() + this.pickerLength;
         float syncY = this.getTy() + this.height + this.pickerLength + 5.0F;
         this.drawRect(context, syncX, syncY, 15.0F, 15.0F, this.colorConfig.isGlobal() ? theme.getComponentColor() : theme.getColor(-5592406, 0.5F));
         this.drawTexturedRect(context, syncSprite, syncX, syncY + 1.0F, 13.0F, 13.0F, theme.getColor(-1, 1.0F));
         if (this.colorConfig.isTransparency()) {
            float alphaY = syncY + 17.0F;
            this.drawBackground(context, this.getTx() + 2.0F, alphaY, this.getTx() + 14.0F + this.pickerLength, alphaY + 15.0F, 1.0F, theme);
            this.drawGradientRect(context, this.getTx() + 2.0F, alphaY, this.getTx() + 14.0F + this.pickerLength, alphaY + 15.0F, configColor, ColorUtil.withTransparency(configColor, 0.0F), true);
         }

         this.drawSelectors(context, mouseX, mouseY, delta);
         this.disableScissor(context);
      }

   }

   public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
      if (Mouse.isHovering(mouseX, mouseY, this.getTx(), this.getTy(), this.width, this.height) && mouseButton == 1) {
         this.pickerOpen = !this.pickerOpen;
         this.collapseAnim.setState(this.pickerOpen);
         this.collapseAnim.setEasing(this.pickerOpen ? Easing.CUBIC_OUT : Easing.CUBIC_IN);
      }

      if (this.collapseAnim.getFactor() > (double)0.0F) {
         this.hexComponent.mouseClicked(mouseX, mouseY, mouseButton);
      }

      if (Mouse.isHovering(mouseX, mouseY, this.getTx() + 2.0F, this.getTy() + 2.0F + this.height + 4.0F, this.pickerLength, this.pickerLength) && !this.colorConfig.isGlobal()) {
         this.draggingPicker = true;
      } else if (Mouse.isHovering(mouseX, mouseY, this.getTx() + this.pickerLength + 4.0F, this.getTy() + this.height + 3.0F, 10.0F, this.pickerLength - 2.0F) && !this.colorConfig.isGlobal()) {
         this.draggingHue = true;
      } else if (Mouse.isHovering(mouseX, mouseY, this.getTx() + 2.0F, this.getTy() + this.height + this.pickerLength + 22.0F, 14.0F + this.pickerLength, 15.0F) && this.colorConfig.isTransparency()) {
         this.draggingTransparency = true;
      } else if (Mouse.isHovering(mouseX, mouseY, this.getTx() + this.pickerLength, this.getTy() + this.height + this.pickerLength + 5.0F, 15.0F, 15.0F) && this.colorConfig != ThemeModule.INSTANCE.getPrimaryConfig()) {
         this.colorConfig.setGlobal(!this.colorConfig.isGlobal());
         if (this.colorConfig.isGlobal()) {
            this.colorConfig.setValue(new Color(ColorUtil.withTransparency(ThemeModule.INSTANCE.getPrimaryColor(), (float)this.colorConfig.getAlpha() / 255.0F), true));
            this.selectedColor = this.colorConfig.getHsb();
         }
      } else if (Mouse.isHovering(mouseX, mouseY, this.getTx() + this.pickerLength - 18.0F, this.getTy() + this.height + this.pickerLength + 5.0F, 15.0F, 15.0F) && !this.colorConfig.isGlobal()) {
         this.getConfig().setValue((Color)this.getConfig().getDefaultValue());
      }

   }

   public void mouseReleased(double mouseX, double mouseY, int button) {
      this.draggingHue = false;
      this.draggingPicker = false;
      this.draggingTransparency = false;
   }

   public void keyPressed(int keyCode, int scanCode, int modifiers) {
      if (this.collapseAnim.getFactor() > (double)0.0F) {
         this.hexComponent.keyPressed(keyCode, scanCode, modifiers);
      }

   }

   public void charTyped(char chr, int modifiers) {
      if (this.collapseAnim.getFactor() > (double)0.0F) {
         this.hexComponent.charTyped(chr, modifiers);
      }

   }

   protected void onConfigUpdate(Color value) {
      this.hexComponent.updateBuffer(Integer.toHexString(value.getRGB()));
   }

   private void drawGradientRect(DrawContext context, float x1, float y1, float x2, float y2, int startColor, int endColor, boolean sideways) {
      float f = (float)(startColor >> 24 & 255) / 255.0F;
      float f1 = (float)(startColor >> 16 & 255) / 255.0F;
      float f2 = (float)(startColor >> 8 & 255) / 255.0F;
      float f3 = (float)(startColor & 255) / 255.0F;
      float f4 = (float)(endColor >> 24 & 255) / 255.0F;
      float f5 = (float)(endColor >> 16 & 255) / 255.0F;
      float f6 = (float)(endColor >> 8 & 255) / 255.0F;
      float f7 = (float)(endColor & 255) / 255.0F;
      Matrix4f posMatrix = context.getMatrices().peek().getPositionMatrix();
      VertexConsumer vc = ((IDrawContext)context).getVertexConsumerProvider().getBuffer(RenderLayer.getGui());
      if (sideways) {
         vc.vertex(posMatrix, x1, y1, 0.0F).color(f1, f2, f3, f);
         vc.vertex(posMatrix, x1, y2, 0.0F).color(f1, f2, f3, f);
         vc.vertex(posMatrix, x2, y2, 0.0F).color(f5, f6, f7, f4);
         vc.vertex(posMatrix, x2, y1, 0.0F).color(f5, f6, f7, f4);
      } else {
         vc.vertex(posMatrix, x2, y1, 0.0F).color(f1, f2, f3, f);
         vc.vertex(posMatrix, x1, y1, 0.0F).color(f1, f2, f3, f);
         vc.vertex(posMatrix, x1, y2, 0.0F).color(f5, f6, f7, f4);
         vc.vertex(posMatrix, x2, y2, 0.0F).color(f5, f6, f7, f4);
      }

   }

   private void drawBackground(DrawContext context, float x, float y, float x2, float y2, float size, Theme theme) {
      Matrix4f matrix4f = context.getMatrices().peek().getPositionMatrix();
      VertexConsumer vc = ((IDrawContext)context).getVertexConsumerProvider().getBuffer(RenderLayer.getGui());
      this.drawRect(context, x, y, x2 - x, y2 - y, theme.getColor(16777215, 1.0F));
      boolean skip = false;
      int clr = theme.getColor(-8355712, 1.0F);

      for(float yPos = y; yPos < y2; yPos += size) {
         skip = !skip;
         float startX = x + (skip ? size : 0.0F);

         for(float xPos = startX; xPos < x2; xPos += size * 2.0F) {
            if (!(xPos + size > x2) && !(yPos + size > y2)) {
               vc.vertex(matrix4f, xPos + 0.0F, yPos + size, 0.0F).color(clr);
               vc.vertex(matrix4f, xPos + size, yPos + size, 0.0F).color(clr);
               vc.vertex(matrix4f, xPos + size, yPos + 0.0F, 0.0F).color(clr);
               vc.vertex(matrix4f, xPos + 0.0F, yPos + 0.0F, 0.0F).color(clr);
            }
         }
      }

   }

   public void drawSelectors(DrawContext context, float mouseX, float mouseY, float delta) {
      Theme theme = ClickGuiScreen.INSTANCE.getTheme();
      int white = theme.getColor(-1, 1.0F);
      int black = theme.getColor(-16777216, 1.0F);
      float[] hsb = this.colorConfig.getHsb();
      float alpha = (float)this.colorConfig.getAlpha() / 255.0F;
      float hueX = this.getTx() + this.pickerLength + 3.0F;
      float hueW = 11.0F;
      float hueY = this.getTy() + this.height + 3.0F;
      float hueH = this.pickerLength - 1.0F;
      float pickerX = this.getTx() + 2.0F;
      float pickerY = this.getTy() + this.height + 4.0F;
      float pickerW = this.pickerLength - 2.0F;
      float pickerH = this.pickerLength - 2.0F;
      float posX = pickerX + hsb[1] * pickerW;
      float posY = pickerY + (1.0F - hsb[2]) * pickerH;
      float smootherX = (float)this.colorSmootherX.smooth((double)posX, (double)0.5F, (double)delta);
      float smootherY = (float)this.colorSmootherY.smooth((double)posY, (double)0.5F, (double)delta);
      this.drawRect(context, smootherX - 2.0F, smootherY - 2.0F, 4.0F, 4.0F, black);
      this.drawRect(context, smootherX - 1.0F, smootherY - 1.0F, 2.0F, 2.0F, white);
      float hueSelectorY = hueY + hsb[0] * hueH;
      float hueSmoothY = (float)this.hueSmootherY.smooth((double)(hueSelectorY - 2.0F), (double)0.5F, (double)delta);
      this.drawRect(context, hueX - 1.0F, hueSmoothY, hueW + 2.0F, 3.0F, black);
      this.drawRect(context, hueX, hueSmoothY + 1.0F, hueW + 1.0F, 1.0F, white);
      float alphaY = this.getTy() + this.height + this.pickerLength + 22.0F;
      float alphaW = this.pickerLength + 10.0F;
      if (this.colorConfig.isTransparency()) {
         float alphaSelectorX = pickerX + alphaW * (1.0F - alpha);
         float smootherSelector = (float)this.alphaSmoother.smooth((double)alphaSelectorX, (double)0.5F, (double)delta);
         this.drawRect(context, smootherSelector - 1.0F, alphaY - 1.0F, 4.0F, 17.0F, black);
         this.drawRect(context, smootherSelector, alphaY, 2.0F, 15.0F, white);
      }

      if (this.draggingPicker && !this.colorConfig.isGlobal()) {
         float sat = Math.max(0.0F, Math.min(1.0F, (mouseX - pickerX) / pickerW));
         float bri = 1.0F - Math.max(0.0F, Math.min(1.0F, (mouseY - pickerY) / pickerH));
         this.selectedColor[1] = sat;
         this.selectedColor[2] = bri;
         int color = Color.HSBtoRGB(this.selectedColor[0], this.selectedColor[1], this.selectedColor[2]);
         this.colorConfig.setValue(new Color(ColorUtil.withTransparency(color, (float)this.colorConfig.getAlpha() / 255.0F), true));
      }

      if (this.draggingHue && !this.colorConfig.isGlobal()) {
         float hue = Math.max(0.0F, Math.min(1.0F, (mouseY - hueY) / hueH));
         this.selectedColor[0] = hue;
         int color = Color.HSBtoRGB(this.selectedColor[0], this.selectedColor[1], this.selectedColor[2]);
         this.colorConfig.setValue(new Color(ColorUtil.withTransparency(color, (float)this.colorConfig.getAlpha() / 255.0F), true));
      }

      if (this.draggingTransparency && this.colorConfig.isTransparency()) {
         float transparency = Math.max(0.0F, Math.min(1.0F, 1.0F - (mouseX - pickerX) / alphaW));
         this.colorConfig.setValue(new Color(ColorUtil.withTransparency((Color)this.colorConfig.getValue(), transparency), true));
      }

   }

   public float getComponentHeight() {
      float pickerHeight = this.pickerLength + 20.0F;
      if (this.colorConfig.isTransparency()) {
         pickerHeight += 14.0F;
      }

      return (float)((double)pickerHeight * this.collapseAnim.getFactor());
   }
}
