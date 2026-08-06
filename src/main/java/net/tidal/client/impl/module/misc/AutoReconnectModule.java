package net.tidal.client.impl.module.misc;

import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;

public class AutoReconnectModule extends Toggleable {
   public static AutoReconnectModule INSTANCE;

   public AutoReconnectModule() {
      super("AutoReconnect", "Reconnects automatically after disconnect", GuiCategory.MISCELLANEOUS);
      INSTANCE = this;
   }
}
