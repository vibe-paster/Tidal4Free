package net.tidal.client.impl.command.util.impl;

import net.tidal.client.api.config.StringConfig;
import net.tidal.client.impl.command.util.IConfigParser;

public class StringConfigParser implements IConfigParser<String, StringConfig> {
   public boolean parseString(StringConfig config, String string) {
      config.setValue(string);
      return true;
   }
}
