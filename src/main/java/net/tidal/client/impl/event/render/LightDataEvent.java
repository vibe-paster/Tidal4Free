package net.tidal.client.impl.event.render;

import lombok.Generated;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class LightDataEvent extends Event {
   private int sl;

   @Generated
   public int getSl() {
      return this.sl;
   }

   @Generated
   public void setSl(int sl) {
      this.sl = sl;
   }
}
