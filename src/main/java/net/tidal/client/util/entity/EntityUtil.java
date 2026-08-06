package net.tidal.client.util.entity;

import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.mob.AmbientEntity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.ZombifiedPiglinEntity;
import net.minecraft.entity.passive.BeeEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;

public final class EntityUtil {
   public static boolean isHostile(Entity entity) {
      return entity instanceof Monster && !isNeutral(entity);
   }

   public static boolean isPassive(Entity entity) {
      return entity instanceof PassiveEntity || entity instanceof AmbientEntity || entity instanceof SquidEntity;
   }

   public static boolean isHostile(EntityType<?> type) {
      return type.getSpawnGroup() == SpawnGroup.MONSTER;
   }

   public static boolean isPassive(EntityType<?> type) {
      SpawnGroup group = type.getSpawnGroup();
      return group == SpawnGroup.CREATURE || group == SpawnGroup.AMBIENT || type == EntityType.SQUID || type == EntityType.GLOW_SQUID;
   }

   private static boolean isNeutral(Entity entity) {
      boolean var10000;
      label41: {
         if (entity instanceof EndermanEntity enderman) {
            if (!enderman.method_6510()) {
               break label41;
            }
         }

         if (entity instanceof ZombifiedPiglinEntity piglin) {
            if (!piglin.method_6510()) {
               break label41;
            }
         }

         if (entity instanceof WolfEntity wolf) {
            if (!wolf.method_6510()) {
               break label41;
            }
         }

         if (entity instanceof IronGolemEntity ironGolem) {
            if (!ironGolem.method_6510()) {
               break label41;
            }
         }

         if (entity instanceof BeeEntity bee) {
            if (!bee.method_6510()) {
               break label41;
            }
         }

         var10000 = false;
         return var10000;
      }

      var10000 = true;
      return var10000;
   }

   public static BlockPos getRoundedBlockPos(Entity entity) {
      return BlockPos.ofFloored((double)entity.getBlockX(), (double)Math.round(entity.getY()), (double)entity.getBlockZ());
   }

   public static List<ItemStack> getEquippedItems(LivingEntity entity) {
      List<ItemStack> stacks = new ArrayList();
      EquipmentSlot.VALUES.forEach((equipmentSlot) -> stacks.add(entity.getEquippedStack(equipmentSlot)));
      return stacks;
   }

   @Generated
   private EntityUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
