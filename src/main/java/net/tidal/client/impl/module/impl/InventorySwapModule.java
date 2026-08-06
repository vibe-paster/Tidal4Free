package net.tidal.client.impl.module.impl;

import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.inventory.InventoryUtil;

public class InventorySwapModule extends Toggleable {
   public InventorySwapModule(String name, String description, GuiCategory category) {
      super(name, description, category);
   }

   public InventorySwapModule(String name, String[] nameAliases, String description, GuiCategory category) {
      super(name, nameAliases, description, category);
   }

   protected int swapItemWithSlot(Item item, int slot, boolean altSwap) {
      PlayerInventory playerInventory = mc.player.method_31548();
      ScreenHandler handler = mc.player.field_7498;

      for(int i = 0; i < 36; ++i) {
         ItemStack stack = playerInventory.method_5438(i);
         if (stack.getItem().equals(item)) {
            int slot1 = InventoryUtil.getPacketSlotIndex(handler, slot);
            if (altSwap) {
               Managers.INVENTORY.swap(i, slot1);
            } else {
               Managers.INVENTORY.clickSwap(i, slot1, item);
            }

            return i;
         }
      }

      return -1;
   }

   protected boolean canSwapInventory() {
      return mc.currentScreen == null || mc.currentScreen instanceof InventoryScreen || mc.currentScreen instanceof ChatScreen;
   }
}
