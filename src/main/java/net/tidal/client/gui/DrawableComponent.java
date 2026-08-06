package net.tidal.client.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import net.tidal.client.api.font.FontManager;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.module.client.AnimationsModule;
import net.tidal.client.impl.module.client.FontModule;

public abstract class DrawableComponent {
   protected static final MinecraftClient mc = MinecraftClient.getInstance();

   public abstract void drawComponent(DrawContext var1, float var2, float var3, float var4);

   protected void drawRect(DrawContext context, float x, float y, float width, float height, int color) {
      Managers.RENDER.drawRect(context, x, y, width, height, color);
   }

   protected void drawShadedRect(DrawContext context, float x, float y, float width, float height, int color) {
      if (AnimationsModule.INSTANCE.isGuiShaders()) {
         Managers.RENDER.drawShaderRect(context, x, y, width, height, color);
      } else {
         Managers.RENDER.drawRect(context, x, y, width, height, color);
      }

   }

   protected void drawTexturedRect(DrawContext context, Identifier sprite, float x, float y, float width, float height, int color) {
      int rWidth = Math.round(width);
      int rHeight = Math.round(height);
      context.drawTexture(RenderLayer::getGuiTextured, sprite, Math.round(x), Math.round(y), 0.0F, 0.0F, rWidth, rHeight, rWidth, rHeight, color);
   }

   protected void drawOutline(DrawContext context, float x, float y, float width, float height, float thickness, int color) {
      Managers.RENDER.drawOutline(context, x, y, width, height, thickness, color);
   }

   protected void drawText(DrawContext context, String text, float x, float y, int color) {
      if (!text.isEmpty()) {
         if (FontModule.INSTANCE.isEnabled()) {
            if ((Boolean)FontModule.INSTANCE.getGlow().getValue()) {
               FontManager.FONT_RENDERER.drawGlowStringWithShadow(context, text, (double)x, (double)y, color, (Float)FontModule.INSTANCE.getGlowRadius().getValue(), (Float)FontModule.INSTANCE.getGlowIntensity().getValue());
            } else {
               FontManager.FONT_RENDERER.drawStringWithShadow(context, text, (double)x, (double)y, color);
            }
         } else {
            context.drawTextWithShadow(mc.textRenderer, text, Math.round(x), Math.round(y), color);
         }
      }
   }

   protected void enableScissor(DrawContext context, float x1, float y1, float x2, float y2) {
      context.enableScissor((int)Math.floor((double)(x1 - 1.0F)), (int)Math.floor((double)y1), (int)Math.ceil((double)(x2 + 1.0F)), (int)Math.ceil((double)y2));
   }

   protected void disableScissor(DrawContext context) {
      context.disableScissor();
   }

   protected int getTextWidth(String text) {
      if (text.isEmpty()) {
         return 0;
      } else {
         return FontModule.INSTANCE.isEnabled() ? FontManager.FONT_RENDERER.getStringWidth(text) : mc.textRenderer.getWidth(text);
      }
   }
}
