package net.tidal.client.impl.world;

import lombok.Generated;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class LivingEntityState extends EntityState {
   private final float totalHealth;
   private final int totalArmor;
   private final Iterable<ItemStack> armorItems;
   private final Item heldItem;
   private final int resistanceAmplifier;

   public LivingEntityState(LivingEntity livingEntity) {
      super(livingEntity);
      this.totalHealth = livingEntity.getHealth() + livingEntity.getAbsorptionAmount();
      this.totalArmor = livingEntity.getArmor();
      this.armorItems = livingEntity.getArmorItems();
      this.heldItem = livingEntity.getMainHandStack().getItem();
      StatusEffectInstance resistance = livingEntity.getStatusEffect(StatusEffects.RESISTANCE);
      this.resistanceAmplifier = resistance != null ? resistance.getAmplifier() : -1;
   }

   @Generated
   public float getTotalHealth() {
      return this.totalHealth;
   }

   @Generated
   public int getTotalArmor() {
      return this.totalArmor;
   }

   @Generated
   public Iterable<ItemStack> getArmorItems() {
      return this.armorItems;
   }

   @Generated
   public Item getHeldItem() {
      return this.heldItem;
   }

   @Generated
   public int getResistanceAmplifier() {
      return this.resistanceAmplifier;
   }
}
