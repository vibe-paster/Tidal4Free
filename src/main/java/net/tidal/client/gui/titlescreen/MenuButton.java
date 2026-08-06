package net.tidal.client.gui.titlescreen;

import java.awt.Color;
import lombok.Generated;
import net.minecraft.client.gui.DrawContext;
import net.tidal.client.api.font.FontManager;
import net.tidal.client.api.font.FontRenderer;
import net.tidal.client.gui.Mouse;
import net.tidal.client.impl.render.animation.ColorAnimation;

public class MenuButton {
   private static final FontRenderer RENDERER;
   private final ColorAnimation animation = new ColorAnimation(150.0F);
   private final String name;
   private final Runnable runnable;
   private final float x;
   private final float y;

   public void render(DrawContext context, double mouseX, double mouseY, float delta) {
      boolean hovered = Mouse.isHovering(mouseX, mouseY, this.getX(), this.getY() - 2.0F, this.getWidth(), RENDERER.getFontHeight() + 2.0F);
      this.animation.setState(hovered);
      int color = this.animation.getColor(new Color(128, 128, 128, 128), Color.WHITE).getRGB();
      RENDERER.drawString(context, this.name, (double)this.x, (double)this.y, color);
   }

   public void mouseClicked(double mouseX, double mouseY, int button) {
      if (Mouse.isHovering(mouseX, mouseY, this.getX(), this.getY(), this.getWidth(), RENDERER.getFontHeight()) && button == 0) {
         this.runnable.run();
      }

   }

   public float getWidth() {
      return (float)RENDERER.getStringWidth(this.name);
   }

   @Generated
   public MenuButton(String name, Runnable runnable, float x, float y) {
      this.name = name;
      this.runnable = runnable;
      this.x = x;
      this.y = y;
   }

   @Generated
   public ColorAnimation getAnimation() {
      return this.animation;
   }

   @Generated
   public String getName() {
      return this.name;
   }

   @Generated
   public Runnable getRunnable() {
      return this.runnable;
   }

   @Generated
   public float getX() {
      return this.x;
   }

   @Generated
   public float getY() {
      return this.y;
   }

   static {
      RENDERER = FontManager.FONT_RENDERER;
   }
}
