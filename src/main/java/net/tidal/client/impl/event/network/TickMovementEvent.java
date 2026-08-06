package net.tidal.client.impl.event.network;

import lombok.Generated;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class TickMovementEvent extends Event {
   private int iterations;

   @Generated
   public int getIterations() {
      return this.iterations;
   }

   @Generated
   public void setIterations(int iterations) {
      this.iterations = iterations;
   }
}
