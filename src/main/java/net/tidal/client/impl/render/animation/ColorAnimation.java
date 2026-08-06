package net.tidal.client.impl.render.animation;

import java.awt.Color;
import net.tidal.client.impl.render.Easing;

public class ColorAnimation extends Animation {
   public ColorAnimation(float length) {
      super(length);
   }

   public ColorAnimation(boolean initial, float length) {
      super(initial, length, Easing.LINEAR);
   }

   public ColorAnimation(boolean initial, float length, Easing easing) {
      super(initial, length, easing);
   }

   public Color getColor(Color start, Color end) {
      double factor = this.getFactor();
      return new Color((int)((double)start.getRed() + (double)(end.getRed() - start.getRed()) * factor), (int)((double)start.getGreen() + (double)(end.getGreen() - start.getGreen()) * factor), (int)((double)start.getBlue() + (double)(end.getBlue() - start.getBlue()) * factor), (int)((double)start.getAlpha() + (double)(end.getAlpha() - start.getAlpha()) * factor));
   }
}
