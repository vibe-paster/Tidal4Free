package net.tidal.client.impl.render.animation;

import lombok.Generated;

public class Smoother {
   private double smoothedValue;

   public double smooth(double original, double smoother, double delta) {
      double alpha = (double)1.0F - Math.exp(-smoother * delta);
      this.smoothedValue += (original - this.smoothedValue) * alpha;
      return this.smoothedValue;
   }

   public void clear() {
      this.smoothedValue = (double)0.0F;
   }

   @Generated
   public double getSmoothedValue() {
      return this.smoothedValue;
   }

   @Generated
   public void setSmoothedValue(double smoothedValue) {
      this.smoothedValue = smoothedValue;
   }
}
