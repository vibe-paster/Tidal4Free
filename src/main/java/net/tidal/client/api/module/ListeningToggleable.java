package net.tidal.client.api.module;

import net.tidal.eventbus.EventBus;

public class ListeningToggleable extends Toggleable {
   public ListeningToggleable(String name, String description, GuiCategory category) {
      super(name, description, category);
      EventBus.INSTANCE.subscribe(this);
   }

   public ListeningToggleable(String name, String[] nameAliases, String description, GuiCategory category) {
      super(name, nameAliases, description, category);
      EventBus.INSTANCE.subscribe(this);
   }

   public void enable() {
      this.enabled.setValue(true);
      EventBus.INSTANCE.dispatch(new ModuleToggleEvent(this, true));
      this.onEnable();
   }

   public void disable() {
      this.onDisable();
      this.enabled.setValue(false);
      EventBus.INSTANCE.dispatch(new ModuleToggleEvent(this, false));
   }

   public boolean checkNull() {
      return super.checkNull() || !this.isEnabled();
   }
}
