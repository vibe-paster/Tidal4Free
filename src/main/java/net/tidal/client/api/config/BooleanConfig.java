package net.tidal.client.api.config;

import com.google.gson.JsonObject;
import lombok.Generated;

public class BooleanConfig extends Config<Boolean> {
   private boolean visibilityDependant;

   public BooleanConfig(String name, String description) {
      super(name, description);
   }

   public Boolean getValue() {
      return (!this.visibilityDependant || this.isVisible()) && (Boolean)super.getValue();
   }

   public JsonObject toJson() {
      JsonObject jsonObject = super.toJson();
      jsonObject.addProperty("value", this.getValue());
      return jsonObject;
   }

   @Generated
   public boolean isVisibilityDependant() {
      return this.visibilityDependant;
   }

   @Generated
   public void setVisibilityDependant(boolean visibilityDependant) {
      this.visibilityDependant = visibilityDependant;
   }

   public static class Builder extends ConfigBuilder<Boolean> {
      private boolean visibilityDependant;

      public Builder(String name) {
         super(name);
      }

      public Builder setVisibilityDependant(boolean visibilityDependant) {
         this.visibilityDependant = visibilityDependant;
         return this;
      }

      public BooleanConfig build() {
         BooleanConfig config = (BooleanConfig)super.build();
         config.setVisibilityDependant(this.visibilityDependant);
         return config;
      }
   }
}
