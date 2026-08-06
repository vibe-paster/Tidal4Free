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
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.social.SocialManager;

public class SocialsFile extends JsonConfigFile {
   public SocialsFile(Path directory) throws IOException {
      super(directory, "socials");
   }

   public void saveFile() throws IOException {
      JsonObject object = new JsonObject();

      for(Map.Entry<String, SocialManager.SocialType> entry : Managers.SOCIAL.getSocials().entrySet()) {
         object.addProperty((String)entry.getKey(), ((SocialManager.SocialType)entry.getValue()).name());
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
               String typeName = ((JsonElement)entry.getValue()).getAsString();

               try {
                  SocialManager.SocialType socialType = SocialManager.SocialType.valueOf(typeName);
                  Managers.SOCIAL.addSocial(name, socialType);
               } catch (IllegalArgumentException var8) {
               }
            }

         }
      }
   }
}
