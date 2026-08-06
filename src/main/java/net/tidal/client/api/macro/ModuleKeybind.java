package net.tidal.client.api.macro;

import com.google.gson.JsonObject;
import lombok.Generated;
import net.tidal.client.api.module.Toggleable;

public class ModuleKeybind extends Macro {
   protected final Toggleable module;

   public ModuleKeybind(int keycode, Toggleable module) {
      super(module.getId(), keycode, (String)null);
      this.module = module;
   }

   public void execute(String command) {
      this.module.toggle();
   }

   public JsonObject toJson() {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("module", this.getModule().getId());
      jsonObject.addProperty("keycode", this.getKeycode());
      return jsonObject;
   }

   @Generated
   public Toggleable getModule() {
      return this.module;
   }
}
