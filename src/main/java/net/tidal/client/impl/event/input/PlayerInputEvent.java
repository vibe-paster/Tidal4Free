package net.tidal.client.impl.event.input;

import lombok.Generated;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class PlayerInputEvent extends Event {
   private float movementForward;
   private float movementSideways;

   public PlayerInputEvent(float movementForward, float movementSideways) {
      this.movementForward = movementForward;
      this.movementSideways = movementSideways;
   }

   @Generated
   public float getMovementForward() {
      return this.movementForward;
   }

   @Generated
   public float getMovementSideways() {
      return this.movementSideways;
   }

   @Generated
   public void setMovementForward(float movementForward) {
      this.movementForward = movementForward;
   }

   @Generated
   public void setMovementSideways(float movementSideways) {
      this.movementSideways = movementSideways;
   }
}
