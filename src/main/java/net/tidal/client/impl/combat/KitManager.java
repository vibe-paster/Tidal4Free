package net.tidal.client.impl.combat;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import lombok.Generated;
import net.minecraft.inventory.Inventory;
import net.tidal.client.api.LoggingFeature;

public class KitManager extends LoggingFeature {
   private final Map<String, PvpKit> pvpKits = new HashMap();
   private String currentKit;

   public KitManager() {
      super("PVP Kit");
   }

   public void setCurrentKit(String name) {
      if (this.pvpKits.containsKey(name)) {
         this.currentKit = name;
      }
   }

   public void saveKit(String name, Inventory inventory) {
      this.pvpKits.put(name, new PvpKit(name, inventory));
   }

   public void saveKit(String name, PvpKit kit) {
      this.pvpKits.put(name, kit);
   }

   public void deleteKit(String name) {
      this.pvpKits.remove(name);
   }

   public Set<String> getKitNames() {
      return this.pvpKits.keySet();
   }

   public Collection<PvpKit> getKits() {
      return this.pvpKits.values();
   }

   @Generated
   public String getCurrentKit() {
      return this.currentKit;
   }
}
