package net.tidal.client.impl.rotation;

import lombok.Generated;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class ClientRotationEvent extends Event {
   private Rotation rotation;

   public ClientRotationEvent(Rotation rotation) {
      this.rotation = rotation;
   }

   public void setYaw(float yaw) {
      this.rotation.setYaw(yaw);
   }

   public void setPitch(float pitch) {
      this.rotation.setPitch(pitch);
   }

   @Generated
   public Rotation getRotation() {
      return this.rotation;
   }

   @Generated
   public void setRotation(Rotation rotation) {
      this.rotation = rotation;
   }
}
