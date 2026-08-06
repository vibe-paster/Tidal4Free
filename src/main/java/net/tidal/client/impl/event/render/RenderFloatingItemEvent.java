package net.tidal.client.impl.event.render;

import lombok.Generated;
import net.minecraft.item.ItemStack;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class RenderFloatingItemEvent extends Event {
   private final ItemStack stack;

   @Generated
   public RenderFloatingItemEvent(ItemStack stack) {
      this.stack = stack;
   }

   @Generated
   public ItemStack getStack() {
      return this.stack;
   }
}
