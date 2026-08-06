package net.tidal.client.impl.render;

import java.awt.Color;
import lombok.Generated;

public final class ColorUtil {
   public static int interpolateColor(float value, int c1, int c2) {
      float[] s = getRGBValues(c1);
      float[] e = getRGBValues(c2);
      return (new Color(s[0] * value + e[0] * (1.0F - value), s[1] * value + e[1] * (1.0F - value), s[2] * value + e[2] * (1.0F - value), s[3] * value + e[3] * (1.0F - value))).getRGB();
   }

   public static int withTransparency(Color color, float alpha) {
      float[] rgb = getRGBValues(color.getRGB());
      return (new Color(rgb[0], rgb[1], rgb[2], alpha)).getRGB();
   }

   public static int withTransparency(int color, float alpha) {
      if (alpha == 1.0F) {
         return color;
      } else {
         float colorAlpha = (float)(color >> 24 & 255);
         alpha = Math.max(0.0F, Math.min(1.0F, alpha));
         int colorAlphaInt = Math.max(10, (int)(colorAlpha * alpha));
         return colorAlphaInt << 24 | color & 16777215;
      }
   }

   public static int brighten(int color, int amount, float factor) {
      if (factor == 0.0F) {
         return color;
      } else {
         int a = color >>> 24 & 255;
         int r = color >>> 16 & 255;
         int g = color >>> 8 & 255;
         int b = color & 255;
         a = Math.min(255, (int)((float)a + (float)amount * factor));
         return a << 24 | r << 16 | g << 8 | b;
      }
   }

   public static float[] getRGBValues(int color) {
      Color c = new Color(color, color >>> 24 != 0);
      float r = (float)c.getRed() / 255.0F;
      float g = (float)c.getGreen() / 255.0F;
      float b = (float)c.getBlue() / 255.0F;
      float a = (float)c.getAlpha() / 255.0F;
      return new float[]{r, g, b, a};
   }

   public static int[] getRGBColorValues(int color) {
      int r = color >> 16 & 255;
      int g = color >> 8 & 255;
      int b = color & 255;
      int a = (color & -16777216) != -16777216 ? 255 : color >> 24 & 255;
      return new int[]{r, g, b, a};
   }

   public static Color hslToColor(float f, float f2, float f3, float f4) {
      f %= 360.0F;
      float var8;
      float f5 = (double)f3 < (double)0.5F ? f3 * (1.0F + f2) : (f3 /= 100.0F) + (var8 = f2 / 100.0F) - var8 * f3;
      f2 = 2.0F * f3 - f5;
      float var7;
      f3 = Math.max(0.0F, colorCalc(f2, f5, (var7 = f / 360.0F) + 0.33333334F));
      float f6 = Math.max(0.0F, colorCalc(f2, f5, var7));
      f2 = Math.max(0.0F, colorCalc(f2, f5, var7 - 0.33333334F));
      f3 = Math.min(f3, 1.0F);
      f6 = Math.min(f6, 1.0F);
      f2 = Math.min(f2, 1.0F);
      return new Color(f3, f6, f2, f4);
   }

   private static float colorCalc(float f, float f2, float f3) {
      if (f3 < 0.0F) {
         ++f3;
      }

      if (f3 > 1.0F) {
         --f3;
      }

      if (6.0F * f3 < 1.0F) {
         return f + (f2 - f) * 6.0F * f3;
      } else if (2.0F * f3 < 1.0F) {
         return f2;
      } else {
         return 3.0F * f3 < 2.0F ? f + (f2 - f) * 6.0F * (0.6666667F - f3) : f;
      }
   }

   public static float getRainbowHue(float speedFactor, int offset) {
      float speed = 2500.0F / speedFactor;
      return (float)((System.currentTimeMillis() + (long)offset) % (long)((int)speed)) / speed;
   }

   public static float getPulse(float speedFactor, float depthFactor, float value, int offset) {
      float time = (float)Math.sin((double)(getRainbowHue(speedFactor / 36.0F, (int)((float)offset / speedFactor)) * 360.0F));
      float variation = time * (depthFactor / 8.0F);
      return Math.max(0.0F, Math.min(1.0F, value - depthFactor / 8.0F + variation));
   }

   public static int getPulse(float speedFactor, float depthFactor, int offset, int color) {
      int[] rgba = getRGBColorValues(color);
      float[] hsb = Color.RGBtoHSB(rgba[0], rgba[1], rgba[2], (float[])null);
      return Color.HSBtoRGB(hsb[0], hsb[1], getPulse(speedFactor, depthFactor, hsb[2], -offset));
   }

   @Generated
   private ColorUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
