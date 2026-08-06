package net.tidal.client.api.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.Generated;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class RegistryConfig<T> extends Config<Collection<T>> {
   private Registry<T> registry;

   public RegistryConfig(String name, String description) {
      super(name, description);
   }

   public void add(T element) {
      Collection<T> val = new LinkedHashSet((Collection)this.getValue());
      val.add(element);
      this.setValue(val);
   }

   public void remove(T element) {
      Collection<T> val = new LinkedHashSet((Collection)this.getValue());
      val.remove(element);
      this.setValue(val);
   }

   public void clear() {
      Collection<T> val = new LinkedHashSet();
      this.setValue(val);
   }

   public boolean contains(T element) {
      return ((Collection)this.getValue()).contains(element);
   }

   public JsonObject toJson() {
      JsonObject jsonObject = super.toJson();
      JsonArray array = new JsonArray();

      for(T registryKey : (Collection)this.getValue()) {
         Identifier id = this.registry.getId(registryKey);
         if (id != null) {
            array.add(id.toString());
         }
      }

      jsonObject.add("value", array);
      return jsonObject;
   }

   @Generated
   public Registry<T> getRegistry() {
      return this.registry;
   }

   @Generated
   public void setRegistry(Registry<T> registry) {
      this.registry = registry;
   }

   public static class Builder<T> extends ConfigBuilder<Collection<T>> {
      private Collection<T> values = Set.of();
      private Registry<T> registry;

      public Builder(String name) {
         super(name);
         this.setDefaultValue(new LinkedHashSet());
      }

      public Builder<T> setRegistry(Registry<T> registry) {
         this.registry = registry;
         return this;
      }

      @SafeVarargs
      public final Builder<T> setValues(T... values) {
         this.values = Set.of(values);
         return this;
      }

      public RegistryConfig<T> build() {
         RegistryConfig<T> config = (RegistryConfig)super.build();
         config.setRegistry(this.registry);
         ((Collection)config.getValue()).addAll(this.values);
         return config;
      }
   }
}
