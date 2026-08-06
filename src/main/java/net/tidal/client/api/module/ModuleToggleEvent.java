package net.tidal.client.api.module;

import lombok.Generated;
import net.tidal.eventbus.Event;

public class ModuleToggleEvent extends Event {
   private final Toggleable module;
   private final boolean enabled;

   @Generated
   public ModuleToggleEvent(Toggleable module, boolean enabled) {
      this.module = module;
      this.enabled = enabled;
   }

   @Generated
   public Toggleable getModule() {
      return this.module;
   }

   @Generated
   public boolean isEnabled() {
      return this.enabled;
   }
}
