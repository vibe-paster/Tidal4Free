package net.tidal.client.api.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import lombok.Generated;
import org.jetbrains.annotations.NotNull;

public class ConfigGroup extends Config<Void> implements Iterable<Config<?>> {
   private LinkedHashMap<String, Config<?>> configs;

   public ConfigGroup(String name, String description) {
      super(name, description);
   }

   public @NotNull Iterator<Config<?>> iterator() {
      return this.configs.sequencedValues().iterator();
   }

   public Collection<Config<?>> getChildren() {
      return this.configs.sequencedValues();
   }

   public JsonObject toJson() {
      JsonObject json = super.toJson();
      JsonArray arr = new JsonArray();

      for(Config<?> cfg : this.configs.values()) {
         arr.add(cfg.toJson());
      }

      json.add("value", arr);
      return json;
   }

   @Generated
   public LinkedHashMap<String, Config<?>> getConfigs() {
      return this.configs;
   }

   @Generated
   public void setConfigs(LinkedHashMap<String, Config<?>> configs) {
      this.configs = configs;
   }

   public static class Builder extends ConfigBuilder<Void> {
      private final LinkedHashMap<String, Config<?>> configs = new LinkedHashMap();

      public Builder(String name) {
         super(name);
      }

      public Builder add(Config<?> config) {
         this.configs.put(config.getName(), config);
         return this;
      }

      public Builder addAll(Config<?>... configs1) {
         Arrays.stream(configs1).forEach((c) -> this.configs.put(c.getName(), c));
         return this;
      }

      public ConfigGroup build() {
         this.setDefaultValue((Object)null);
         ConfigGroup group = (ConfigGroup)super.build();
         group.setConfigs(this.configs);
         this.configs.values().forEach((c) -> c.setConfigGroup(group));
         return group;
      }
   }
}
