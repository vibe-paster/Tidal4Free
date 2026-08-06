package net.tidal.client.impl.command.util.impl;

import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.impl.command.util.IConfigParser;

public class BooleanConfigParser implements IConfigParser<Boolean, BooleanConfig> {
   public boolean parseString(BooleanConfig config, String string) {
      if (string.equalsIgnoreCase("true")) {
         config.setValue(true);
         return true;
      } else if (string.equalsIgnoreCase("false")) {
         config.setValue(false);
         return true;
      } else if (string.equalsIgnoreCase("toggle")) {
         config.setValue(!config.getValue());
         return true;
      } else {
         return false;
      }
   }
}
