package net.tidal.client.util.entity;

import java.util.Collections;
import java.util.Optional;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.DamageUtil;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.explosion.Explosion;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.world.explosion.ExplosionTrace;
import net.tidal.client.impl.world.explosion.ExplosionUtil;
import net.tidal.client.util.item.EnchantUtil;

public class DamageableFakePlayer extends FakePlayerEntity {
   public DamageableFakePlayer(PlayerEntity player, String name) {
      super(player, name);
      this.setAbsorptionHealth(player.method_6067());
   }

   public void method_5670() {
      super.method_5670();

      for(StatusEffectInstance effectInstance : this.method_6026()) {
         StatusEffect effect = (StatusEffect)effectInstance.getEffectType().value();
         if (effect.canApplyUpdateEffect(effectInstance.getDuration(), effectInstance.getAmplifier())) {
            effect.applyUpdateEffect((ServerWorld)null, this, effectInstance.getAmplifier());
         }
      }

   }

   public void simulateAttackFrom(ClientWorld world, PlayerEntity entity) {
      float f = (float)entity.method_45325(EntityAttributes.ATTACK_DAMAGE);
      ItemStack itemStack = entity.method_5998(Hand.MAIN_HAND);
      DamageSource damageSource = (DamageSource)Optional.ofNullable(itemStack.getItem().getDamageSource(entity)).orElse(entity.method_48923().playerAttack(entity));
      int sharpnessLevel = EnchantUtil.getLevel(Enchantments.SHARPNESS, itemStack);
      f += 1.0F + 0.5F * (float)sharpnessLevel;
      if (entity.method_6059(StatusEffects.STRENGTH)) {
         int amp = entity.method_6112(StatusEffects.STRENGTH).getAmplifier();
         f += 3.0F * (float)(amp + 1);
      }

      if (entity.method_6059(StatusEffects.WEAKNESS)) {
         int amp = entity.method_6112(StatusEffects.WEAKNESS).getAmplifier();
         f -= 4.0F * (float)(amp + 1);
      }

      float h = entity.getAttackCooldownProgress(0.5F);
      f *= 0.2F + h * h * 0.8F;
      boolean critAttack = h > 0.9F && entity.method_18798().y < (double)0.0F && !entity.method_24828() && !entity.method_6101() && !entity.method_5799() && !entity.method_6059(StatusEffects.BLINDNESS) && !entity.method_5765() && !entity.method_5624();
      if (critAttack) {
         f *= 1.5F;
         world.method_43128(entity, entity.method_23317(), entity.method_23318(), entity.method_23321(), SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, entity.method_5634(), 1.0F, 1.0F);
         entity.addCritParticles(this);
      } else if (h > 0.9F) {
         world.method_43128(entity, entity.method_23317(), entity.method_23318(), entity.method_23321(), SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, entity.method_5634(), 1.0F, 1.0F);
      } else {
         world.method_43128(entity, entity.method_23317(), entity.method_23318(), entity.method_23321(), SoundEvents.ENTITY_PLAYER_ATTACK_WEAK, entity.method_5634(), 1.0F, 1.0F);
      }

      if (itemStack.isIn(ItemTags.SWORDS) && itemStack.hasEnchantments()) {
         entity.addEnchantedHitParticles(this);
      }

      this.damage(world, damageSource, f);
   }

   public void simulateExplosionFrom(ClientWorld world, Vec3d vec3d) {
      float damage = ExplosionTrace.getDamageToPos(world, vec3d, this.method_19538(), this.method_5829(), 12.0F, false, Collections.emptySet());
      float applied = ExplosionUtil.getAppliedDamageToEntity(this, damage);
      this.damage(world, this.method_48923().explosion((Explosion)null), applied);
   }

   protected void damage(ClientWorld world, DamageSource source, float amount) {
      if (source.isScaledWithDifficulty()) {
         amount = amount * 3.0F / 2.0F;
      }

      if (amount != 0.0F) {
         this.field_42108.setSpeed(1.5F);
         if ((float)this.field_6008 > 10.0F && !source.isIn(DamageTypeTags.BYPASSES_COOLDOWN)) {
            if (amount <= this.field_6253) {
               return;
            }

            this.applyDamage(source, amount - this.field_6253);
            this.field_6253 = amount;
         } else {
            this.field_6253 = amount;
            this.field_6008 = 15;
            this.applyDamage(source, amount);
            this.field_6235 = 10;
            this.field_6254 = 10;
            this.method_6013(source);
         }

         this.field_6276 = source;
         this.field_6226 = world.method_8510();
      }
   }

   public boolean method_5679(ServerWorld world, DamageSource source) {
      return false;
   }

   public void method_5750(double x, double y, double z) {
   }

   public void setAbsorptionHealth(float absorptionAmount) {
      super.method_6073(absorptionAmount);
      this.method_5841().set(PlayerEntity.ABSORPTION_AMOUNT, absorptionAmount);
   }

   public float method_6067() {
      return (Float)this.method_5841().get(PlayerEntity.ABSORPTION_AMOUNT);
   }

   private void applyDamage(DamageSource source, float amount) {
      if (!source.isIn(DamageTypeTags.BYPASSES_ARMOR)) {
         amount = DamageUtil.getDamageLeft(this, amount, source, (float)this.method_6096(), (float)this.method_45325(EntityAttributes.ARMOR_TOUGHNESS));
      }

      float var5;
      float f = var5 = this.method_6036(source, amount);
      amount = Math.max(var5 - this.method_6067(), 0.0F);
      this.setAbsorptionHealth(this.method_6067() - (f - amount));
      if (amount != 0.0F) {
         float health = this.method_6032() - amount;
         if (health <= 0.0F) {
            this.simulateTotemPop();
         } else {
            this.method_6033(health);
         }
      }
   }

   public void simulateGappleEat() {
      this.method_6092(new StatusEffectInstance(StatusEffects.REGENERATION, 400, 1));
      this.method_6092(new StatusEffectInstance(StatusEffects.RESISTANCE, 6000, 0));
      this.method_6092(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 6000, 0));
      this.method_6092(new StatusEffectInstance(StatusEffects.ABSORPTION, 2400, 3));
      this.setAbsorptionHealth(16.0F);
   }

   public void simulateTotemPop() {
      this.method_6033(1.0F);
      this.method_6012();
      this.method_6092(new StatusEffectInstance(StatusEffects.REGENERATION, 900, 1));
      this.method_6092(new StatusEffectInstance(StatusEffects.ABSORPTION, 100, 1));
      this.setAbsorptionHealth(8.0F);
      Managers.NETWORK.receivePacket(new EntityStatusS2CPacket(this, (byte)35));
   }
}
