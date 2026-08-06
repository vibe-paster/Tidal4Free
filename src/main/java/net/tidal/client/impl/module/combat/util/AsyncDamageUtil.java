package net.tidal.client.impl.module.combat.util;

import lombok.Generated;
import net.tidal.client.impl.world.LivingEntityState;

public final class AsyncDamageUtil {
   private static final float ASSUMED_ARMOR_REDUCTION = 0.11F;

   public static float getAssumedDamage(float baseDamage, LivingEntityState state) {
      float damage = state.getTotalArmor() > 0 ? baseDamage * 0.11F : baseDamage;
      int resistanceLevel = state.getResistanceAmplifier();
      if (resistanceLevel >= 0) {
         damage *= 1.0F - (float)(resistanceLevel + 1) * 0.2F;
      }

      return Math.max(damage, 0.0F);
   }

   @Generated
   private AsyncDamageUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
