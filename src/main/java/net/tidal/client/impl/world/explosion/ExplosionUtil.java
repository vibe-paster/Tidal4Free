package net.tidal.client.impl.world.explosion;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.DamageUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.explosion.Explosion;
import net.tidal.client.impl.module.client.InventoryModule;
import net.tidal.client.util.item.EnchantUtil;
import org.apache.commons.lang3.mutable.MutableInt;

public final class ExplosionUtil {
   public static double crystalDamageToEntity(BlockView blockView, LivingEntity entity, Vec3d explosion) {
      return crystalDamageToEntity(blockView, entity, explosion, false, Collections.emptySet());
   }

   public static double crystalDamageToEntity(BlockView blockView, LivingEntity entity, Vec3d explosion, boolean ignoreTerrain, Set<BlockPos> ignoreBlocks) {
      return damageToEntity(blockView, entity, explosion, 12.0F, ignoreTerrain, ignoreBlocks);
   }

   public static double damageToEntity(BlockView blockView, LivingEntity entity, Vec3d explosion, float power, boolean ignoreTerrain, Set<BlockPos> ignoreBlocks) {
      float dmg = ExplosionTrace.getDamageToPos(blockView, explosion, entity.method_19538(), entity.method_5829(), power, ignoreTerrain, ignoreBlocks);
      return (double)getAppliedDamageToEntity(entity, dmg);
   }

   public static float getAppliedDamageToEntity(Entity entity, float damage) {
      return Math.max(0.0F, getReduction(entity, MinecraftClient.getInstance().world.method_48963().explosion((Explosion)null), damage));
   }

   private static float getReduction(Entity entity, DamageSource damageSource, float damage) {
      if (damageSource.isScaledWithDifficulty()) {
         switch (MinecraftClient.getInstance().world.method_8407()) {
            case EASY -> damage = Math.min(damage / 2.0F + 1.0F, damage);
            case HARD -> damage *= 1.5F;
         }
      }

      if (entity instanceof LivingEntity livingEntity) {
         damage = DamageUtil.getDamageLeft(livingEntity, damage, damageSource, getArmor(livingEntity), (float)getAttributeValue(livingEntity, EntityAttributes.ARMOR_TOUGHNESS));
         damage = getResistanceReduction(livingEntity, damage);
         damage = getProtectionReduction(livingEntity, damage);
      }

      return damage;
   }

   private static float getArmor(LivingEntity entity) {
      return (float)Math.floor(getAttributeValue(entity, EntityAttributes.ARMOR));
   }

   private static double getAttributeValue(LivingEntity entity, RegistryEntry<EntityAttribute> attribute) {
      try {
         return entity.getAttributeValue(attribute);
      } catch (NullPointerException var3) {
         return (double)0.0F;
      }
   }

   private static float getProtectionReduction(Entity player, float damage) {
      if (player instanceof LivingEntity livingEntity) {
         float protLevel = getProtectionAmount(livingEntity.getArmorItems());
         return DamageUtil.getInflictedDamage(damage, protLevel);
      } else {
         return 0.0F;
      }
   }

   private static float getProtectionAmount(Iterable<ItemStack> equipment) {
      MutableInt mutableInt = new MutableInt();
      equipment.forEach((i) -> {
         if ((Boolean)InventoryModule.INSTANCE.getAssumeEnchanted().getValue() && EnchantUtil.isEnchantsObfuscated(i)) {
            ComponentMap item = i.getItem().getComponents();
            if (item.contains(DataComponentTypes.EQUIPPABLE)) {
               mutableInt.add(((EquippableComponent)item.get(DataComponentTypes.EQUIPPABLE)).slot().getIndex() == 2 ? 8 : 4);
            }
         } else {
            ItemEnchantmentsComponent enchantments = EnchantmentHelper.getEnchantments(i);

            for(RegistryEntry<Enchantment> enchantment : enchantments.getEnchantments()) {
               if (enchantment.getIdAsString().contains("protection")) {
                  mutableInt.add(enchantments.getLevel(enchantment));
               }

               if (enchantment.getIdAsString().contains("blast_protection")) {
                  mutableInt.add(enchantments.getLevel(enchantment) * 2);
               }
            }
         }

      });
      return (float)mutableInt.intValue();
   }

   private static float getResistanceReduction(LivingEntity player, float damage) {
      StatusEffectInstance resistance = player.getStatusEffect(StatusEffects.RESISTANCE);
      if (resistance != null) {
         int lvl = resistance.getAmplifier() + 1;
         damage *= 1.0F - (float)lvl * 0.2F;
      }

      return Math.max(damage, 0.0F);
   }

   public static int getArmorDurabilityDamage(ItemStack stack, float damage) {
      int dmg = (int)(damage / 4.0F);
      if (dmg < 1) {
         dmg = 1;
      }

      int level = EnchantUtil.getLevel(Enchantments.UNBREAKING, stack);
      double p = 0.6 + 0.4 / ((double)level + (double)1.0F);
      int result = 0;

      for(int i = 0; i < dmg; ++i) {
         if (ThreadLocalRandom.current().nextDouble() < p) {
            ++result;
         }
      }

      return result;
   }

   @Generated
   private ExplosionUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
