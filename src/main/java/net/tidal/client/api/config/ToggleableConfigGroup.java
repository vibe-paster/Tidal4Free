package net.tidal.client.api.config;

import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import lombok.Generated;
import org.jetbrains.annotations.NotNull;

public class ToggleableConfigGroup extends BooleanConfig implements Iterable<Config<?>> {
   private LinkedHashMap<String, Config<?>> configs;

   public ToggleableConfigGroup(String name, String description) {
      super(name, description);
   }

   public @NotNull Iterator<Config<?>> iterator() {
      return this.configs.sequencedValues().iterator();
   }

   public Collection<Config<?>> getChildren() {
      return this.configs.sequencedValues();
   }

   @Generated
   public LinkedHashMap<String, Config<?>> getConfigs() {
      return this.configs;
   }

   @Generated
   public void setConfigs(LinkedHashMap<String, Config<?>> configs) {
      this.configs = configs;
   }

   public static class Builder extends ConfigBuilder<Boolean> {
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

      public ToggleableConfigGroup build() {
         ToggleableConfigGroup group = (ToggleableConfigGroup)super.buildWithoutFactory(new ToggleableConfigGroup(this.name, this.description));
         group.setConfigs(this.configs);
         this.configs.values().forEach((c) -> c.setConfigGroup(group));
         return group;
      }
   }
}
