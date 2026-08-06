package net.tidal.client.impl.module.misc;

import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;

public class SpammerModule extends Toggleable {
   public SpammerModule() {
      super("Spammer", "Spams in chat", GuiCategory.MISCELLANEOUS);
   }
}
