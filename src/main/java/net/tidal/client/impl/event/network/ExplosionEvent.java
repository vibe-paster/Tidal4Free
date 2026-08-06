package net.tidal.client.impl.event.network;

import lombok.Generated;
import net.minecraft.util.math.Vec3d;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class ExplosionEvent extends Event {
   private final Vec3d center;
   private Vec3d playerVelocity;

   public ExplosionEvent(Vec3d center, Vec3d playerVelocity) {
      this.center = center;
      this.playerVelocity = playerVelocity;
   }

   @Generated
   public Vec3d getCenter() {
      return this.center;
   }

   @Generated
   public Vec3d getPlayerVelocity() {
      return this.playerVelocity;
   }

   @Generated
   public void setPlayerVelocity(Vec3d playerVelocity) {
      this.playerVelocity = playerVelocity;
   }
}
