package net.tidal.client.impl.module.combat.util;

import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.function.BooleanBiFunction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.World;
import net.tidal.client.util.world.BlockUtil;

public final class PhaseUtil {
   public static List<BlockPos> intersectingBlocks(Box box) {
      World world = MinecraftClient.getInstance().world;
      VoxelShape entityShape = VoxelShapes.cuboid(box);
      int minX = MathHelper.floor(box.minX);
      int minY = MathHelper.floor(box.minY);
      int minZ = MathHelper.floor(box.minZ);
      int maxX = MathHelper.floor(box.maxX);
      int maxY = MathHelper.floor(box.maxY);
      int maxZ = MathHelper.floor(box.maxZ);
      List<BlockPos> out = new ArrayList();

      for(int x = minX; x <= maxX; ++x) {
         for(int y = minY; y <= maxY; ++y) {
            for(int z = minZ; z <= maxZ; ++z) {
               BlockPos pos = new BlockPos(x, y, z);
               VoxelShape collisionShape = world.method_8320(pos).method_26220(world, pos);
               if (!collisionShape.isEmpty() && VoxelShapes.matchesAnywhere(collisionShape.offset((double)x, (double)y, (double)z), entityShape, BooleanBiFunction.AND)) {
                  out.add(pos.toImmutable());
               }
            }
         }
      }

      return out;
   }

   public static boolean isInsideBedrock(Entity entity) {
      return getFeetBlocks(entity).stream().anyMatch(BlockUtil::isUnbreakable);
   }

   public static boolean isInsideBedrockWall(Entity entity) {
      return getWallBlocks(entity).stream().anyMatch(BlockUtil::isUnbreakable);
   }

   public static boolean isInsideBlock(Entity entity) {
      return !getFeetBlocks(entity).isEmpty();
   }

   public static boolean isFullyPhased(Entity entity) {
      Box box = entity.method_5829();
      Box shrunk = new Box(box.minX + 0.001, box.minY + 0.001, box.minZ + 0.001, box.maxX - 0.001, box.maxY - 0.001, box.maxZ - 0.001);
      return !intersectingBlocks(shrunk).isEmpty();
   }

   public static boolean isInsideWall(Entity entity) {
      return !getWallBlocks(entity).isEmpty();
   }

   public static List<BlockPos> getFeetBlocks(Entity entity) {
      Box box = entity.method_5829();
      Box feetBox = new Box(box.minX, box.minY, box.minZ, box.maxX, box.minY + 0.1, box.maxZ);
      return intersectingBlocks(feetBox);
   }

   public static List<BlockPos> getWallBlocks(Entity entity) {
      if (entity.isCrawling()) {
         return new ArrayList();
      } else {
         Box box = entity.method_5829();
         Box bodyBox = new Box(box.minX, box.minY + (double)1.0F, box.minZ, box.maxX, box.minY + 1.1, box.maxZ);
         return intersectingBlocks(bodyBox);
      }
   }

   public static boolean isInsideWeb(Entity entity) {
      return false;
   }

   @Generated
   private PhaseUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
