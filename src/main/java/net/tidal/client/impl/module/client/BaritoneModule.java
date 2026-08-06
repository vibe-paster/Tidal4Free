package net.tidal.client.impl.module.client;

import net.tidal.client.api.module.Concurrent;
import net.tidal.client.api.module.GuiCategory;

public class BaritoneModule extends Concurrent {
   public BaritoneModule() {
      super("Baritone", "Manage Baritone settings", GuiCategory.CLIENT);
   }
}
