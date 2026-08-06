package net.tidal.client.api.preset;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.List;
import net.tidal.client.Tidal;
import net.tidal.client.api.config.ColorConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.ConfigContainer;
import net.tidal.client.api.config.ConfigGroup;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.file.IOUtils;
import net.tidal.client.api.file.JsonConfigFile;
import net.tidal.loader.Loader;

public abstract class AbstractPreset<T extends ConfigContainer> extends JsonConfigFile {
   protected final List<T> containers;

   public AbstractPreset(String name, List<T> containers) throws IOException {
      super(Tidal.CONFIG.getConfigsDirectory(), name);
      this.containers = containers;
   }

   public void saveFile() throws IOException {
      JsonArray array = new JsonArray();

      for(T container : this.containers) {
         JsonObject object = container.toJson();
         JsonArray configs = new JsonArray();
         this.apply(container, object);

         for(Config<?> config : ((ConfigContainer)container).getConfigs()) {
            if (!(config instanceof ConfigGroup) && !config.getName().equalsIgnoreCase("Keybind")) {
               configs.add(config.toJson());
            }
         }

         object.add("configs", configs);
         array.add(object);
      }

      IOUtils.writeFile(this.getFilepath(), GSON.toJson(array));
   }

   public void loadFile() throws IOException {
      Path path = this.getFilepath();
      if (Files.exists(path, new LinkOption[0])) {
         JsonArray array = (JsonArray)this.parseJson(IOUtils.readFile(path), JsonArray.class);
         if (array != null) {
            for(JsonElement element : array) {
               JsonObject object = element.getAsJsonObject();
               String id = object.get("id").getAsString();
               T container = (T)(this.containers.stream().filter((c) -> id.equalsIgnoreCase(c.getId())).findFirst().orElse((Object)null));
               if (container != null) {
                  this.load(container, object);

                  for(JsonElement configElement : object.getAsJsonArray("configs")) {
                     JsonObject configJson = configElement.getAsJsonObject();
                     String configId = configJson.get("id").getAsString();
                     Config<?> config = (Config)container.getConfigs().stream().filter((c) -> configId.equalsIgnoreCase(c.getId())).findFirst().orElse((Object)null);
                     if (config != null) {
                        try {
                           this.updateConfigFromJson(config, configJson.get("value"));
                        } catch (Exception e) {
                           Loader.error(String.format("Failed to set value for Config: %s", config.getName()), e);
                        }
                     }
                  }
               }
            }

         }
      }
   }

   protected abstract void apply(T var1, JsonObject var2);

   protected abstract void load(T var1, JsonObject var2);

   protected void updateConfigFromJson(Config<?> config, JsonElement value) {
      if (config.getValue() instanceof Boolean) {
         config.setValue(value.getAsBoolean());
      } else if (config.getValue() instanceof Enum) {
         try {
            config.setValue(Enum.valueOf(((Enum)config.getValue()).getDeclaringClass(), value.getAsString()));
         } catch (IllegalArgumentException ignored) {
            ignored.printStackTrace();
         }
      } else if (config.getValue() instanceof Float) {
         ((NumberConfig)config).setValue(value.getAsFloat());
      } else if (config.getValue() instanceof Double) {
         ((NumberConfig)config).setValue(value.getAsDouble());
      } else if (config.getValue() instanceof Integer) {
         ((NumberConfig)config).setValue(value.getAsInt());
      } else if (config.getValue() instanceof String) {
         config.setValue(value.getAsString());
      } else if (config.getValue() instanceof Color) {
         String raw = value.getAsString();
         int split = raw.indexOf(45);
         String hex = split == -1 ? raw : raw.substring(0, split);
         config.setValue(new Color((int)Long.parseLong(hex, 16), true));
         if (split != -1 && config instanceof ColorConfig) {
            ColorConfig colorConfigImpl = (ColorConfig)config;
            colorConfigImpl.setGlobal(Boolean.parseBoolean(raw.substring(split + 1)));
         }
      }

   }
}
