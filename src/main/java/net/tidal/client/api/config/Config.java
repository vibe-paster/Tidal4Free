package net.tidal.client.api.config;

import com.google.gson.JsonObject;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Supplier;
import lombok.Generated;
import net.tidal.client.api.Identifiable;
import net.tidal.client.api.Observable;
import net.tidal.client.api.Serializable;

public abstract class Config<T> implements Identifiable, Observable<T>, Serializable {
   private final String name;
   private final String description;
   private Config<?> configGroup;
   private String[] nameAliases;
   protected volatile T value;
   private T defaultValue;
   private Supplier<Boolean> visible;
   private final List<Consumer<T>> listeners = new CopyOnWriteArrayList();

   public Config(String name, String description) {
      this.name = name;
      this.description = description;
   }

   public void setValue(T value) {
      this.value = value;
      this.listeners.forEach((l) -> l.accept(value));
   }

   public T getValue() {
      return this.value;
   }

   public void addObserver(Consumer<T> l) {
      this.listeners.add(l);
   }

   public void removeObserver(Consumer<T> l) {
      this.listeners.remove(l);
   }

   public JsonObject toJson() {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("name", this.getName());
      jsonObject.addProperty("id", this.getId());
      return jsonObject;
   }

   public String getName() {
      return this.name;
   }

   public String[] getAliases() {
      return this.nameAliases;
   }

   public String getId() {
      return String.format("%s_config", this.name.toLowerCase());
   }

   public void reset() {
      this.setValue(this.getDefaultValue());
   }

   public boolean isVisible() {
      return this.visible != null ? (Boolean)this.visible.get() : true;
   }

   public Collection<Config<?>> getChildren() {
      return Collections.emptyList();
   }

   @Generated
   public String getDescription() {
      return this.description;
   }

   @Generated
   public Config<?> getConfigGroup() {
      return this.configGroup;
   }

   @Generated
   public String[] getNameAliases() {
      return this.nameAliases;
   }

   @Generated
   public T getDefaultValue() {
      return this.defaultValue;
   }

   @Generated
   public Supplier<Boolean> getVisible() {
      return this.visible;
   }

   @Generated
   public List<Consumer<T>> getListeners() {
      return this.listeners;
   }

   @Generated
   public void setConfigGroup(Config<?> configGroup) {
      this.configGroup = configGroup;
   }

   @Generated
   public void setNameAliases(String[] nameAliases) {
      this.nameAliases = nameAliases;
   }

   @Generated
   public void setDefaultValue(T defaultValue) {
      this.defaultValue = defaultValue;
   }

   @Generated
   public void setVisible(Supplier<Boolean> visible) {
      this.visible = visible;
   }
}
