package net.tidal.client.impl.module.misc;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Hand;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.interact.ItemInteraction;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.client.util.item.ArmorUtil;

public class ChestSwapModule extends Toggleable {
   Config<Boolean> fireworkConfig = (new BooleanConfig.Builder("AutoFirework")).setDescription("Automatically uses a firework when swapping to elytra").setDefaultValue(false).build();
   private Item chestplateItem;

   public ChestSwapModule() {
      super("ChestSwap", "Swaps elytra and chestplate", GuiCategory.MISCELLANEOUS);
      this.chestplateItem = Items.DIAMOND_CHESTPLATE;
   }

   public void onEnable() {
      if (!this.checkNull()) {
         PlayerInventory playerInventory = mc.player.method_31548();
         ItemStack chestStack = mc.player.method_6118(EquipmentSlot.CHEST);
         if (chestStack.isIn(ItemTags.CHEST_ARMOR)) {
            int slot = InventoryUtil.getItemSlot(Items.ELYTRA);
            if (slot != -1) {
               Managers.INVENTORY.clickSwap(slot, 6, Items.ELYTRA);
               if ((Boolean)this.fireworkConfig.getValue() && !mc.player.method_24828()) {
                  this.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
                  mc.player.method_23669();
                  int fireworkSlot = InventoryUtil.getItemSlot(Items.FIREWORK_ROCKET);
                  if (fireworkSlot != -1 && Managers.INVENTORY.startSwap(fireworkSlot)) {
                     Managers.INTERACT.interactItem(new ItemInteraction(Items.FIREWORK_ROCKET, Hand.MAIN_HAND, true));
                     Managers.INVENTORY.endSwap();
                  }
               }
            }
         } else if (chestStack.getItem() == Items.ELYTRA) {
            int slot = this.getBestChestplateSlot(playerInventory);
            if (slot != -1) {
               Managers.INVENTORY.clickSwap(slot, 6, this.chestplateItem);
            }
         }

         this.disable();
      }
   }

   private int getBestChestplateSlot(PlayerInventory playerInventory) {
      int slot = -1;
      double armorValue = (double)0.0F;

      for(int i = 0; i < 36; ++i) {
         ItemStack stack = playerInventory.method_5438(i);
         if (stack.isIn(ItemTags.CHEST_ARMOR)) {
            double value = ArmorUtil.getArmorValue(stack);
            if (value > armorValue) {
               slot = i;
               armorValue = value;
               this.chestplateItem = stack.getItem();
            }
         }
      }

      return slot;
   }
}
