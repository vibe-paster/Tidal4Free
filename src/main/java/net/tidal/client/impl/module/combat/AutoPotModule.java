package net.tidal.client.impl.module.combat;

import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.network.PlayerUpdateEvent;
import net.tidal.client.impl.interact.ItemInteraction;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.client.impl.rotation.Rotation;
import net.tidal.eventbus.annotation.EventListener;

public class AutoPotModule extends Toggleable {
   public AutoPotModule() {
      super("AutoPot", "Throws pots for you", GuiCategory.COMBAT);
   }

   @EventListener
   public void onUpdate(PlayerUpdateEvent.Pre event) {
      if (!this.checkNull()) {
         int slot = InventoryUtil.getItemSlot(Items.SPLASH_POTION);
         if (slot != -1) {
            Rotation rotation = new Rotation(mc.player);
            rotation.setPitch(90.0F);
            Managers.ROTATION.setSilentRotation(rotation);
            if (Managers.INVENTORY.startSwap(slot)) {
               Managers.INTERACT.interactItem(new ItemInteraction(Items.SPLASH_POTION, Hand.MAIN_HAND, rotation, true));
               Managers.INVENTORY.endSwap();
               this.disable();
            }
         }
      }
   }
}
