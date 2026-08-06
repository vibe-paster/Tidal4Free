package net.tidal.client.api.config;

import com.google.gson.JsonObject;
import net.tidal.client.api.macro.Macro;
import net.tidal.client.impl.Managers;

public class MacroConfig extends Config<Macro> {
   public MacroConfig(String name, String description) {
      super(name, description);
   }

   public JsonObject toJson() {
      return null;
   }

   public void setValue(Macro macro) {
      Managers.MACROS.unregister((Macro)this.getValue());
      super.setValue(macro);
      Managers.MACROS.register(macro);
   }

   public static class Builder extends ConfigBuilder<Macro> {
      public Builder(String name) {
         super(name);
      }

      public ConfigBuilder<Macro> setDefaultValue(Macro value) {
         super.setDefaultValue(value);
         Managers.MACROS.register(value);
         return this;
      }
   }
}
