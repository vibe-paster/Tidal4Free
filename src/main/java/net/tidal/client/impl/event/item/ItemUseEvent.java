package net.tidal.client.impl.event.item;

import lombok.Generated;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

public class ItemUseEvent extends Event {
   private final Item item;

   @Generated
   public ItemUseEvent(Item item) {
      this.item = item;
   }

   @Generated
   public Item getItem() {
      return this.item;
   }

   @Cancelable
   public static class Block extends Event {
      private ItemStack itemStack;

      @Generated
      public ItemStack getItemStack() {
         return this.itemStack;
      }

      @Generated
      public void setItemStack(ItemStack itemStack) {
         this.itemStack = itemStack;
      }
   }
}
