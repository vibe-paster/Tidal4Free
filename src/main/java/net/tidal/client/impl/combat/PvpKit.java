package net.tidal.client.impl.combat;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.List;
import lombok.Generated;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import net.tidal.client.api.Serializable;

public class PvpKit implements Serializable {
   private final String name;
   private final DefaultedList<Item> items;

   public PvpKit(String name, Inventory inventory) {
      this.name = name;
      this.items = DefaultedList.ofSize(45, Items.AIR);
      this.setKitFromInventory(inventory);
   }

   public PvpKit(String name, List<Item> items) {
      this.name = name;
      this.items = DefaultedList.ofSize(45, Items.AIR);

      for(int j = 0; j < 45; ++j) {
         Item item = (Item)items.get(j);
         this.items.set(j, item);
      }

   }

   public void setKitFromInventory(Inventory inventory) {
      for(int j = 0; j < 45; ++j) {
         ItemStack itemStack = inventory.getStack(j);
         this.items.set(j, itemStack.getItem());
      }

   }

   public JsonObject toJson() {
      JsonObject jsonObject = new JsonObject();
      jsonObject.addProperty("name", this.getName());
      JsonArray jsonArray = new JsonArray();

      for(Item item : this.items) {
         Identifier identifier = Registries.ITEM.method_10221(item);
         jsonArray.add(identifier.toString());
      }

      jsonObject.add("items", jsonArray);
      return jsonObject;
   }

   public Item getStack(int slot) {
      return (Item)this.items.get(slot);
   }

   @Generated
   public String getName() {
      return this.name;
   }

   @Generated
   public DefaultedList<Item> getItems() {
      return this.items;
   }
}
