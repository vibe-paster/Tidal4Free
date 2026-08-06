package net.tidal.client.impl.command.util.impl;

import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.impl.command.util.IConfigParser;

public class EnumConfigParser<E extends Enum<E>> implements IConfigParser<E, EnumConfig<E>> {
   public boolean parseString(EnumConfig<E> config, String string) {
      E value = Enum.valueOf(((Enum)config.getValue()).getDeclaringClass(), string.toUpperCase());
      config.setValue(value);
      return true;
   }
}
