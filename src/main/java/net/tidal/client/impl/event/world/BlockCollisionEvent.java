package net.tidal.client.impl.event.world;

import lombok.Generated;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class BlockCollisionEvent extends Event {
   private VoxelShape collisionShape;
   private final BlockState state;
   private final BlockPos blockPos;

   @Generated
   public BlockCollisionEvent(VoxelShape collisionShape, BlockState state, BlockPos blockPos) {
      this.collisionShape = collisionShape;
      this.state = state;
      this.blockPos = blockPos;
   }

   @Generated
   public VoxelShape getCollisionShape() {
      return this.collisionShape;
   }

   @Generated
   public BlockState getState() {
      return this.state;
   }

   @Generated
   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   @Generated
   public void setCollisionShape(VoxelShape collisionShape) {
      this.collisionShape = collisionShape;
   }
}
