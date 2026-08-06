package net.tidal.client.impl.event.entity;

import lombok.Generated;
import net.minecraft.entity.Entity;
import net.tidal.eventbus.Event;

public class EntityDeathEvent extends Event {
   private final Entity entity;
   private final int pops;

   @Generated
   public EntityDeathEvent(Entity entity, int pops) {
      this.entity = entity;
      this.pops = pops;
   }

   @Generated
   public Entity getEntity() {
      return this.entity;
   }

   @Generated
   public int getPops() {
      return this.pops;
   }
}
