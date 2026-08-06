package net.tidal.client.util.math;

import java.util.Arrays;
import net.tidal.client.api.math.NanoTimer;
import net.tidal.client.api.math.Timer;

public class QueueAverage {
   private final double[] buf;
   private int idx = 0;
   private int count = 0;
   private double sum = (double)0.0F;
   private final long clearTime;
   private final Timer lastAddTime = new NanoTimer();

   public QueueAverage(int capacity) {
      this.buf = new double[capacity];
      this.clearTime = -1L;
   }

   public QueueAverage(int capacity, long clearTime) {
      this.buf = new double[capacity];
      this.clearTime = clearTime;
   }

   public void add(double v) {
      this.lastAddTime.reset();
      if (this.count < this.buf.length) {
         this.buf[this.idx] = v;
         this.sum += v;
         ++this.count;
      } else {
         this.sum -= this.buf[this.idx];
         this.buf[this.idx] = v;
         this.sum += v;
      }

      if (++this.idx == this.buf.length) {
         this.idx = 0;
      }

   }

   public double average() {
      if (this.clearTime != -1L && this.lastAddTime.hasPassed(this.clearTime)) {
         this.clear();
      }

      return this.count == 0 ? (double)0.0F : this.sum / (double)this.count;
   }

   public double latest() {
      if (this.count == 0) {
         return (double)0.0F;
      } else {
         if (this.clearTime != -1L && this.lastAddTime.hasPassed(this.clearTime)) {
            this.clear();
         }

         int last = this.idx == 0 ? this.buf.length - 1 : this.idx - 1;
         return this.buf[last];
      }
   }

   public int size() {
      return this.count;
   }

   public void clear() {
      this.idx = 0;
      this.count = 0;
      this.sum = (double)0.0F;
      Arrays.fill(this.buf, (double)0.0F);
   }
}
