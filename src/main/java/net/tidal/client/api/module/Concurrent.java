package net.tidal.client.api.module;

import net.tidal.eventbus.EventBus;

public class Concurrent extends Module {
   public Concurrent(String name, String description, GuiCategory category) {
      super(name, description, category);
      EventBus.INSTANCE.subscribe(this);
   }

   public Concurrent(String name, String[] nameAliases, String description, GuiCategory category) {
      super(name, nameAliases, description, category);
      EventBus.INSTANCE.subscribe(this);
   }
}
