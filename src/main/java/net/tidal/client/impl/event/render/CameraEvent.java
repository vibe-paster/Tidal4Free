package net.tidal.client.impl.event.render;

import lombok.Generated;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

public class CameraEvent extends Event {
   private final float tickDelta;

   public CameraEvent(float tickDelta) {
      this.tickDelta = tickDelta;
   }

   @Generated
   public float getTickDelta() {
      return this.tickDelta;
   }

   @Cancelable
   public static class Position extends CameraEvent {
      private double x;
      private double y;
      private double z;

      public Position(double x, double y, double z, float tickDelta) {
         super(tickDelta);
         this.x = x;
         this.y = y;
         this.z = z;
      }

      @Generated
      public double getX() {
         return this.x;
      }

      @Generated
      public double getY() {
         return this.y;
      }

      @Generated
      public double getZ() {
         return this.z;
      }

      @Generated
      public void setX(double x) {
         this.x = x;
      }

      @Generated
      public void setY(double y) {
         this.y = y;
      }

      @Generated
      public void setZ(double z) {
         this.z = z;
      }
   }

   @Cancelable
   public static class Rotation extends CameraEvent {
      private float yaw;
      private float pitch;

      public Rotation(float yaw, float pitch, float tickDelta) {
         super(tickDelta);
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

      @Generated
      public void setYaw(float yaw) {
         this.yaw = yaw;
      }

      @Generated
      public void setPitch(float pitch) {
         this.pitch = pitch;
      }
   }
}
