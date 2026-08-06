package net.tidal.client.api.macro;

import com.google.gson.JsonObject;
import net.tidal.client.api.module.Toggleable;

public class HoldKeybind extends ModuleKeybind {
   public HoldKeybind(int keycode, Toggleable module) {
      super(keycode, module);
   }

   public void execute(String command) {
      if (!this.module.isEnabled()) {
         this.module.enable();
      }

   }

   public void onKeyRelease() {
      if (this.module.isEnabled()) {
         this.module.disable();
      }

   }

   public JsonObject toJson() {
      JsonObject jsonObject = super.toJson();
      jsonObject.addProperty("hold", true);
      return jsonObject;
   }
}
