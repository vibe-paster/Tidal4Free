package net.tidal.client.util.item;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Set;
import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;

public final class EnchantUtil {
   public static RegistryEntry<Enchantment> getEntry(RegistryKey<Enchantment> key) {
      RegistryWrapper.WrapperLookup mcLookup = MinecraftClient.getInstance().world.method_30349();
      return (RegistryEntry)mcLookup.getOrThrow(RegistryKeys.ENCHANTMENT).method_46746(key).orElse((Object)null);
   }

   public static int getLevel(RegistryKey<Enchantment> key, ItemStack stack) {
      RegistryEntry<Enchantment> entry = getEntry(key);
      return EnchantmentHelper.getLevel(entry, stack);
   }

   public static boolean isEnchantsObfuscated(ItemStack itemStack) {
      Set<Object2IntMap.Entry<RegistryEntry<Enchantment>>> enchants = EnchantmentHelper.getEnchantments(itemStack).getEnchantmentEntries();
      if (enchants.size() > 1) {
         return false;
      } else {
         for(Object2IntMap.Entry<RegistryEntry<Enchantment>> e : enchants) {
            RegistryEntry<Enchantment> enchantment = (RegistryEntry)e.getKey();
            int lvl = e.getIntValue();
            if (lvl == 0 && enchantment.getKey().isPresent() && enchantment.getKey().get() == Enchantments.PROTECTION) {
               return true;
            }
         }

         return false;
      }
   }

   @Generated
   private EnchantUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
