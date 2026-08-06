package net.tidal.client.impl.module.combat;

import java.util.function.Function;
import net.minecraft.item.Items;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.client.impl.inventory.ItemSlot;

public class KillAuraModule extends AuraModule {
   public static KillAuraModule INSTANCE;

   public KillAuraModule() {
      super("KillAura", "Attacks nearby entities with a sword, axe, or trident", GuiCategory.COMBAT);
      INSTANCE = this;
   }

   protected ItemSlot getAuraWeaponSlot() {
      ItemSlot swordSlot = InventoryUtil.getItemSlot((Function)((itemStack) -> itemStack.getItem().getTranslationKey().contains("sword")));
      if (swordSlot.getSlot() != -1) {
         return swordSlot;
      } else {
         ItemSlot axeSlot = InventoryUtil.getItemSlot((Function)((itemStack) -> itemStack.getItem().getTranslationKey().contains("axe")));
         return axeSlot.getSlot() != -1 ? axeSlot : new ItemSlot(mc.player.method_31548(), InventoryUtil.getItemSlot(Items.TRIDENT));
      }
   }
}
