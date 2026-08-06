package net.tidal.client.api.config;

import java.awt.Color;
import java.util.Collection;
import net.tidal.client.api.macro.Macro;

public class ConfigFactory<T> {
   private final T defaultValue;

   public ConfigFactory(T defaultValue) {
      this.defaultValue = defaultValue;
   }

   public Config<T> create(String name, String description) {
      if (this.defaultValue == null) {
         return new ConfigGroup(name, description);
      } else if (this.defaultValue instanceof Boolean) {
         return new BooleanConfig(name, description);
      } else if (this.defaultValue instanceof Double) {
         return new NumberConfig<T>(name, description);
      } else if (this.defaultValue instanceof Float) {
         return new NumberConfig<T>(name, description);
      } else if (this.defaultValue instanceof Integer) {
         return new NumberConfig<T>(name, description);
      } else if (this.defaultValue instanceof Enum) {
         return new EnumConfig<T>(name, description);
      } else if (this.defaultValue instanceof Color) {
         return new ColorConfig(name, description);
      } else if (this.defaultValue instanceof String) {
         return new StringConfig(name, description);
      } else if (this.defaultValue instanceof Macro) {
         return new MacroConfig(name, description);
      } else if (this.defaultValue instanceof Collection) {
         return new RegistryConfig<T>(name, description);
      } else {
         throw new IllegalArgumentException("Unsupported config type: " + this.defaultValue.getClass().getName());
      }
   }
}
