package net.tidal.client.impl.event.entity;

import lombok.Generated;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.Vec3d;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class SlowMovementEvent extends Event {
   private final BlockState blockState;
   private Vec3d multiplier;

   @Generated
   public BlockState getBlockState() {
      return this.blockState;
   }

   @Generated
   public Vec3d getMultiplier() {
      return this.multiplier;
   }

   @Generated
   public void setMultiplier(Vec3d multiplier) {
      this.multiplier = multiplier;
   }

   @Generated
   public SlowMovementEvent(BlockState blockState) {
      this.blockState = blockState;
   }

   @Cancelable
   public static class Block extends Event {
      private final net.minecraft.block.Block block;

      @Generated
      public Block(net.minecraft.block.Block block) {
         this.block = block;
      }

      @Generated
      public net.minecraft.block.Block getBlock() {
         return this.block;
      }
   }
}
