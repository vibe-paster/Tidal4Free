package net.tidal.client.api.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.Collection;
import java.util.LinkedHashSet;

public class SoundListConfig extends Config<Collection<String>> {
   public SoundListConfig(String name, String description) {
      super(name, description);
   }

   public void add(String filename) {
      Collection<String> val = new LinkedHashSet((Collection)this.getValue());
      val.add(filename);
      this.setValue(val);
   }

   public void remove(String filename) {
      Collection<String> val = new LinkedHashSet((Collection)this.getValue());
      val.remove(filename);
      this.setValue(val);
   }

   public boolean contains(String filename) {
      return ((Collection)this.getValue()).contains(filename);
   }

   public JsonObject toJson() {
      JsonObject jsonObject = super.toJson();
      JsonArray array = new JsonArray();

      for(String filename : (Collection)this.getValue()) {
         array.add(filename);
      }

      jsonObject.add("value", array);
      return jsonObject;
   }

   public static class Builder extends ConfigBuilder<Collection<String>> {
      public Builder(String name) {
         super(name);
         this.setDefaultValue(new LinkedHashSet());
      }

      public SoundListConfig build() {
         return (SoundListConfig)this.buildWithoutFactory(new SoundListConfig(this.name, this.description));
      }
   }
}
