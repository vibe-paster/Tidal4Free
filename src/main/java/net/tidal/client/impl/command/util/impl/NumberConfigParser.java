package net.tidal.client.impl.command.util.impl;

import java.math.BigDecimal;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.impl.command.util.IConfigParser;

public class NumberConfigParser<N extends Number> implements IConfigParser<N, NumberConfig<N>> {
   public boolean parseString(NumberConfig<N> config, String string) {
      N converted = this.convert(config, new BigDecimal(string));
      config.setValue(converted);
      return true;
   }

   public N convert(NumberConfig<N> config, Number number) {
      Class<? extends Number> type = ((Number)config.getValue()).getClass();
      if (type == Integer.class) {
         return (N)number.intValue();
      } else if (type == Float.class) {
         return (N)number.floatValue();
      } else if (type == Double.class) {
         return (N)number.doubleValue();
      } else {
         throw new IllegalArgumentException("Unsupported number type: " + String.valueOf(type));
      }
   }
}
