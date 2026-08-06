package net.tidal.client.api.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.SequencedCollection;
import net.tidal.client.api.Serializable;
import net.tidal.client.impl.network.NetworkHandler;
import net.tidal.loader.Loader;

public abstract class ConfigContainer extends NetworkHandler implements Serializable {
   private final LinkedHashMap<String, Config<?>> configs = new LinkedHashMap();

   public ConfigContainer(String name, String[] nameAliases) {
      super(name, nameAliases);
   }

   public void reflectConfigs() {
      List<Class<?>> hierarchy = new ArrayList();

      for(Class<?> type = this.getClass(); type != null && ConfigContainer.class.isAssignableFrom(type); type = type.getSuperclass()) {
         hierarchy.add(type);
      }

      for(int i = hierarchy.size() - 1; i >= 0; --i) {
         this.reflectConfigsFrom((Class)hierarchy.get(i));
      }

   }

   private void reflectConfigsFrom(Class<?> type) {
      for(Field field : type.getDeclaredFields()) {
         if (Config.class.isAssignableFrom(field.getType())) {
            try {
               field.setAccessible(true);
               Config<?> config = (Config)field.get(this);
               if (config != null) {
                  this.registerConfig(config);
               }
            } catch (IllegalAccessException | IllegalArgumentException e) {
               Loader.error("Failed to build config from field {}!", field.getName());
               ((Exception)e).printStackTrace();
            }
         }
      }

   }

   public JsonObject toJson() {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("name", this.getName());
      jsonObject.addProperty("id", this.getId());
      JsonArray array = new JsonArray();

      for(Config<?> config : this.getConfigs()) {
         if (!(config instanceof ConfigGroup) && !config.getName().equalsIgnoreCase("Keybind")) {
            array.add(config.toJson());
         }
      }

      jsonObject.add("configs", array);
      return jsonObject;
   }

   protected void registerConfig(Config<?> config) {
      this.configs.put(config.getId(), config);
   }

   protected void registerConfigs(Config<?>... config) {
      Arrays.stream(config).forEach(this::registerConfig);
   }

   protected void unregisterConfig(Config<?> config) {
      this.configs.remove(config.getId());
   }

   public Config<?> getConfig(String id) {
      return (Config)this.configs.get(id);
   }

   public SequencedCollection<Config<?>> getConfigs() {
      return this.configs.sequencedValues();
   }
}
