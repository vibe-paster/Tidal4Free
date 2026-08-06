package net.tidal.client.impl.command.util.impl;

import java.awt.Color;
import net.tidal.client.api.config.ColorConfig;
import net.tidal.client.impl.command.util.IConfigParser;

public class ColorConfigParser implements IConfigParser<Color, ColorConfig> {
   public boolean parseString(ColorConfig config, String string) {
      String hex = Integer.toHexString(config.getRGB());
      config.setValue(new Color((int)Long.parseLong(hex, 16), true));
      return true;
   }
}
