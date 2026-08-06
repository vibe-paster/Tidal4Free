package net.tidal.client.util.math;

import java.util.concurrent.CopyOnWriteArrayList;

public class PerSecond {
   private final CopyOnWriteArrayList<Long> counter = new CopyOnWriteArrayList();

   public void count() {
      this.counter.add(System.currentTimeMillis() + 1000L);
   }

   public int getPerSecond() {
      long time = System.currentTimeMillis();

      while(!this.counter.isEmpty() && this.counter.getFirst() != null && (Long)this.counter.getFirst() < time) {
         this.counter.removeFirst();
      }

      return this.counter.size();
   }
}
