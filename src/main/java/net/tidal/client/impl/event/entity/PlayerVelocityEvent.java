package net.tidal.client.impl.event.entity;

import lombok.Generated;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class PlayerVelocityEvent extends Event {
   private float yaw;

   @Generated
   public float getYaw() {
      return this.yaw;
   }

   @Generated
   public void setYaw(float yaw) {
      this.yaw = yaw;
   }
}
