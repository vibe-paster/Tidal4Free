package net.tidal.client.impl.module.movement.speed;

import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.impl.module.movement.SpeedModule;
import net.tidal.client.impl.module.world.TimerModule;
import net.tidal.client.util.math.MathUtil;

public class StrafeNCP extends Strafe {
   protected static final SpeedModule SPEED_MODULE;
   private int strictTicks;

   public StrafeNCP() {
      super("StrafeStrict");
   }

   public Vec3d onMoveUpdate(SpeedModule module, Vec3d currentMove) {
      double moveX = currentMove.x;
      double moveY = currentMove.y;
      double moveZ = currentMove.z;
      if ((Boolean)module.getUseTimerConfig().getValue()) {
         TimerModule.INSTANCE.setTimerTicks(1.0888F);
      }

      if ((Boolean)module.getFastConfig().getValue() && MathUtil.round(mc.player.method_23318() - (double)((int)mc.player.method_23318()), 3) == MathUtil.round(0.138, 3)) {
         module.addMotionY(-0.08);
         moveY -= 0.09316090325960147;
      }

      double speedEffect = this.getSpeedModifier();
      double slowEffect = this.getSlownessModifier();
      double base = this.getBaseSpeed(speedEffect, slowEffect);
      if (this.strafe == 1) {
         this.speed = (double)((Boolean)module.getFastConfig().getValue() ? 1.38F : 1.35F) * base - (double)0.01F;
      } else if (this.strafe == 2) {
         if (mc.player.input.playerInput.jump() || !mc.player.method_24828()) {
            return currentMove;
         }

         float jumpEffect = this.getJumpModifier();
         float jump = 0.39999995F + jumpEffect;
         moveY = (double)jump;
         module.setMotionY((double)jump);
         this.speed *= 2.149;
      } else if (this.strafe == 3) {
         double moveSpeed = 0.66 * (this.distance - base);
         this.speed = this.distance - moveSpeed;
      } else {
         if ((!mc.world.method_8587(mc.player, mc.player.method_5829().offset((double)0.0F, mc.player.method_18798().method_10214(), (double)0.0F)) || mc.player.field_5992) && this.strafe > 0) {
            this.strafe = 1;
         }

         this.speed = this.distance - this.distance / (double)159.077F;
      }

      ++this.strictTicks;
      this.speed = Math.max(this.speed, base);
      double baseMax = 0.465 * speedEffect / slowEffect;
      double baseMin = 0.44 * speedEffect / slowEffect;
      this.speed = Math.min(this.speed, this.strictTicks > 25 ? baseMax : baseMin);
      if (this.strictTicks > 50) {
         this.strictTicks = 0;
      }

      Vec2f motion = module.strafe((float)this.speed);
      moveX = (double)motion.x;
      moveZ = (double)motion.y;
      ++this.strafe;
      return new Vec3d(moveX, moveY, moveZ);
   }

   public void reset() {
      super.reset();
      this.strictTicks = 0;
   }

   static {
      SPEED_MODULE = SpeedModule.INSTANCE;
   }
}
