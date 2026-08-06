package net.tidal.client.impl.block;

import java.util.Map;
import lombok.Generated;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;

public abstract class AsyncBlockScanner extends AsyncCollisionScanner {
   private final BlockPos.Mutable mPos = new BlockPos.Mutable();
   private int height;
   private int bottomY;

   public void createCube(ClientWorld world, BlockPos center) {
      this.blockStates.clear();
      int radius = this.getRadius();
      this.height = center.method_10264() + radius;
      this.bottomY = center.method_10264() - radius;

      for(int dx = -radius; dx <= radius; ++dx) {
         for(int dy = -radius; dy <= radius; ++dy) {
            for(int dz = -radius; dz <= radius; ++dz) {
               this.mPos.set(center.method_10263() + dx, center.method_10264() + dy, center.method_10260() + dz);
               BlockPos key = this.mPos.method_10062();
               AsyncBlockState blockState = new AsyncBlockState(world.method_8320(key), world.method_8316(key), world.method_8321(key));
               this.blockStates.put(key, blockState);
            }
         }
      }

   }

   public void createSphere(ClientWorld world, BlockPos center) {
      this.blockStates.clear();
      int r = this.getRadius();
      int r2 = r * r;
      this.height = center.method_10264() + r;
      this.bottomY = center.method_10264() - r;

      for(int dx = -r; dx <= r; ++dx) {
         int dx2 = dx * dx;

         for(int dy = -r; dy <= r; ++dy) {
            int dxy2 = dx2 + dy * dy;

            for(int dz = -r; dz <= r; ++dz) {
               if (dxy2 + dz * dz <= r2) {
                  this.mPos.set(center.method_10263() + dx, center.method_10264() + dy, center.method_10260() + dz);
                  BlockPos key = this.mPos.method_10062();
                  AsyncBlockState blockState = new AsyncBlockState(world.method_8320(key), world.method_8316(key), world.method_8321(key));
                  this.blockStates.put(key, blockState);
               }
            }
         }
      }

   }

   public void scanBlocks() {
      for(Map.Entry<BlockPos, AsyncBlockState> entry : this.blockStates.entrySet()) {
         this.visit((BlockPos)entry.getKey(), (AsyncBlockState)entry.getValue());
      }

   }

   public int method_31605() {
      return this.height;
   }

   public int method_31607() {
      return this.bottomY;
   }

   protected abstract void visit(BlockPos var1, AsyncBlockState var2);

   protected abstract int getRadius();
}
