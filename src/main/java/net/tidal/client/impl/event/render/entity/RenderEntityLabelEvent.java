package net.tidal.client.impl.event.render.entity;

import lombok.Generated;
import net.minecraft.entity.Entity;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class RenderEntityLabelEvent extends Event {
   private final Entity entity;

   @Generated
   public RenderEntityLabelEvent(Entity entity) {
      this.entity = entity;
   }

   @Generated
   public Entity getEntity() {
      return this.entity;
   }
}
