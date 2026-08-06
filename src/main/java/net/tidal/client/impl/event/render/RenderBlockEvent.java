package net.tidal.client.impl.event.render;

import lombok.Generated;
import net.minecraft.block.BlockState;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class RenderBlockEvent extends Event {
   private final BlockState state;

   @Generated
   public BlockState getState() {
      return this.state;
   }

   @Generated
   public RenderBlockEvent(BlockState state) {
      this.state = state;
   }
}
