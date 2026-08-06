package net.tidal.client.impl.module.movement.speed;

import lombok.Generated;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.GenericFeature;
import net.tidal.client.impl.module.impl.MovementModule;
import net.tidal.client.impl.module.world.TimerModule;

public abstract class BaseSpeedFeature<M extends MovementModule> extends GenericFeature {
   protected double speed;
   protected double distance;

   public BaseSpeedFeature(String name) {
      super(name);
   }

   public abstract Vec3d onMoveUpdate(M var1, Vec3d var2);

   public void reset() {
      this.speed = (double)0.0F;
      this.distance = (double)0.0F;
      TimerModule.INSTANCE.setTimerTicks(1.0F);
   }

   public void onDistanceTraveled() {
      double dx = mc.player.method_23317() - mc.player.field_6014;
      double dz = mc.player.method_23321() - mc.player.field_5969;
      this.distance = Math.sqrt(dx * dx + dz * dz);
   }

   protected double getSpeedModifier() {
      double speedEffect = (double)1.0F;
      if (mc.player.method_6059(StatusEffects.SPEED)) {
         double amplifier = (double)mc.player.method_6112(StatusEffects.SPEED).getAmplifier();
         speedEffect = (double)1.0F + 0.2 * (amplifier + (double)1.0F);
      }

      return speedEffect;
   }

   protected double getSlownessModifier() {
      double slowEffect = (double)1.0F;
      if (mc.player.method_6059(StatusEffects.SLOWNESS)) {
         double amplifier = (double)mc.player.method_6112(StatusEffects.SLOWNESS).getAmplifier();
         slowEffect = (double)1.0F + 0.2 * (amplifier + (double)1.0F);
      }

      return slowEffect;
   }

   protected double getBaseSpeed(double speedEffect, double slowEffect) {
      return (double)0.2873F * speedEffect / slowEffect;
   }

   protected double getBaseSpeed() {
      return this.getBaseSpeed(this.getSpeedModifier(), this.getSlownessModifier());
   }

   protected float getJumpModifier() {
      float jumpEffect = 0.0F;
      if (mc.player.method_6059(StatusEffects.JUMP_BOOST)) {
         jumpEffect += (float)(mc.player.method_6112(StatusEffects.JUMP_BOOST).getAmplifier() + 1) * 0.1F;
      }

      return jumpEffect;
   }

   @Generated
   public double getSpeed() {
      return this.speed;
   }

   @Generated
   public double getDistance() {
      return this.distance;
   }
}
