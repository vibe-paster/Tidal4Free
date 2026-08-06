package net.tidal.client.impl.event.entity.decoration;

import lombok.Generated;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.util.math.Vec3d;
import net.tidal.eventbus.Event;

public class EndCrystalExplosionEvent extends Event {
   private final Vec3d pos;
   private final DamageSource damageSource;

   @Generated
   public EndCrystalExplosionEvent(Vec3d pos, DamageSource damageSource) {
      this.pos = pos;
      this.damageSource = damageSource;
   }

   @Generated
   public Vec3d getPos() {
      return this.pos;
   }

   @Generated
   public DamageSource getDamageSource() {
      return this.damageSource;
   }
}
