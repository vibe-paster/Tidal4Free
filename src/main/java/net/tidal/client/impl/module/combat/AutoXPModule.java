package net.tidal.client.impl.module.combat;

import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.interact.ItemInteraction;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.client.impl.rotation.ClientRotationEvent;
import net.tidal.client.impl.rotation.RotateMode;
import net.tidal.client.impl.rotation.Rotation;
import net.tidal.client.util.entity.EntityUtil;
import net.tidal.eventbus.annotation.EventListener;

public class AutoXPModule extends Toggleable {
   Config<Boolean> multitaskConfig = (new BooleanConfig.Builder("Multitask")).setDescription("Allows using items while using XP").setDefaultValue(true).build();
   Config<Boolean> inAirConfig = (new BooleanConfig.Builder("InAir")).setDescription("Uses XP in the air").setDefaultValue(false).build();
   Config<Integer> bptConfig = (new NumberConfig.Builder("BottlesPerTick")).setMin(1).setDefaultValue(1).setMax(10).setDescription("The number of XP bottles to throw per tick").build();
   Config<RotateMode> rotateConfig;

   public AutoXPModule() {
      super("AutoXP", "Automatically mends items", GuiCategory.COMBAT);
      this.rotateConfig = (new EnumConfig.Builder<RotateMode>("Rotate")).setValues(RotateMode.values()).setDescription("Rotate down before using XP").setDefaultValue(RotateMode.OFF).build();
   }

   public String getModuleData() {
      return String.valueOf(InventoryUtil.getItemCount(Items.EXPERIENCE_BOTTLE));
   }

   @EventListener(
      priority = 2147483636
   )
   public void onClientRotation(ClientRotationEvent event) {
      if (!mc.player.method_6115() || (Boolean)this.multitaskConfig.getValue()) {
         if (this.rotateConfig.getValue() != RotateMode.NORMAL || !event.isCanceled()) {
            if (mc.player.method_24828() || (Boolean)this.inAirConfig.getValue()) {
               if (this.isPlayerFullDurability()) {
                  this.disable();
               } else {
                  int itemSlot = InventoryUtil.getItemSlot(Items.EXPERIENCE_BOTTLE);
                  if (itemSlot == -1) {
                     this.disable();
                  } else {
                     Rotation xpThrow = new Rotation(mc.player.method_36454(), 90.0F);
                     switch ((RotateMode)this.rotateConfig.getValue()) {
                        case SILENT:
                           Managers.ROTATION.setSilentRotation(xpThrow);
                           break;
                        case NORMAL:
                           event.cancel();
                           event.setYaw(xpThrow.getYaw());
                           event.setPitch(xpThrow.getPitch());
                     }

                     if (Managers.INVENTORY.startSwap(itemSlot)) {
                        for(int i = 0; i < (Integer)this.bptConfig.getValue(); ++i) {
                           Managers.INTERACT.interactItem(new ItemInteraction(Items.EXPERIENCE_BOTTLE, Hand.MAIN_HAND, xpThrow, true));
                        }

                        Managers.INVENTORY.endSwap();
                     }

                     if (this.rotateConfig.getValue() == RotateMode.SILENT) {
                        Managers.ROTATION.resetSilentRotation();
                     }

                  }
               }
            }
         }
      }
   }

   private boolean isPlayerFullDurability() {
      for(ItemStack stack : EntityUtil.getEquippedItems(mc.player)) {
         if (!stack.isEmpty() && stack.isDamaged()) {
            return false;
         }
      }

      return true;
   }
}
