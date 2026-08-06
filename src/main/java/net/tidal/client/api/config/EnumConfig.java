package net.tidal.client.api.config;

import com.google.gson.JsonObject;
import lombok.Generated;

public class EnumConfig<T extends Enum<?>> extends Config<T> {
   private T[] values;
   private int index;

   public EnumConfig(String name, String description) {
      super(name, description);
   }

   public JsonObject toJson() {
      JsonObject jsonObject = super.toJson();
      jsonObject.addProperty("value", ((Enum)this.getValue()).name());
      return jsonObject;
   }

   public void setValue(T value) {
      super.setValue(value);
      this.index = value.ordinal();
   }

   @Generated
   public T[] getValues() {
      return this.values;
   }

   @Generated
   public int getIndex() {
      return this.index;
   }

   @Generated
   public void setValues(T[] values) {
      this.values = values;
   }

   @Generated
   public void setIndex(int index) {
      this.index = index;
   }

   public static class Builder<T extends Enum<?>> extends ConfigBuilder<T> {
      private T[] values;

      public Builder(String name) {
         super(name);
      }

      public ConfigBuilder<T> setValues(T[] values) {
         this.values = values;
         return this;
      }

      public EnumConfig<T> build() {
         EnumConfig<T> build = (EnumConfig)super.build();
         build.setValues(this.values);
         return build;
      }
   }
}
