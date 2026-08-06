package net.tidal.client.impl.event.render;

import lombok.Generated;
import net.minecraft.entity.Entity;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class CrosshairTargetEvent extends Event {
   private final Entity entity;

   @Generated
   public CrosshairTargetEvent(Entity entity) {
      this.entity = entity;
   }

   @Generated
   public Entity getEntity() {
      return this.entity;
   }
}
