package net.tidal.client.api.config;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import lombok.Generated;

public class ListConfig<E, T extends List<E>> extends Config<T> {
   private Function<E, String> mapping;

   public ListConfig(String name, String description) {
      super(name, description);
   }

   public JsonObject toJson() {
      JsonObject jsonObject = super.toJson();
      StringBuilder builder = new StringBuilder();

      for(E value : (List)this.getValue()) {
         builder.append((String)this.mapping.apply(value)).append("-");
      }

      jsonObject.addProperty("value", builder.toString());
      return jsonObject;
   }

   public void add(E value) {
      ((List)this.getValue()).add(value);
   }

   @SafeVarargs
   public final void addAll(E... values) {
      for(E value : values) {
         this.add(value);
      }

   }

   public boolean contains(Object object) {
      return ((List)this.getValue()).contains(object);
   }

   @Generated
   public void setMapping(Function<E, String> mapping) {
      this.mapping = mapping;
   }

   public static class Builder<E, T extends List<E>> extends ConfigBuilder<E> {
      private final List<E> values = new ArrayList();
      private Function<E, String> idMapping = Object::toString;

      public Builder(String name) {
         super(name);
      }

      public Builder<E, T> add(E value) {
         this.values.add(value);
         return this;
      }

      @SafeVarargs
      public final Builder<E, T> addAll(E... values) {
         for(E value : values) {
            this.add(value);
         }

         return this;
      }

      public Builder<E, T> setMapping(Function<E, String> idMapping) {
         this.idMapping = idMapping;
         return this;
      }

      public ListConfig build() {
         ListConfig config = (ListConfig)super.build();
         config.setValue(this.values);
         config.setMapping(this.idMapping);
         return config;
      }
   }
}
