package net.tidal.client.impl.world.explosion;

import java.util.Collections;
import java.util.Set;
import java.util.function.BiFunction;
import lombok.Generated;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.tidal.client.util.world.RaytraceContext;

public final class ExplosionTrace {
   public static float getDamageToPos(BlockView blockView, Vec3d source, Vec3d pos, Box box, float power, boolean ignoreTerrain) {
      return getDamageToPos(blockView, source, pos, box, power, ignoreTerrain, Collections.emptySet());
   }

   public static float getDamageToPos(BlockView blockView, Vec3d source, Vec3d pos, Box box, float power, boolean ignoreTerrain, Set<BlockPos> ignoreBlocks) {
      double d = Math.sqrt(pos.squaredDistanceTo(source));
      RaycastFactory raycastFactory = getRaycastFactory(blockView, ignoreTerrain, ignoreBlocks);
      double ab = (double)getExposure(source, box, raycastFactory);
      double w = d / (double)power;
      double ac = ((double)1.0F - w) * ab;
      return (float)((int)((ac * ac + ac) / (double)2.0F * (double)7.0F * (double)12.0F + (double)1.0F));
   }

   private static float getExposure(Vec3d source, Box box, RaycastFactory raycastFactory) {
      double xDiff = box.maxX - box.minX;
      double yDiff = box.maxY - box.minY;
      double zDiff = box.maxZ - box.minZ;
      double xStep = (double)1.0F / (xDiff * (double)2.0F + (double)1.0F);
      double yStep = (double)1.0F / (yDiff * (double)2.0F + (double)1.0F);
      double zStep = (double)1.0F / (zDiff * (double)2.0F + (double)1.0F);
      if (xStep > (double)0.0F && yStep > (double)0.0F && zStep > (double)0.0F) {
         int misses = 0;
         int hits = 0;
         double xOffset = ((double)1.0F - Math.floor((double)1.0F / xStep) * xStep) * (double)0.5F;
         double zOffset = ((double)1.0F - Math.floor((double)1.0F / zStep) * zStep) * (double)0.5F;
         xStep *= xDiff;
         yStep *= yDiff;
         zStep *= zDiff;
         double startX = box.minX + xOffset;
         double startY = box.minY;
         double startZ = box.minZ + zOffset;
         double endX = box.maxX + xOffset;
         double endY = box.maxY;
         double endZ = box.maxZ + zOffset;

         for(double x = startX; x <= endX; x += xStep) {
            for(double y = startY; y <= endY; y += yStep) {
               for(double z = startZ; z <= endZ; z += zStep) {
                  Vec3d position = new Vec3d(x, y, z);
                  if (raycast(new RaytraceContext(position, source), raycastFactory) == null) {
                     ++misses;
                  }

                  ++hits;
               }
            }
         }

         return (float)misses / (float)hits;
      } else {
         return 0.0F;
      }
   }

   private static RaycastFactory getRaycastFactory(BlockView blockView, boolean ignoreTerrain, Set<BlockPos> ignoreBlocks) {
      return (context, blockPos) -> {
         if (ignoreBlocks.contains(blockPos)) {
            return null;
         } else {
            BlockState blockState = blockView.getBlockState(blockPos);
            Block block = blockState.method_26204();
            if (ignoreTerrain && block.getBlastResistance() < 600.0F) {
               return null;
            } else {
               VoxelShape voxelShape = blockState.method_26220(blockView, blockPos);
               return voxelShape.raycast(context.start(), context.end(), blockPos);
            }
         }
      };
   }

   private static BlockHitResult raycast(RaytraceContext context, RaycastFactory raycastFactory) {
      return (BlockHitResult)BlockView.raycast(context.start(), context.end(), context, raycastFactory, (ctx) -> null);
   }

   @Generated
   private ExplosionTrace() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   @FunctionalInterface
   public interface RaycastFactory extends BiFunction<RaytraceContext, BlockPos, BlockHitResult> {
   }
}
