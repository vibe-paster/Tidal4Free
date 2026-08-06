package net.tidal.client.impl.block;

import com.google.common.collect.AbstractIterator;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.util.CuboidBlockIterator;
import net.minecraft.util.function.BooleanBiFunction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.border.WorldBorder;
import net.tidal.client.impl.world.LivingEntityState;
import org.jetbrains.annotations.Nullable;

public abstract class AsyncCollisionScanner extends AsyncBlockView implements AsyncCollisionView {
   private final WorldBorder border = new WorldBorder();

   public Iterable<VoxelShape> getBlockCollisions(LivingEntityState entity, Box box) {
      return () -> new AsyncCollisionIterator(new AsyncShapeContext(entity), box);
   }

   public List<VoxelShape> method_20743(Entity var1, Box var2) {
      return new ArrayList();
   }

   public WorldBorder method_8621() {
      return this.border;
   }

   public @Nullable BlockView method_22338(int var1, int var2) {
      return this;
   }

   public VoxelShape getCollisionShape(ShapeContext context, BlockState state, BlockPos pos) {
      return state.method_26194(this, pos, context);
   }

   public class AsyncCollisionIterator extends AbstractIterator<VoxelShape> {
      private final Box box;
      private final ShapeContext context;
      private final CuboidBlockIterator blockIterator;
      private final BlockPos.Mutable pos;
      private final VoxelShape boxShape;

      public AsyncCollisionIterator(ShapeContext context, Box box) {
         this.context = context;
         this.pos = new BlockPos.Mutable();
         this.boxShape = VoxelShapes.cuboid(box);
         this.box = box;
         int i = MathHelper.floor(box.minX - 1.0E-7) - 1;
         int j = MathHelper.floor(box.maxX + 1.0E-7) + 1;
         int k = MathHelper.floor(box.minY - 1.0E-7) - 1;
         int l = MathHelper.floor(box.maxY + 1.0E-7) + 1;
         int m = MathHelper.floor(box.minZ - 1.0E-7) - 1;
         int n = MathHelper.floor(box.maxZ + 1.0E-7) + 1;
         this.blockIterator = new CuboidBlockIterator(i, k, m, j, l, n);
      }

      protected VoxelShape computeNext() {
         while(true) {
            if (this.blockIterator.step()) {
               int i = this.blockIterator.getX();
               int j = this.blockIterator.getY();
               int k = this.blockIterator.getZ();
               int l = this.blockIterator.getEdgeCoordinatesCount();
               if (l == 3) {
                  continue;
               }

               this.pos.set(i, j, k);
               BlockState blockState = AsyncCollisionScanner.this.method_8320(this.pos);
               VoxelShape voxelShape = AsyncCollisionScanner.this.getCollisionShape(this.context, blockState, this.pos);
               if (voxelShape == VoxelShapes.fullCube()) {
                  if (!this.box.intersects((double)i, (double)j, (double)k, (double)i + (double)1.0F, (double)j + (double)1.0F, (double)k + (double)1.0F)) {
                     continue;
                  }

                  return voxelShape.offset((double)i, (double)j, (double)k);
               }

               VoxelShape voxelShape2 = voxelShape.offset((double)i, (double)j, (double)k);
               if (voxelShape2.isEmpty() || !VoxelShapes.matchesAnywhere(voxelShape2, this.boxShape, BooleanBiFunction.AND)) {
                  continue;
               }

               return voxelShape2;
            }

            return (VoxelShape)this.endOfData();
         }
      }
   }
}
