package net.tidal.client.impl.event.render;

import lombok.Generated;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class CameraClipEvent extends Event {
   private float distance;

   @Generated
   public float getDistance() {
      return this.distance;
   }

   @Generated
   public void setDistance(float distance) {
      this.distance = distance;
   }
}
