package net.tidal.client.impl.event.network;

import lombok.Generated;
import net.minecraft.entity.EntityType;
import net.minecraft.util.math.Vec3d;
import net.tidal.eventbus.Event;

public class EntitySpawnEvent extends Event {
   private final Vec3d pos;
   private final int entityId;
   private final EntityType<?> type;

   @Generated
   public EntitySpawnEvent(Vec3d pos, int entityId, EntityType<?> type) {
      this.pos = pos;
      this.entityId = entityId;
      this.type = type;
   }

   @Generated
   public Vec3d getPos() {
      return this.pos;
   }

   @Generated
   public int getEntityId() {
      return this.entityId;
   }

   @Generated
   public EntityType<?> getType() {
      return this.type;
   }
}
