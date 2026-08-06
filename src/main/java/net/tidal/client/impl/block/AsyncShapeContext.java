package net.tidal.client.impl.block;

import lombok.Generated;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.fluid.FluidState;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.CollisionView;
import net.tidal.client.impl.world.LivingEntityState;

public class AsyncShapeContext implements ShapeContext {
   private final LivingEntityState entityState;

   public boolean method_16193() {
      return this.entityState.isDescending();
   }

   public boolean method_16192(VoxelShape shape, BlockPos pos, boolean defaultValue) {
      return this.entityState.getY() > (double)pos.method_10264() + shape.getMax(Axis.Y) - (double)1.0E-5F;
   }

   public boolean method_17785(Item item) {
      return this.entityState.getHeldItem().equals(item);
   }

   public boolean method_27866(FluidState stateAbove, FluidState state) {
      return false;
   }

   public VoxelShape method_62878(BlockState state, CollisionView world, BlockPos pos) {
      return state.method_26194(world, pos, this);
   }

   @Generated
   public AsyncShapeContext(LivingEntityState entityState) {
      this.entityState = entityState;
   }
}
