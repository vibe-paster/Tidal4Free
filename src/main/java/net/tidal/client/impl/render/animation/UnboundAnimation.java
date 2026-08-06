package net.tidal.client.impl.render.animation;

import lombok.Generated;
import net.minecraft.util.math.MathHelper;
import net.tidal.client.impl.render.Easing;

public class UnboundAnimation {
   private float target;
   private float prev;
   private long lastMillis;
   private Easing easing;
   private final int length;

   public UnboundAnimation(int length, Easing easing) {
      this.prev = 0.0F;
      this.target = 0.0F;
      this.length = length;
      this.easing = easing;
      this.lastMillis = System.currentTimeMillis();
   }

   public UnboundAnimation(float prev, float current, int length, Easing easing) {
      this.prev = prev;
      this.target = current;
      this.length = length;
      this.easing = easing;
      this.lastMillis = System.currentTimeMillis();
   }

   public float get() {
      return (float)MathHelper.lerp(this.easing.ease((double)toDelta(this.lastMillis, this.length)), (double)this.prev, (double)this.target);
   }

   public float get(float target) {
      float lerp = (float)MathHelper.lerp(this.easing.ease((double)toDelta(this.lastMillis, this.length)), (double)this.prev, (double)this.target);
      if (this.target != target) {
         this.prev = lerp;
         this.target = target;
         this.lastMillis = System.currentTimeMillis();
      }

      return lerp;
   }

   public double getFactor() {
      long elapsedTime = System.currentTimeMillis() - this.lastMillis;
      float rawFactor = Math.min(1.0F, Math.max(0.0F, (float)elapsedTime / (float)this.length));
      return this.easing.ease((double)rawFactor);
   }

   public static float toDelta(long start, int length) {
      return MathHelper.clamp((float)toDelta(start) / (float)length, 0.0F, 1.0F);
   }

   public static long toDelta(long start) {
      return System.currentTimeMillis() - start;
   }

   @Generated
   public float getTarget() {
      return this.target;
   }

   @Generated
   public float getPrev() {
      return this.prev;
   }

   @Generated
   public long getLastMillis() {
      return this.lastMillis;
   }

   @Generated
   public Easing getEasing() {
      return this.easing;
   }

   @Generated
   public int getLength() {
      return this.length;
   }

   @Generated
   public void setTarget(float target) {
      this.target = target;
   }

   @Generated
   public void setPrev(float prev) {
      this.prev = prev;
   }

   @Generated
   public void setLastMillis(long lastMillis) {
      this.lastMillis = lastMillis;
   }

   @Generated
   public void setEasing(Easing easing) {
      this.easing = easing;
   }
}
