package net.tidal.client.impl.event.entity;

import lombok.Generated;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.tidal.eventbus.Event;

public class EntityDamageEvent extends Event {
   private final Entity entity;
   private final DamageSource damageSource;
   private final float amount;

   @Generated
   public EntityDamageEvent(Entity entity, DamageSource damageSource, float amount) {
      this.entity = entity;
      this.damageSource = damageSource;
      this.amount = amount;
   }

   @Generated
   public Entity getEntity() {
      return this.entity;
   }

   @Generated
   public DamageSource getDamageSource() {
      return this.damageSource;
   }

   @Generated
   public float getAmount() {
      return this.amount;
   }
}
