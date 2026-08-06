package net.tidal.client.impl.event.entity;

import lombok.Generated;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class HandSwingDurationEvent extends Event {
   private int swingDuration;

   @Generated
   public int getSwingDuration() {
      return this.swingDuration;
   }

   @Generated
   public void setSwingDuration(int swingDuration) {
      this.swingDuration = swingDuration;
   }
}
