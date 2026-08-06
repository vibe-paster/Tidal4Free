package net.tidal.client.impl.combat;

import lombok.Generated;
import net.minecraft.entity.Entity;
import net.tidal.eventbus.Event;

public class TotemPopEvent extends Event {
   private final Entity entity;
   private final int pops;

   @Generated
   public TotemPopEvent(Entity entity, int pops) {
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
