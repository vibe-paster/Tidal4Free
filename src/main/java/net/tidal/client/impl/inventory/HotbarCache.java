package net.tidal.client.impl.inventory;

import lombok.Generated;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;

public class HotbarCache {
   private final ItemStack[] hotbarItems;

   public HotbarCache(PlayerInventory playerInventory) {
      this(playerInventory, false);
   }

   public HotbarCache(PlayerInventory playerInventory, boolean copyStack) {
      this.hotbarItems = new ItemStack[PlayerInventory.getHotbarSize()];

      for(int i = 0; i < this.hotbarItems.length; ++i) {
         ItemStack stack = playerInventory.method_5438(i);
         this.hotbarItems[i] = copyStack ? stack.copy() : stack;
      }

   }

   public ItemStack getStack(int slot) {
      return this.hotbarItems[slot];
   }

   @Generated
   public ItemStack[] getHotbarItems() {
      return this.hotbarItems;
   }
}
