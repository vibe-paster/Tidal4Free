package net.tidal.client.impl.event.item.consume;

import lombok.Generated;
import net.minecraft.item.ItemStack;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class TeleportConsumeEvent extends Event {
   private final ItemStack stack;

   @Generated
   public TeleportConsumeEvent(ItemStack stack) {
      this.stack = stack;
   }

   @Generated
   public ItemStack getStack() {
      return this.stack;
   }
}
