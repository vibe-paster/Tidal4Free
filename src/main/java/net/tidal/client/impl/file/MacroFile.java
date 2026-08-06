package net.tidal.client.impl.file;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Map;
import net.tidal.client.api.file.IOUtils;
import net.tidal.client.api.file.JsonConfigFile;
import net.tidal.client.api.macro.Macro;
import net.tidal.client.api.macro.ModuleKeybind;
import net.tidal.client.impl.Managers;

public class MacroFile extends JsonConfigFile {
   public MacroFile(Path directory) throws IOException {
      super(directory, "macros");
   }

   public void saveFile() throws IOException {
      JsonObject object = new JsonObject();

      for(Macro macro : Managers.MACROS.getMacros()) {
         if (!(macro instanceof ModuleKeybind)) {
            object.add(macro.getName(), macro.toJson());
         }
      }

      IOUtils.writeFile(this.getFilepath(), GSON.toJson(object));
   }

   public void loadFile() throws IOException {
      Path filepath = this.getFilepath();
      if (Files.exists(filepath, new LinkOption[0])) {
         JsonObject object = (JsonObject)this.parseJson(IOUtils.readFile(filepath), JsonObject.class);
         if (object != null) {
            for(Map.Entry<String, JsonElement> entry : object.entrySet()) {
               String name = (String)entry.getKey();
               JsonObject mObject = ((JsonElement)entry.getValue()).getAsJsonObject();
               int keyCode = mObject.get("keycode").getAsInt();
               String cmd = mObject.get("command").getAsString();
               Macro macro = new Macro(name, keyCode, cmd);
               Managers.MACROS.register(macro);
            }

         }
      }
   }
}
