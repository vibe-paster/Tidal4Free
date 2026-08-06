package net.tidal.client.api.config;

import com.google.gson.JsonObject;
import lombok.Generated;

public class NumberConfig<T extends Number> extends Config<T> {
   private T min;
   private T max;
   private String format;
   private int roundingPlaces;

   public NumberConfig(String name, String description) {
      super(name, description);
   }

   public void setValue(T val) {
      if (this.min != null && val.doubleValue() < this.min.doubleValue()) {
         super.setValue(this.min);
      } else if (this.max != null && val.doubleValue() > this.max.doubleValue()) {
         super.setValue(this.max);
      } else {
         super.setValue(val);
      }

   }

   public JsonObject toJson() {
      JsonObject jsonObject = super.toJson();
      jsonObject.addProperty("value", (Number)this.getValue());
      return jsonObject;
   }

   @Generated
   public T getMin() {
      return this.min;
   }

   @Generated
   public T getMax() {
      return this.max;
   }

   @Generated
   public String getFormat() {
      return this.format;
   }

   @Generated
   public int getRoundingPlaces() {
      return this.roundingPlaces;
   }

   @Generated
   public void setMin(T min) {
      this.min = min;
   }

   @Generated
   public void setMax(T max) {
      this.max = max;
   }

   @Generated
   public void setFormat(String format) {
      this.format = format;
   }

   @Generated
   public void setRoundingPlaces(int roundingPlaces) {
      this.roundingPlaces = roundingPlaces;
   }

   public static class Builder<T extends Number> extends ConfigBuilder<T> {
      private T min;
      private T max;
      private String format;
      private int roundingScale;

      public Builder(String name) {
         super(name);
      }

      public Builder<T> setDefaultValue(T defaultValue) {
         super.setDefaultValue(defaultValue);
         this.roundingScale = !(defaultValue instanceof Float) && !(defaultValue instanceof Double) ? 0 : 1;
         return this;
      }

      public Builder<T> setMin(T min) {
         this.min = min;
         return this;
      }

      public Builder<T> setMax(T max) {
         this.max = max;
         return this;
      }

      public Builder<T> setFormat(String format) {
         this.format = format;
         return this;
      }

      public Builder<T> setRoundingScale(int roundingScale) {
         this.roundingScale = roundingScale;
         return this;
      }

      public Config<T> build() {
         NumberConfig build = (NumberConfig)super.build();
         if (this.min != null) {
            build.setMin(this.min);
         }

         if (this.max != null) {
            build.setMax(this.max);
         }

         build.setFormat(this.format);
         build.setRoundingPlaces(this.roundingScale);
         return build;
      }
   }
}
