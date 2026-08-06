package net.tidal.client.impl.module.movement;

import net.minecraft.entity.MovementType;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.network.PlayerMoveEvent;
import net.tidal.client.impl.module.impl.MovementModule;
import net.tidal.client.util.input.InputUtil;
import net.tidal.eventbus.annotation.EventListener;

public class LongJumpModule extends MovementModule {
   Config<Float> boostSpeed = (new NumberConfig.Builder("Boost")).setMin(0.1F).setMax(10.0F).setDefaultValue(4.0F).setDescription("The jump boost speed").build();
   private int strafe = 4;
   private double speed;
   private double distance;
   private static final float AIR_FRICTION = 159.077F;

   public LongJumpModule() {
      super("LongJump", "Jump further", GuiCategory.MOVEMENT);
   }

   @EventListener
   public void onTick(TickEvent.Post event) {
      if (!this.checkNull()) {
         double dx = mc.player.method_23317() - mc.player.field_6014;
         double dz = mc.player.method_23321() - mc.player.field_5969;
         this.distance = Math.sqrt(dx * dx + dz * dz);
      }

   }

   @EventListener(
      priority = -1001
   )
   public void onPlayerMove(PlayerMoveEvent event) {
      if (!this.checkNull() && event.getType() == MovementType.SELF) {
         if (!this.canApplySpeed()) {
            this.resetStrafe();
         } else {
            event.cancel();
            double moveY = event.getMovement().y;
            double speedEffect = (double)1.0F;
            double slowEffect = (double)1.0F;
            if (mc.player.method_6059(StatusEffects.SPEED)) {
               double amplifier = (double)mc.player.method_6112(StatusEffects.SPEED).getAmplifier();
               speedEffect = (double)1.0F + 0.2 * (amplifier + (double)1.0F);
            }

            if (mc.player.method_6059(StatusEffects.SLOWNESS)) {
               double amplifier = (double)mc.player.method_6112(StatusEffects.SLOWNESS).getAmplifier();
               slowEffect = (double)1.0F + 0.2 * (amplifier + (double)1.0F);
            }

            double base = (double)0.272F * speedEffect / slowEffect;
            if (this.strafe == 1) {
               this.speed = (double)(Float)this.boostSpeed.getValue() * base - (double)0.01F;
            } else if (this.strafe == 2) {
               if (mc.player.input.playerInput.jump() || !mc.player.method_24828()) {
                  return;
               }

               moveY = (double)0.4012313F;
               this.setMotionY(moveY);
               this.speed *= (double)2.149F;
            } else if (this.strafe == 3) {
               double moveSpeed = 0.76 * (this.distance - base);
               this.speed = this.distance - moveSpeed;
            } else {
               if ((!mc.world.method_8587(mc.player, mc.player.method_5829().offset((double)0.0F, mc.player.method_18798().method_10214(), (double)0.0F)) || mc.player.field_5992) && this.strafe > 0) {
                  this.strafe = 1;
               }

               this.speed = this.distance - this.distance / (double)159.077F;
            }

            this.speed = Math.max(this.speed, base);
            Vec2f motion = this.strafe((float)this.speed);
            double moveX = (double)motion.x;
            double moveZ = (double)motion.y;
            event.setMovement(new Vec3d(moveX, moveY, moveZ));
            ++this.strafe;
         }
      }
   }

   private boolean canApplySpeed() {
      return Managers.ANTICHEAT.hasPassedSinceSetback(100L) && InputUtil.isInputtingMovement() && !mc.player.method_31549().flying && mc.player.method_5854() == null && !mc.player.method_6128() && !mc.player.method_21754() && mc.player.field_6017 <= 2.0F && !mc.player.method_5771() && !mc.player.method_5799();
   }

   public void resetStrafe() {
      this.strafe = 4;
      this.speed = (double)0.0F;
      this.distance = (double)0.0F;
   }
}
