package net.tidal.client.impl.module.combat.util;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import lombok.Generated;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.tidal.client.impl.rotation.Rotation;

public final class PearlExtrapolation {
   public static final EntityDimensions PEARL_DIMENSIONS = EntityDimensions.changing(0.25F, 0.25F);

   public static CopyOnWriteArrayList<Entity> extrapolateCollisions(Entity thrower, Rotation pearlRotation, int ticks) {
      World world = thrower.getWorld();
      CopyOnWriteArrayList<Entity> results = new CopyOnWriteArrayList();
      Set<Integer> seen = new HashSet();
      Vec3d throwPos = new Vec3d(thrower.getX(), thrower.getEyeY() - 0.1, thrower.getZ());
      double yr = Math.toRadians((double)pearlRotation.getYaw());
      double pr = Math.toRadians((double)pearlRotation.getPitch());
      double cp = Math.cos(pr);
      Vec3d dir = (new Vec3d(-Math.sin(yr) * cp, -Math.sin(pr), Math.cos(yr) * cp)).normalize();
      Vec3d vel = dir.multiply((double)EnderPearlItem.POWER).add(thrower.getVelocity());
      Vec3d prev = throwPos;
      double r = (double)Math.max(PEARL_DIMENSIONS.width(), PEARL_DIMENSIONS.height()) * (double)0.5F + 0.1;

      for(int i = 0; i < ticks; ++i) {
         Vec3d next = prev.add(vel);
         RaycastContext context = new RaycastContext(prev, next, ShapeType.COLLIDER, FluidHandling.ANY, thrower);
         HitResult blockHit = world.method_17742(context);
         double blockDist = blockHit.getType() == Type.BLOCK ? prev.squaredDistanceTo(blockHit.getPos()) : Double.POSITIVE_INFINITY;
         Box seg = (new Box(prev, next)).expand(r);

         for(Entity e : world.method_8333(thrower, seg, (en) -> en instanceof LivingEntity && en.isAlive() && !en.isSpectator() && en != thrower)) {
            if (!e.method_5829().contains(prev)) {
               Optional<Vec3d> ip = e.method_5829().expand((double)e.getTargetingMargin()).raycast(prev, next);
               if (ip.isPresent()) {
                  double d = prev.squaredDistanceTo((Vec3d)ip.get());
                  if (d <= blockDist && seen.add(e.method_5628())) {
                     results.add(e);
                  }
               }
            }
         }

         if (blockDist != Double.POSITIVE_INFINITY) {
            break;
         }

         prev = next;
         vel = vel.multiply(0.99);
         vel = vel.add((double)0.0F, -0.03, (double)0.0F);
      }

      return results;
   }

   @Generated
   private PearlExtrapolation() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
