package net.tidal.client.impl.event.network;

import lombok.Generated;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class AttackBlockEvent extends Event {
   private final BlockPos pos;
   private final Direction direction;

   public BlockState getState() {
      return MinecraftClient.getInstance().world.method_8320(this.pos);
   }

   @Generated
   public AttackBlockEvent(BlockPos pos, Direction direction) {
      this.pos = pos;
      this.direction = direction;
   }

   @Generated
   public BlockPos getPos() {
      return this.pos;
   }

   @Generated
   public Direction getDirection() {
      return this.direction;
   }
}
