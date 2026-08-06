package net.tidal.client.util.math;

import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.tidal.client.impl.render.Interpolation;

public final class TrajectoryUtil {
   public static List<Vec3d> getPearlTrajectory(Entity entity, int ticks) {
      List<Vec3d> result = new ArrayList();
      Vec3d interp = Interpolation.getRenderPosition(entity, MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(true));
      result.add(interp);
      double x = interp.method_10216();
      double y = interp.method_10214();
      double z = interp.method_10215();
      Vec3d velocity = entity.getVelocity();
      double mX = velocity.method_10216();
      double mY = velocity.method_10214();
      double mZ = velocity.method_10215();
      double gravity = 0.03;
      float drag = 0.99F;

      while(ticks-- >= 0) {
         Vec3d last = new Vec3d(x, y, z);
         x += mX;
         y += mY;
         z += mZ;
         mX *= (double)drag;
         mY = mY * (double)drag - gravity;
         mZ *= (double)drag;
         Vec3d position = new Vec3d(x, y, z);
         RaycastContext context = new RaycastContext(last, position, ShapeType.OUTLINE, FluidHandling.NONE, entity);
         BlockHitResult ray = MinecraftClient.getInstance().world.method_17742(context);
         if (ray != null && ray.method_17783() == Type.BLOCK) {
            return result;
         }

         result.add(position);
      }

      return result;
   }

   @Generated
   private TrajectoryUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
