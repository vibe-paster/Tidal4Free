package net.tidal.client.impl.file;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import net.tidal.client.api.file.IOUtils;
import net.tidal.client.api.file.JsonConfigFile;
import net.tidal.client.api.module.Module;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;

public class ToggleStateFile extends JsonConfigFile {
   public ToggleStateFile(Path directory) throws IOException {
      super(directory, "toggled");
   }

   public void saveFile() throws IOException {
      JsonArray moduleArray = new JsonArray();

      for(Module module : Managers.MODULES.getAllModules()) {
         if (module instanceof Toggleable toggleable) {
            if (toggleable.isEnabled()) {
               moduleArray.add(toggleable.getId());
            }
         }
      }

      IOUtils.writeFile(this.getFilepath(), GSON.toJson(moduleArray));
   }

   public void loadFile() throws IOException {
      Path filepath = this.getFilepath();
      if (Files.exists(filepath, new LinkOption[0])) {
         JsonArray object = (JsonArray)this.parseJson(IOUtils.readFile(filepath), JsonArray.class);
         if (object != null) {
            for(JsonElement element : object.getAsJsonArray()) {
               String id = element.getAsString();
               Toggleable module = (Toggleable)Managers.MODULES.getModule(id);
               if (module != null) {
                  module.enable();
               }
            }

         }
      }
   }
}
