package net.tidal.client.impl.module.combat.crystal;

import java.util.function.Supplier;
import lombok.Generated;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.impl.module.combat.AutoCrystalModule;
import net.tidal.client.impl.module.combat.util.AsyncDamageUtil;
import net.tidal.client.impl.world.LivingEntityState;
import net.tidal.client.impl.world.explosion.ExplosionUtil;
import net.tidal.client.util.item.ItemUtil;

public class CrystalDataFactory {
   private final AutoCrystalModule autoCrystal;

   public <T> CrystalData<T> createData(T value, Vec3d crystalVec, LivingEntityState target, float damageToTarget, float damageToPlayer) {
      return this.<T>createData(value, crystalVec, target, damageToTarget, damageToPlayer, (Supplier)null);
   }

   public <T> CrystalData<T> createData(T value, Vec3d crystalVec, LivingEntityState target, float damageToTarget, float damageToPlayer, Supplier<String> immediateTag) {
      if (!(Boolean)this.autoCrystal.getOverrideConfig().getValue() || !this.isLethalCrystal(target, damageToTarget) && !this.isArmorBreaker(target, damageToTarget)) {
         if (immediateTag != null) {
            String tagText = (String)immediateTag.get();
            if (tagText != null) {
               return new CrystalData.Immediate<T>(tagText, value, crystalVec, target, damageToTarget, damageToPlayer);
            }
         }

         return new CrystalData<T>(value, crystalVec, target, (double)damageToTarget, (double)damageToPlayer);
      } else {
         return new CrystalData.Immediate<T>(value, crystalVec, target, damageToTarget, damageToPlayer);
      }
   }

   private boolean isLethalCrystal(LivingEntityState target, float damageToTarget) {
      return target.getTotalHealth() - AsyncDamageUtil.getAssumedDamage(damageToTarget, target) * (Float)this.autoCrystal.getDamageMultiplier().getValue() < 0.0F;
   }

   private boolean isArmorBreaker(LivingEntityState target, float damage) {
      for(ItemStack armorStack : target.getArmorItems()) {
         if (!armorStack.isEmpty()) {
            int armorDamage = ExplosionUtil.getArmorDurabilityDamage(armorStack, damage);
            float durability = (float)ItemUtil.getDurability(armorStack) - (float)armorDamage * (Float)this.autoCrystal.getArmorMultiplier().getValue();
            if (durability <= 0.0F) {
               return true;
            }
         }
      }

      return false;
   }

   @Generated
   public CrystalDataFactory(AutoCrystalModule autoCrystal) {
      this.autoCrystal = autoCrystal;
   }
}
