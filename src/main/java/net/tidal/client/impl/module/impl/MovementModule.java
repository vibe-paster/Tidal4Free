package net.tidal.client.impl.module.impl;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;

public class MovementModule extends Toggleable {
   public MovementModule(String name, String description, GuiCategory category) {
      super(name, description, category);
   }

   public MovementModule(String name, String[] nameAliases, String description, GuiCategory category) {
      super(name, nameAliases, description, category);
   }

   public double getMotionX() {
      return mc.player.method_18798().x;
   }

   public double getMotionY() {
      return mc.player.method_18798().y;
   }

   public double getMotionZ() {
      return mc.player.method_18798().z;
   }

   public void setMotionY(double y) {
      mc.player.method_18800(this.getMotionX(), y, this.getMotionZ());
   }

   public void addMotionY(double y) {
      mc.player.method_18799(mc.player.method_18798().add((double)0.0F, y, (double)0.0F));
   }

   public void setMotionXZ(double x, double z) {
      mc.player.method_18800(x, this.getMotionY(), z);
   }

   public Vec2f strafe(float speed) {
      float forward = mc.player.input.getMovementInput().y;
      float strafe = mc.player.input.getMovementInput().x;
      float tickDelta = mc.getRenderTickCounter().getTickDelta(true);
      float yaw = Managers.ROTATION.hasClientRotation() ? Managers.ROTATION.getClientRotation().getYaw() : mc.player.field_5982 + (mc.player.method_36454() - mc.player.field_5982) * tickDelta;
      if (forward == 0.0F && strafe == 0.0F) {
         return Vec2f.ZERO;
      } else {
         if (forward != 0.0F) {
            if ((double)strafe > (double)0.0F) {
               yaw += (double)forward > (double)0.0F ? -45.0F : 45.0F;
            } else if ((double)strafe < (double)0.0F) {
               yaw += (double)forward > (double)0.0F ? 45.0F : -45.0F;
            }

            strafe = 0.0F;
            if ((double)forward > (double)0.0F) {
               forward = 1.0F;
            } else if ((double)forward < (double)0.0F) {
               forward = -1.0F;
            }
         }

         float cos = (float)Math.cos(Math.toRadians((double)yaw));
         float sin = (float)(-Math.sin(Math.toRadians((double)yaw)));
         return new Vec2f(forward * speed * sin + strafe * speed * cos, forward * speed * cos - strafe * speed * sin);
      }
   }

   protected double getAcceleratedSpeed(double baseSpeed, double maxSpeed, double accelMaxTime, long accelTime) {
      if (maxSpeed >= baseSpeed) {
         return baseSpeed;
      } else {
         double v8 = MathHelper.clamp((double)(System.currentTimeMillis() - accelTime) / (accelMaxTime * (double)1000.0F), (double)0.0F, (double)1.0F);
         double v10 = maxSpeed + (baseSpeed - maxSpeed) * v8;
         return Math.min(v10, baseSpeed);
      }
   }
}
