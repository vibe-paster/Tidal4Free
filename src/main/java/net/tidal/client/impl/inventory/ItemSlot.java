package net.tidal.client.impl.inventory;

import lombok.Generated;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ItemSlot {
   private final int slot;
   private final ItemStack itemStack;

   public ItemSlot(PlayerInventory inventory, int slot) {
      this.slot = slot;
      if (slot == -1) {
         this.itemStack = ItemStack.EMPTY;
      } else {
         this.itemStack = inventory.method_5438(slot);
      }
   }

   public Item getItem() {
      return this.itemStack.getItem();
   }

   @Generated
   public ItemSlot(int slot, ItemStack itemStack) {
      this.slot = slot;
      this.itemStack = itemStack;
   }

   @Generated
   public int getSlot() {
      return this.slot;
   }

   @Generated
   public ItemStack getItemStack() {
      return this.itemStack;
   }
}
