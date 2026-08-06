package net.tidal.client.impl.event.entity;

import lombok.Generated;
import net.minecraft.block.Block;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class ClimbEvent extends Event {
   private final Block block;

   @Generated
   public ClimbEvent(Block block) {
      this.block = block;
   }

   @Generated
   public Block getBlock() {
      return this.block;
   }
}
