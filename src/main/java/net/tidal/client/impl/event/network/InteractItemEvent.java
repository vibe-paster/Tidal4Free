package net.tidal.client.impl.event.network;

import lombok.Generated;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.tidal.eventbus.Event;

public class InteractItemEvent extends Event {
   private final ItemStack itemStack;

   public Item getItem() {
      return this.itemStack.getItem();
   }

   @Generated
   public InteractItemEvent(ItemStack itemStack) {
      this.itemStack = itemStack;
   }

   @Generated
   public ItemStack getItemStack() {
      return this.itemStack;
   }

   public static class Pre extends InteractItemEvent {
      public Pre(ItemStack item) {
         super(item);
      }
   }

   public static class Post extends InteractItemEvent {
      public Post(ItemStack item) {
         super(item);
      }
   }
}
