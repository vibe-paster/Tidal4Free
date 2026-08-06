package net.tidal.client.api.math;

import java.util.concurrent.TimeUnit;
import net.minecraft.util.math.MathHelper;

public class NanoTimer implements Timer {
   private long maxTime;
   private long time = System.nanoTime();

   public boolean hasPassed(Number time) {
      return this.hasPassed(time, TimeUnit.MILLISECONDS);
   }

   public boolean hasPassed(Number time, TimeUnit unit) {
      this.maxTime = time.longValue();
      return this.getElapsedTime(unit) > this.maxTime;
   }

   public void reset() {
      this.time = System.nanoTime();
   }

   public long getElapsedTime() {
      return this.getElapsedTime(TimeUnit.MILLISECONDS);
   }

   public long getElapsedTime(TimeUnit timeUnit) {
      return timeUnit.convert(System.nanoTime() - this.time, TimeUnit.NANOSECONDS);
   }

   public float getFactor() {
      return MathHelper.clamp((float)this.getElapsedTime() / (float)this.maxTime, 0.0F, 1.0F);
   }
}
