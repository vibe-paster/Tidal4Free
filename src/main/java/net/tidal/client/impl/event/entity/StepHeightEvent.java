package net.tidal.client.impl.event.entity;

import lombok.Generated;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class StepHeightEvent extends Event {
   private float stepHeight;

   @Generated
   public float getStepHeight() {
      return this.stepHeight;
   }

   @Generated
   public void setStepHeight(float stepHeight) {
      this.stepHeight = stepHeight;
   }
}
