package net.tidal.client.api.file;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.util.Identifier;
import net.minecraft.util.InvalidIdentifierException;
import net.tidal.client.Tidal;
import net.tidal.client.api.config.ColorConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.ConfigContainer;
import net.tidal.client.api.config.ConfigGroup;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.config.RegistryConfig;
import net.tidal.client.api.config.SoundListConfig;

public class ConfigContainerFile extends JsonConfigFile {
   private final ConfigContainer container;

   public ConfigContainerFile(Path directory, ConfigContainer container) throws IOException {
      super(directory, container.getName().toLowerCase());
      this.container = container;
   }

   public void saveFile() throws IOException {
      JsonObject jsonObject = this.container.toJson();
      IOUtils.writeFile(this.getFilepath(), GSON.toJson(jsonObject));
   }

   public void loadFile() throws IOException {
      Path filepath = this.getFilepath();
      if (Files.exists(filepath, new LinkOption[0])) {
         JsonObject jsonObject = (JsonObject)this.parseJson(IOUtils.readFile(filepath), JsonObject.class);
         if (jsonObject != null && jsonObject.has("configs")) {
            JsonElement element = jsonObject.get("configs");

            for(JsonElement element1 : element.getAsJsonArray()) {
               JsonObject configObj = element1.getAsJsonObject();
               if (configObj.has("id") && configObj.has("value")) {
                  JsonElement id = configObj.get("id");
                  Config<?> config = this.container.getConfig(id.getAsString());
                  if (config != null && !(config instanceof ConfigGroup)) {
                     JsonElement value = configObj.get("value");
                     if (value != null) {
                        this.updateConfigFromJson(config, value);
                     }
                  }
               }
            }

         }
      }
   }

   private void updateConfigFromJson(Config<?> config, JsonElement value) {
      try {
         if (config.getValue() instanceof Boolean) {
            config.setValue(value.getAsBoolean());
         } else if (config.getValue() instanceof Enum) {
            config.setValue(Enum.valueOf(((Enum)config.getValue()).getDeclaringClass(), value.getAsString()));
         } else if (config.getValue() instanceof Float) {
            ((NumberConfig)config).setValue(value.getAsFloat());
         } else if (config.getValue() instanceof Double) {
            ((NumberConfig)config).setValue(value.getAsDouble());
         } else if (config.getValue() instanceof Integer) {
            ((NumberConfig)config).setValue(value.getAsInt());
         } else if (config.getValue() instanceof String) {
            config.setValue(value.getAsString());
         } else if (config.getValue() instanceof Color) {
            ColorConfig colorConfig = (ColorConfig)config;
            String str = value.getAsString();
            if (str.contains("-")) {
               String[] split = str.split("-");
               if (split[0] != null) {
                  Color color = new Color((int)Long.parseLong(split[0], 16), true);
                  colorConfig.setValue(color);
               }

               if (split[1] != null) {
                  boolean global = Boolean.parseBoolean(split[1]);
                  colorConfig.setGlobal(global);
               }
            } else if (str.equalsIgnoreCase("global")) {
               colorConfig.setGlobal(true);
            } else {
               Color color = new Color((int)Long.parseLong(str, 16), true);
               colorConfig.setValue(color);
            }
         } else if (config instanceof SoundListConfig) {
            SoundListConfig soundListConfig = (SoundListConfig)config;
            Set<String> entries = new HashSet();

            for(JsonElement element : value.getAsJsonArray()) {
               entries.add(element.getAsString());
            }

            soundListConfig.setValue(entries);
         } else if (config.getValue() instanceof Collection) {
            Set<Object> entries = new HashSet();

            for(JsonElement element : value.getAsJsonArray()) {
               Identifier id = Identifier.of(element.getAsString());
               Object entry = ((RegistryConfig)config).getRegistry().get(id);
               entries.add(entry);
            }

            config.setValue(entries);
         }
      } catch (InvalidIdentifierException | IllegalArgumentException e) {
         Tidal.info("Failed to load config: " + config.getName());
         ((RuntimeException)e).printStackTrace();
      }

   }
}
