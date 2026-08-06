package net.tidal.client.impl.file;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.tidal.client.api.file.IOUtils;
import net.tidal.client.api.file.JsonConfigFile;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.combat.PvpKit;

public class PvpKitFile extends JsonConfigFile {
   public PvpKitFile(Path directory) throws IOException {
      super(directory, "pvp_kits");
   }

   public void saveFile() throws IOException {
      JsonArray kitsArray = new JsonArray();

      for(PvpKit pvpKit : Managers.KIT.getKits()) {
         kitsArray.add(pvpKit.toJson());
      }

      IOUtils.writeFile(this.getFilepath(), GSON.toJson(kitsArray));
   }

   public void loadFile() throws IOException {
      Path filepath = this.getFilepath();
      if (Files.exists(filepath, new LinkOption[0])) {
         JsonArray object = (JsonArray)this.parseJson(IOUtils.readFile(filepath), JsonArray.class);
         if (object != null) {
            for(JsonElement element : object) {
               JsonObject kitObject = element.getAsJsonObject();
               String name = kitObject.get("name").getAsString();
               JsonArray itemsArray = kitObject.getAsJsonArray("items");
               List<Item> items = new ArrayList();

               for(JsonElement itemElement : itemsArray) {
                  String itemId = itemElement.getAsString();
                  Identifier identifier = Identifier.tryParse(itemId);
                  Item item = (Item)Registries.ITEM.method_63535(identifier);
                  items.add(item);
               }

               PvpKit kit = new PvpKit(name, items);
               Managers.KIT.saveKit(name, kit);
            }

         }
      }
   }
}
