package net.tidal.client.impl.command.util.impl;

import net.tidal.client.api.config.MacroConfig;
import net.tidal.client.api.macro.Macro;
import net.tidal.client.impl.command.util.IConfigParser;
import net.tidal.client.util.Keyboard;

public class MacroConfigParser implements IConfigParser<Macro, MacroConfig> {
   public boolean parseString(MacroConfig config, String string) {
      int key = Keyboard.getKeyCode(string);
      Macro macro = (Macro)config.getValue();
      macro.setKeycode(key);
      return true;
   }
}
