package net.tidal.client.impl.module.combat.util;

import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.MathHelper;
import net.tidal.client.impl.world.explosion.ExplosionUtil;

public final class DamageUtil {
   public static float getHealth(LivingEntity entity) {
      return entity.getHealth() + entity.getAbsorptionAmount();
   }

   public static boolean willDamageKillEntity(double damage, LivingEntity entity) {
      return (double)getHealth(entity) - damage < (double)0.5F;
   }

   public static double getCrystalDamage(LivingEntity entity) {
      double crystalDmg = (double)0.0F;

      for(Entity e : MinecraftClient.getInstance().world.getEntities()) {
         if (e instanceof EndCrystalEntity crystal) {
            if (entity.method_5858(e) <= (double)144.0F) {
               double damage = ExplosionUtil.crystalDamageToEntity(MinecraftClient.getInstance().world, entity, crystal.method_19538());
               if (damage > crystalDmg) {
                  crystalDmg = damage;
               }
            }
         }
      }

      return crystalDmg;
   }

   public static int getFallDamage(LivingEntity entity, double fallDistance, float damageMultiplier) {
      StatusEffectInstance statusEffectInstance = entity.getStatusEffect(StatusEffects.JUMP_BOOST);
      float f = statusEffectInstance == null ? 0.0F : (float)(statusEffectInstance.getAmplifier() + 1);
      return MathHelper.ceil((fallDistance - (double)3.0F - (double)f) * (double)damageMultiplier);
   }

   @Generated
   private DamageUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
