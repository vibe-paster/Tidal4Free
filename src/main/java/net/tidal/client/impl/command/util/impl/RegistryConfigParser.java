package net.tidal.client.impl.command.util.impl;

import java.util.Collection;
import net.minecraft.util.Identifier;
import net.tidal.client.api.config.RegistryConfig;
import net.tidal.client.impl.command.util.IConfigParser;

public class RegistryConfigParser<T> implements IConfigParser<Collection<T>, RegistryConfig<T>> {
   public boolean parseString(RegistryConfig<T> config, String string) {
      String action = string;
      if (string.equalsIgnoreCase("clear")) {
         config.clear();
         return true;
      } else {
         String value = "";
         if (string.contains(" ")) {
            String[] split = string.split(" ");
            action = split[0];
            value = split[1];
         }

         if (value.isEmpty()) {
            return false;
         } else {
            T element = (T)config.getRegistry().get(Identifier.tryParse(value));
            if (element == null) {
               return false;
            } else if (action.equalsIgnoreCase("add")) {
               config.add(element);
               return true;
            } else if (action.equalsIgnoreCase("remove")) {
               config.remove(element);
               return true;
            } else {
               return false;
            }
         }
      }
   }
}
