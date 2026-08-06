package net.tidal.client.impl.event.world;

import lombok.Generated;
import net.minecraft.world.explosion.ExplosionImpl;
import net.tidal.eventbus.Event;

public class WorldExplosionEvent extends Event {
   private final ExplosionImpl explosion;

   @Generated
   public WorldExplosionEvent(ExplosionImpl explosion) {
      this.explosion = explosion;
   }

   @Generated
   public ExplosionImpl getExplosion() {
      return this.explosion;
   }
}
