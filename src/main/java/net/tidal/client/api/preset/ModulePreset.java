package net.tidal.client.api.preset;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.List;
import net.tidal.client.api.module.Module;
import net.tidal.client.api.module.Toggleable;

public class ModulePreset<T extends Module> extends AbstractPreset<T> {
   public ModulePreset(String name, List<T> modules) throws IOException {
      super(name, modules);
   }

   protected void apply(T module, JsonObject object) {
      if (module instanceof Toggleable toggleable) {
         object.addProperty("toggled", toggleable.isEnabled());
      }

   }

   protected void load(T module, JsonObject object) {
      if (module instanceof Toggleable toggleable) {
         if (object.has("toggled")) {
            boolean enabled = object.get("toggled").getAsBoolean();
            if (enabled != toggleable.isEnabled()) {
               toggleable.toggle();
            }
         }
      }

   }
}
