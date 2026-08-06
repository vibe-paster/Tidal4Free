package net.tidal.client.impl.event.render;

import lombok.Generated;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class RenderTickCounterEvent extends Event {
   private float ticks;

   @Generated
   public float getTicks() {
      return this.ticks;
   }

   @Generated
   public void setTicks(float ticks) {
      this.ticks = ticks;
   }
}
