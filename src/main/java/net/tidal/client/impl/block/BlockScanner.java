package net.tidal.client.impl.block;

import lombok.Generated;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;

public abstract class BlockScanner {
   private final BlockPos.Mutable mPos = new BlockPos.Mutable();

   public void scan(ClientWorld world, BlockPos center) {
      for(int dx = -this.getRadius(); dx <= this.getRadius(); ++dx) {
         for(int dy = -this.getRadius(); dy <= this.getRadius(); ++dy) {
            for(int dz = -this.getRadius(); dz <= this.getRadius(); ++dz) {
               this.mPos.set(center.method_10263() + dx, center.method_10264() + dy, center.method_10260() + dz);
               this.visit(world, this.mPos, world.method_8320(this.mPos));
            }
         }
      }

   }

   protected abstract void visit(ClientWorld var1, BlockPos var2, BlockState var3);

   protected abstract int getRadius();
}
