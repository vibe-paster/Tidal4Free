package net.tidal.client.impl.file;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import net.tidal.client.api.file.IOUtils;
import net.tidal.client.api.file.JsonConfigFile;
import net.tidal.client.api.macro.HoldKeybind;
import net.tidal.client.api.macro.Macro;
import net.tidal.client.api.macro.ModuleKeybind;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;

public class KeybindFile extends JsonConfigFile {
   public KeybindFile(Path directory) throws IOException {
      super(directory, "keybinds");
   }

   public void saveFile() throws IOException {
      JsonArray macroArray = new JsonArray();

      for(Macro macro : Managers.MACROS.getMacros()) {
         if (macro instanceof ModuleKeybind keybind) {
            macroArray.add(keybind.toJson());
         }
      }

      IOUtils.writeFile(this.getFilepath(), GSON.toJson(macroArray));
   }

   public void loadFile() throws IOException {
      Path filepath = this.getFilepath();
      if (Files.exists(filepath, new LinkOption[0])) {
         JsonArray object = (JsonArray)this.parseJson(IOUtils.readFile(filepath), JsonArray.class);
         if (object != null) {
            for(JsonElement element : object.getAsJsonArray()) {
               JsonObject jsonObject = element.getAsJsonObject();
               if (jsonObject.has("module") && jsonObject.has("keycode")) {
                  JsonElement moduleId = jsonObject.get("module");
                  JsonElement keycode = jsonObject.get("keycode");
                  Toggleable module = (Toggleable)Managers.MODULES.getModule(moduleId.getAsString());
                  if (module != null) {
                     int key = keycode.getAsInt();
                     ModuleKeybind keybind = (ModuleKeybind)(jsonObject.has("hold") && jsonObject.get("hold").getAsBoolean() ? new HoldKeybind(key, module) : new ModuleKeybind(key, module));
                     module.setKeybind(keybind);
                  }
               }
            }

         }
      }
   }
}
