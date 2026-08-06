package net.tidal.client.impl.event.entity.player;

import lombok.Generated;
import net.minecraft.item.ItemStack;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class InsertStackEvent extends Event {
   private final int slot;
   private final ItemStack stack;

   @Generated
   public InsertStackEvent(int slot, ItemStack stack) {
      this.slot = slot;
      this.stack = stack;
   }

   @Generated
   public int getSlot() {
      return this.slot;
   }

   @Generated
   public ItemStack getStack() {
      return this.stack;
   }
}
