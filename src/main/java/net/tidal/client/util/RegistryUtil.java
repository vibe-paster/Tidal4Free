package net.tidal.client.util;

import lombok.Generated;
import net.minecraft.registry.BuiltinRegistries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;

public final class RegistryUtil {
   private static final RegistryWrapper.WrapperLookup lookup = BuiltinRegistries.createWrapperLookup();

   public static <T> RegistryEntry<T> getEntry(RegistryKey<T> key, RegistryKey<? extends Registry<T>> keys) {
      return (RegistryEntry)lookup.getOrThrow(keys).method_46746(key).orElse((Object)null);
   }

   @Generated
   private RegistryUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
