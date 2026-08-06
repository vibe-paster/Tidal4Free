package net.tidal.client.impl.event.render.entity;

import lombok.Generated;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class PlayerTransformsEvent extends Event {
   private final float tickDelta;
   private float yaw;
   private float pitch;

   @Generated
   public PlayerTransformsEvent(float tickDelta) {
      this.tickDelta = tickDelta;
   }

   @Generated
   public float getTickDelta() {
      return this.tickDelta;
   }

   @Generated
   public float getYaw() {
      return this.yaw;
   }

   @Generated
   public float getPitch() {
      return this.pitch;
   }

   @Generated
   public void setYaw(float yaw) {
      this.yaw = yaw;
   }

   @Generated
   public void setPitch(float pitch) {
      this.pitch = pitch;
   }
}
