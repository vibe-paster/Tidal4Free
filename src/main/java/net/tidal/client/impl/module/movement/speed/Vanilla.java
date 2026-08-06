package net.tidal.client.impl.module.movement.speed;

import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.impl.module.movement.SpeedModule;

public class Vanilla extends BaseSpeedFeature<SpeedModule> {
   public Vanilla() {
      super("Vanilla");
   }

   public Vec3d onMoveUpdate(SpeedModule module, Vec3d currentMove) {
      double moveX = currentMove.x;
      double moveY = currentMove.y;
      double moveZ = currentMove.z;
      Vec2f motion = module.strafe((Float)module.getSpeedConfig().getValue());
      moveX = (double)motion.x;
      moveZ = (double)motion.y;
      return new Vec3d(moveX, moveY, moveZ);
   }
}
