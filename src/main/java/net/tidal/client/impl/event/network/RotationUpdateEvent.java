package net.tidal.client.impl.event.network;

import lombok.Generated;
import net.tidal.eventbus.Event;

public class RotationUpdateEvent extends Event {
   private final float yaw;
   private final float pitch;

   @Generated
   public RotationUpdateEvent(float yaw, float pitch) {
      this.yaw = yaw;
      this.pitch = pitch;
   }

   @Generated
   public float getYaw() {
      return this.yaw;
   }

   @Generated
   public float getPitch() {
      return this.pitch;
   }

   public static class Pre extends RotationUpdateEvent {
      public Pre() {
         super(0.0F, 0.0F);
      }
   }

   public static class PrePacket extends RotationUpdateEvent {
      public PrePacket() {
         super(0.0F, 0.0F);
      }
   }
}
