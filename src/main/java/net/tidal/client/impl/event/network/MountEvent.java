package net.tidal.client.impl.event.network;

import lombok.Generated;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.PigEntity;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class MountEvent extends Event {
   @Cancelable
   public static class JumpStrength extends MountEvent {
      private float jumpStrength;

      @Generated
      public float getJumpStrength() {
         return this.jumpStrength;
      }

      @Generated
      public void setJumpStrength(float jumpStrength) {
         this.jumpStrength = jumpStrength;
      }
   }

   @Cancelable
   public static class PigAI extends MountEvent {
      private final PigEntity pigEntity;

      public boolean isMounted(Entity entity) {
         return this.pigEntity.method_5685().contains(entity);
      }

      @Generated
      public PigAI(PigEntity pigEntity) {
         this.pigEntity = pigEntity;
      }
   }
}
