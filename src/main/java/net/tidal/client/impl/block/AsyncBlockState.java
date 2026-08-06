package net.tidal.client.impl.block;

import lombok.Generated;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.fluid.FluidState;

public class AsyncBlockState {
   private final BlockState blockState;
   private final FluidState fluidState;
   private final BlockEntity blockEntity;

   public static AsyncBlockState getDefaultState() {
      BlockState state = Blocks.AIR.getDefaultState();
      return new AsyncBlockState(state, state.method_26227(), (BlockEntity)null);
   }

   @Generated
   public AsyncBlockState(BlockState blockState, FluidState fluidState, BlockEntity blockEntity) {
      this.blockState = blockState;
      this.fluidState = fluidState;
      this.blockEntity = blockEntity;
   }

   @Generated
   public BlockState getBlockState() {
      return this.blockState;
   }

   @Generated
   public FluidState getFluidState() {
      return this.fluidState;
   }

   @Generated
   public BlockEntity getBlockEntity() {
      return this.blockEntity;
   }
}
