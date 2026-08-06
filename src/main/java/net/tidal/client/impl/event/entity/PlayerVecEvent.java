package net.tidal.client.impl.event.entity;

import lombok.Generated;
import net.minecraft.util.math.Vec3d;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

public class PlayerVecEvent extends Event {
   private final float tickDelta;
   private Vec3d vec;

   public PlayerVecEvent(float tickDelta, Vec3d vec) {
      this.tickDelta = tickDelta;
      this.vec = vec;
   }

   @Generated
   public float getTickDelta() {
      return this.tickDelta;
   }

   @Generated
   public Vec3d getVec() {
      return this.vec;
   }

   @Generated
   public void setVec(Vec3d vec) {
      this.vec = vec;
   }

   @Cancelable
   public static class Rotation extends PlayerVecEvent {
      public Rotation(float tickDelta, Vec3d rotationVec) {
         super(tickDelta, rotationVec);
      }
   }

   @Cancelable
   public static class Camera extends PlayerVecEvent {
      public Camera(float tickDelta, Vec3d vec) {
         super(tickDelta, vec);
      }
   }
}
