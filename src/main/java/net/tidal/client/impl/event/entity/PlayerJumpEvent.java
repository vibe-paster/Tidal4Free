package net.tidal.client.impl.event.entity;

import lombok.Generated;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

public class PlayerJumpEvent extends Event {
   @Cancelable
   public static class Pre extends PlayerJumpEvent {
   }

   public static class Post extends PlayerJumpEvent {
   }

   @Cancelable
   public static class Yaw extends PlayerJumpEvent {
      private float yaw;

      public Yaw(float yaw) {
         this.yaw = yaw;
      }

      @Generated
      public float getYaw() {
         return this.yaw;
      }

      @Generated
      public void setYaw(float yaw) {
         this.yaw = yaw;
      }
   }
}
