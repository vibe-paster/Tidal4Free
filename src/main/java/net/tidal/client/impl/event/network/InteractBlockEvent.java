package net.tidal.client.impl.event.network;

import lombok.Generated;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class InteractBlockEvent extends Event {
   private final BlockPos pos;
   private final Hand hand;

   @Generated
   public InteractBlockEvent(BlockPos pos, Hand hand) {
      this.pos = pos;
      this.hand = hand;
   }

   @Generated
   public BlockPos getPos() {
      return this.pos;
   }

   @Generated
   public Hand getHand() {
      return this.hand;
   }
}
