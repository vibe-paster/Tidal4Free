package net.tidal.client.impl.module.movement.speed;

import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.impl.module.movement.SpeedModule;
import net.tidal.client.impl.module.world.TimerModule;

public class Strafe extends BaseSpeedFeature<SpeedModule> {
   protected static final float AIR_FRICTION = 159.077F;
   protected int strafe = 4;

   public Strafe() {
      super("Strafe");
   }

   public Strafe(String name) {
      super(name);
   }

   public Vec3d onMoveUpdate(SpeedModule module, Vec3d currentMove) {
      double moveX = currentMove.x;
      double moveY = currentMove.y;
      double moveZ = currentMove.z;
      if ((Boolean)module.getUseTimerConfig().getValue()) {
         TimerModule.INSTANCE.setTimerTicks(1.0888F);
      }

      double speedEffect = this.getSpeedModifier();
      double slowEffect = this.getSlownessModifier();
      double base = this.getBaseSpeed(speedEffect, slowEffect);
      if (this.strafe == 1) {
         this.speed = (double)1.35F * base - (double)0.01F;
      } else if (this.strafe == 2) {
         if (mc.player.input.playerInput.jump() || !mc.player.method_24828()) {
            return currentMove;
         }

         float jumpEffect = this.getJumpModifier();
         float jump = 0.42F + jumpEffect;
         moveY = (double)jump;
         module.setMotionY(moveY);
         this.speed *= 1.535;
      } else if (this.strafe == 3) {
         double moveSpeed = (double)0.66F * (this.distance - base);
         this.speed = this.distance - moveSpeed;
      } else {
         if ((!mc.world.method_8587(mc.player, mc.player.method_5829().offset((double)0.0F, mc.player.method_18798().method_10214(), (double)0.0F)) || mc.player.field_5992) && this.strafe > 0) {
            this.strafe = mc.player.field_6250 == 0.0F && mc.player.field_6212 == 0.0F ? 0 : 1;
         }

         this.speed = this.distance - this.distance / (double)159.077F;
      }

      this.speed = Math.max(this.speed, base);
      Vec2f motion = module.strafe((float)this.speed);
      moveX = (double)motion.x;
      moveZ = (double)motion.y;
      ++this.strafe;
      return new Vec3d(moveX, moveY, moveZ);
   }

   public void reset() {
      super.reset();
      this.strafe = 4;
   }
}
