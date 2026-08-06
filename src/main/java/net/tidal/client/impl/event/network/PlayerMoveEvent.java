package net.tidal.client.impl.event.network;

import lombok.Generated;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class PlayerMoveEvent extends Event {
   private MovementType type;
   private Vec3d movement;

   public PlayerMoveEvent(MovementType type, Vec3d movement) {
      this.type = type;
      this.movement = movement;
   }

   @Generated
   public MovementType getType() {
      return this.type;
   }

   @Generated
   public Vec3d getMovement() {
      return this.movement;
   }

   @Generated
   public void setType(MovementType type) {
      this.type = type;
   }

   @Generated
   public void setMovement(Vec3d movement) {
      this.movement = movement;
   }
}
