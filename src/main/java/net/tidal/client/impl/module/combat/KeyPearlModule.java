package net.tidal.client.impl.module.combat;

import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.interact.ItemInteraction;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.client.impl.inventory.SilentSwapType;

public class KeyPearlModule extends Toggleable {
   Config<SilentSwapType> swapType;
   Config<Boolean> swingConfig;

   public KeyPearlModule() {
      super("KeyPearl", "Throws an ender pearl using a silent swap, then disables", GuiCategory.COMBAT);
      this.swapType = (new EnumConfig.Builder<SilentSwapType>("Swap")).setValues(SilentSwapType.values()).setDescription("The silent swap type").setDefaultValue(SilentSwapType.HOTBAR).build();
      this.swingConfig = (new BooleanConfig.Builder("Swing")).setDescription("Swings the hand when throwing").setDefaultValue(true).build();
   }

   public void onEnable() {
      if (this.checkNull()) {
         this.disable();
      } else {
         int slot = InventoryUtil.getItemSlot(Items.ENDER_PEARL, this.swapType.getValue());
         if (slot == -1) {
            this.sendErrorChatMessage("No ender pearls found in inventory.");
            this.disable();
         } else {
            if (Managers.INVENTORY.startSwap(slot, this.swapType.getValue())) {
               Managers.INTERACT.interactItem(new ItemInteraction(Items.ENDER_PEARL, Hand.MAIN_HAND, true));
               if ((Boolean)this.swingConfig.getValue()) {
                  mc.player.method_6104(Hand.MAIN_HAND);
               }

               Managers.INVENTORY.endSwap(this.swapType.getValue());
            }

            this.disable();
         }
      }
   }
}
