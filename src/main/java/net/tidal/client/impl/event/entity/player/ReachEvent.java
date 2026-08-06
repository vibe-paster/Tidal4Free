package net.tidal.client.impl.event.entity.player;

import lombok.Generated;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class ReachEvent extends Event {
   private double reach;

   @Generated
   public double getReach() {
      return this.reach;
   }

   @Generated
   public void setReach(double reach) {
      this.reach = reach;
   }
}
