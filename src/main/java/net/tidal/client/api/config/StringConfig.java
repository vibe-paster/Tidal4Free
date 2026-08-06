package net.tidal.client.api.config;

import com.google.gson.JsonObject;

public class StringConfig extends Config<String> {
   public StringConfig(String name, String description) {
      super(name, description);
   }

   public JsonObject toJson() {
      JsonObject jsonObject = super.toJson();
      jsonObject.addProperty("value", (String)this.getValue());
      return jsonObject;
   }

   public static class Builder extends ConfigBuilder<String> {
      public Builder(String name) {
         super(name);
      }
   }
}
