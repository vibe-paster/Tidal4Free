package net.tidal.client.impl.event.entity.player;

import lombok.Generated;
import net.minecraft.util.math.Vec3d;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

public class TravelEvent extends Event {
   private Vec3d movementInput;

   @Generated
   public TravelEvent(Vec3d movementInput) {
      this.movementInput = movementInput;
   }

   @Generated
   public Vec3d getMovementInput() {
      return this.movementInput;
   }

   @Generated
   public void setMovementInput(Vec3d movementInput) {
      this.movementInput = movementInput;
   }

   @Cancelable
   public static class Pre extends TravelEvent {
      public Pre(Vec3d movementInput) {
         super(movementInput);
      }
   }

   public static class Post extends TravelEvent {
      public Post(Vec3d movementInput) {
         super(movementInput);
      }
   }
}
