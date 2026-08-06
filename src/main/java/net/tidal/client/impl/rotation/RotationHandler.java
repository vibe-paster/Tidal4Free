package net.tidal.client.impl.rotation;

import lombok.Generated;
import net.minecraft.client.network.ClientPlayerEntity;
import net.tidal.client.impl.Managers;

public class RotationHandler {
   private Rotation cachedRotation;

   public void applyRotations(ClientPlayerEntity player) {
      this.cachedRotation = new Rotation(player);
      Rotation curr = Managers.ROTATION.getClientRotation();
      curr.apply(player);
   }

   public void revertRotations(ClientPlayerEntity player) {
      if (player != null && this.cachedRotation != null) {
         this.cachedRotation.apply(player);
         this.cachedRotation = null;
      }
   }

   public void resetRotations(Rotation playerRotation, float speed) {
      if (Managers.ROTATION.hasClientRotation()) {
         Managers.ROTATION.clearClientRotation();
      }
   }

   @Generated
   public Rotation getCachedRotation() {
      return this.cachedRotation;
   }
}
