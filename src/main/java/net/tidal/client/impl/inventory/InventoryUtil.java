package net.tidal.client.impl.inventory;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.ingame.ShulkerBoxScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.tidal.client.impl.module.client.InventoryModule;

public final class InventoryUtil {
   public static final int INVALID_SLOT = -1;
   public static final int OFFHAND_SLOT = 45;

   public static boolean isInInventoryScreen() {
      return MinecraftClient.getInstance().currentScreen instanceof GenericContainerScreen || MinecraftClient.getInstance().currentScreen instanceof ShulkerBoxScreen || MinecraftClient.getInstance().currentScreen instanceof InventoryScreen;
   }

   public static ItemSlot getItemSlot(Function<ItemStack, Boolean> stackFilter) {
      return getItemSlot(stackFilter, InventoryModule.INSTANCE.getSilentSwapType());
   }

   public static ItemSlot getItemSlot(Function<ItemStack, Boolean> stackFilter, SilentSwapType type) {
      PlayerInventory inv = MinecraftClient.getInstance().player.method_31548();
      ItemStack itemStack = null;
      int bestSlot = -1;
      int bestScore = -1;

      for(int i = 0; i < 36; ++i) {
         ItemStack stack = inv.method_5438(i);
         if (!stack.isEmpty() && (Boolean)stackFilter.apply(stack)) {
            int rank = getMaterialRank(stack);
            if (rank > bestScore) {
               bestScore = rank;
               if (type == SilentSwapType.INVENTORY || i < PlayerInventory.getHotbarSize()) {
                  bestSlot = i;
                  itemStack = stack;
               }
            }
         }
      }

      return new ItemSlot(bestSlot, itemStack);
   }

   public static ItemSlot getItem(Item item) {
      return getItem(item, InventoryModule.INSTANCE.getSilentSwapType());
   }

   public static ItemSlot getItem(Item item, SilentSwapType type) {
      return type == SilentSwapType.INVENTORY ? getInventorySlot(item) : getHotbarItem(item);
   }

   public static int getItemSlot(Item item) {
      return getItemSlot(item, InventoryModule.INSTANCE.getSilentSwapType());
   }

   public static int getItemSlot(Item item, SilentSwapType type) {
      return type == SilentSwapType.INVENTORY ? getInventorySlot(item).getSlot() : getHotbarItem(item).getSlot();
   }

   public static ItemSlot getInventorySlot(Item item) {
      PlayerInventory inventory = MinecraftClient.getInstance().player.method_31548();

      for(int i = 0; i < 36; ++i) {
         ItemStack stack = inventory.method_5438(i);
         if (stack.getItem().equals(item)) {
            return new ItemSlot(i, stack);
         }
      }

      return new ItemSlot(-1, ItemStack.EMPTY);
   }

   public static ItemSlot getHotbarItem(Predicate<ItemStack> predicate) {
      for(int i = 0; i < PlayerInventory.getHotbarSize(); ++i) {
         ItemStack stack = MinecraftClient.getInstance().player.method_31548().method_5438(i);
         if (predicate.test(stack)) {
            return new ItemSlot(i, stack);
         }
      }

      return new ItemSlot(-1, ItemStack.EMPTY);
   }

   public static ItemSlot getHotbarItem(Item item) {
      for(int i = 0; i < PlayerInventory.getHotbarSize(); ++i) {
         ItemStack stack = MinecraftClient.getInstance().player.method_31548().method_5438(i);
         if (stack.getItem().equals(item)) {
            return new ItemSlot(i, stack);
         }
      }

      return new ItemSlot(-1, ItemStack.EMPTY);
   }

   public static int find(Predicate<ItemStack> tester) {
      for(int i = 0; i < 45; ++i) {
         ItemStack stack = MinecraftClient.getInstance().player.method_31548().method_5438(i);
         if (tester.test(stack)) {
            return i;
         }
      }

      return -1;
   }

   public static int getItemCount(Item item) {
      int count = 0;
      PlayerInventory inventory = MinecraftClient.getInstance().player.method_31548();

      for(int i = 0; i < 36; ++i) {
         ItemStack stack = inventory.method_5438(i);
         if (stack.getItem().equals(item)) {
            count += stack.getCount();
         }
      }

      ItemStack offhand = inventory.method_5438(40);
      if (offhand.getItem().equals(item)) {
         count += offhand.getCount();
      }

      return count;
   }

   public static int getPacketSlotIndex(ScreenHandler handler, int slot) {
      if (handler instanceof PlayerScreenHandler) {
         if (slot == 40) {
            return 45;
         } else if (slot > 100) {
            return 108 - slot;
         } else {
            return slot < PlayerInventory.getHotbarSize() ? slot + 36 : slot;
         }
      } else {
         List<Slot> slots = handler.slots;

         for(int id = 0; id < slots.size(); ++id) {
            Slot s = (Slot)slots.get(id);
            if (s.getIndex() == slot) {
               return id;
            }
         }

         return slot;
      }
   }

   private static int getMaterialRank(ItemStack stack) {
      String key = stack.getItem().getTranslationKey();
      if (key.contains("netherite")) {
         return 600;
      } else if (key.contains("diamond")) {
         return 500;
      } else if (key.contains("iron")) {
         return 400;
      } else if (key.contains("gold")) {
         return 300;
      } else if (key.contains("stone")) {
         return 200;
      } else {
         return key.contains("wood") ? 100 : 0;
      }
   }

   @Generated
   private InventoryUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
