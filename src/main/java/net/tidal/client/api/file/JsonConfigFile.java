package net.tidal.client.api.file;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import lombok.Generated;

public abstract class JsonConfigFile {
   protected static final Gson GSON = (new GsonBuilder()).setLenient().setPrettyPrinting().create();
   private final Path filepath;

   public JsonConfigFile(Path directory, String filepath) throws IOException {
      this.filepath = directory.resolve(String.format("%s.cfg", filepath).toLowerCase());
      if (!Files.exists(this.filepath, new LinkOption[0])) {
         Files.createFile(this.filepath);
      }

   }

   protected <T> T parseJson(String json, Class<T> type) {
      try {
         return (T)GSON.fromJson(json, type);
      } catch (JsonSyntaxException e) {
         e.printStackTrace();
         return null;
      }
   }

   public abstract void saveFile() throws IOException;

   public abstract void loadFile() throws IOException;

   @Generated
   public Path getFilepath() {
      return this.filepath;
   }
}
