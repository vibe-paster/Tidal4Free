package net.tidal.client.util.item;

import lombok.Generated;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public final class ItemUtil {
   public static boolean isSameItem(ItemStack stack1, ItemStack stack2) {
      return stack1.getItem().equals(stack2.getItem()) && stack1.getName().equals(stack2.getName());
   }

   public static boolean isTool(Item item) {
      return item.getTranslationKey().contains("shovel") || item.getTranslationKey().contains("axe") || item.getTranslationKey().contains("pickaxe");
   }

   public static boolean isSword(Item item) {
      return item.getTranslationKey().contains("sword");
   }

   public static float getStackPercent(ItemStack stack) {
      return (float)getDurability(stack) / (float)stack.getMaxDamage();
   }

   public static int getDurability(ItemStack stack) {
      return stack.getMaxDamage() - stack.getDamage();
   }

   @Generated
   private ItemUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
