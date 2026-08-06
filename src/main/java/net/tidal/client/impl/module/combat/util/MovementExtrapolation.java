package net.tidal.client.impl.module.combat.util;

import java.util.function.Function;
import lombok.Generated;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.CollisionView;

public final class MovementExtrapolation {
   public static Vec3d extrapolatePosition(CollisionView collisionView, Function<Box, Iterable<VoxelShape>> blockCollisionFunction, Vec3d velocity, Box box, int ticks) {
      return extrapolatePosition(collisionView, blockCollisionFunction, velocity, box, ticks, true);
   }

   public static Vec3d extrapolatePosition(CollisionView collisionView, Function<Box, Iterable<VoxelShape>> blockCollisionFunction, Vec3d velocity, Box box, int ticks, boolean simulateY) {
      if (!simulateY) {
         velocity = velocity.multiply((double)1.0F, (double)0.0F, (double)1.0F);
      }

      for(int i = 0; i < ticks; ++i) {
         velocity = velocity.add((double)0.0F, -0.08, (double)0.0F).multiply(0.98, 0.98, 0.98);
         double dx = velocity.x;
         double dy = velocity.y;
         double dz = velocity.z;
         Iterable<VoxelShape> collisionsX = (Iterable)blockCollisionFunction.apply(getCollisionBox(box, Axis.X, dx));
         double collideX = dx == (double)0.0F ? (double)0.0F : VoxelShapes.calculateMaxOffset(Axis.X, box, collisionsX, dx);
         box = box.offset(collideX, (double)0.0F, (double)0.0F);
         if (Math.abs(dx - collideX) > 1.0E-7) {
            velocity = new Vec3d((double)0.0F, velocity.y, velocity.z);
         }

         Iterable<VoxelShape> collisionsY = (Iterable)blockCollisionFunction.apply(getCollisionBox(box, Axis.Y, dy));
         double collideY = dy == (double)0.0F ? (double)0.0F : VoxelShapes.calculateMaxOffset(Axis.Y, box, collisionsY, dy);
         box = box.offset((double)0.0F, collideY, (double)0.0F);
         boolean onGround = dy < (double)0.0F && Math.abs(dy - collideY) > 1.0E-7;
         if (Math.abs(dy - collideY) > 1.0E-7) {
            velocity = new Vec3d(velocity.x, (double)0.0F, velocity.z);
         }

         Iterable<VoxelShape> collisionsZ = (Iterable)blockCollisionFunction.apply(getCollisionBox(box, Axis.Z, dz));
         double collideZ = dz == (double)0.0F ? (double)0.0F : VoxelShapes.calculateMaxOffset(Axis.Z, box, collisionsZ, dz);
         box = box.offset((double)0.0F, (double)0.0F, collideZ);
         if (Math.abs(dz - collideZ) > 1.0E-7) {
            velocity = new Vec3d(velocity.x, velocity.y, (double)0.0F);
         }

         if (onGround) {
            double friction = 0.91;

            try {
               BlockPos below = BlockPos.ofFloored((box.minX + box.maxX) * (double)0.5F, box.minY - 0.500001, (box.minZ + box.maxZ) * (double)0.5F);
               friction *= (double)collisionView.method_8320(below).method_26204().getVelocityMultiplier();
            } catch (Throwable var26) {
            }

            velocity = new Vec3d(velocity.x * friction, velocity.y, velocity.z * friction);
         }
      }

      double cx = (box.minX + box.maxX) * (double)0.5F;
      double cz = (box.minZ + box.maxZ) * (double)0.5F;
      return new Vec3d(cx, box.minY, cz);
   }

   private static Box getCollisionBox(Box box, Direction.Axis axis, double target) {
      return box.stretch(axis == Axis.X ? target : (double)0.0F, axis == Axis.Y ? target : (double)0.0F, axis == Axis.Z ? target : (double)0.0F).expand(1.0E-7);
   }

   @Generated
   private MovementExtrapolation() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
