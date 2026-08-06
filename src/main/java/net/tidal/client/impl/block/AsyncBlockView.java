package net.tidal.client.impl.block;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public abstract class AsyncBlockView implements BlockView {
   protected final ConcurrentMap<BlockPos, AsyncBlockState> blockStates = new ConcurrentHashMap();

   public BlockState method_8320(BlockPos blockPos) {
      return ((AsyncBlockState)this.blockStates.getOrDefault(blockPos, AsyncBlockState.getDefaultState())).getBlockState();
   }

   public FluidState method_8316(BlockPos pos) {
      return ((AsyncBlockState)this.blockStates.getOrDefault(pos, AsyncBlockState.getDefaultState())).getFluidState();
   }

   public BlockEntity method_8321(BlockPos pos) {
      return ((AsyncBlockState)this.blockStates.getOrDefault(pos, AsyncBlockState.getDefaultState())).getBlockEntity();
   }
}
