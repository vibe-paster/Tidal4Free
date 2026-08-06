package net.tidal.client.impl.module.combat;

import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.ScreenHandler;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.math.NanoTimer;
import net.tidal.client.api.math.Timer;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.inventory.InventoryManager;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.client.impl.module.impl.InventorySwapModule;
import net.tidal.client.util.item.ItemUtil;
import net.tidal.eventbus.annotation.EventListener;

public class AutoArmorModule extends InventorySwapModule {
   public static AutoArmorModule INSTANCE;
   Config<Integer> delay = (new NumberConfig.Builder("Delay")).setMin(0).setMax(500).setDefaultValue(250).setDescription("The delay between clicks").build();
   Config<Integer> armorPercent = (new NumberConfig.Builder("ReplaceWhen")).setMin(0).setMax(20).setDefaultValue(0).setFormat("%").setDescription("The min armor percent before replacing").build();
   Config<Boolean> fastSwap = (new BooleanConfig.Builder("FastSwap")).setDescription("Uses a faster swap method").setDefaultValue(false).build();
   Config<Boolean> multiClick = (new BooleanConfig.Builder("MultiClick")).setDefaultValue(true).build();
   private final Map<EquipmentSlot, Integer> equipmentSlots;
   private final Timer timer;
   private final Queue<Click> clicks;

   public AutoArmorModule() {
      super("AutoArmor", "Automatically equips armor", GuiCategory.COMBAT);
      this.equipmentSlots = Map.of(EquipmentSlot.HEAD, 5, EquipmentSlot.CHEST, 6, EquipmentSlot.LEGS, 7, EquipmentSlot.FEET, 8);
      this.timer = new NanoTimer();
      this.clicks = new LinkedList();
      INSTANCE = this;
   }

   @EventListener(
      priority = 2147483644
   )
   public void onTick(TickEvent.Pre event) {
      if (!this.checkNull() && this.canSwapInventory()) {
         if (this.clicks.isEmpty()) {
            for(Map.Entry<EquipmentSlot, Integer> slot : this.equipmentSlots.entrySet()) {
               if (this.check((EquipmentSlot)slot.getKey(), (Integer)slot.getValue())) {
                  break;
               }
            }
         }

         if (this.timer.hasPassed((Number)this.delay.getValue())) {
            Click click = (Click)this.clicks.poll();
            if (click != null) {
               click.execute();
               this.timer.reset();
            }
         }

      }
   }

   private boolean check(EquipmentSlot equipment, int slot) {
      int armor = 44 - slot;
      ItemStack armorStack = mc.player.method_31548().method_5438(armor);
      if (equipment == EquipmentSlot.CHEST && armorStack.getItem() == Items.ELYTRA) {
         return false;
      } else {
         int provided = this.findArmor(equipment);
         if (provided != -1 && armor != provided && !this.checkArmor(armorStack)) {
            ItemStack providedStack = mc.player.method_31548().method_5438(provided);
            ScreenHandler handler = mc.player.field_7498;
            int providedSlot = InventoryUtil.getPacketSlotIndex(handler, provided);
            if ((Boolean)this.fastSwap.getValue()) {
               Click click = new Click(slot, -1);
               this.queueClick(click.setFast(providedSlot, providedStack.getItem()));
            } else {
               this.queueClick(slot, providedSlot);
               if (!(Boolean)this.multiClick.getValue()) {
                  this.queueClick(providedSlot, -1);
                  this.queueClick(slot, -1);
               }
            }

            return true;
         } else {
            return false;
         }
      }
   }

   private void queueClick(int slot, int target) {
      this.queueClick(new Click(slot, target));
   }

   private void queueClick(Click click) {
      this.clicks.add(click);
   }

   public int findArmor(EquipmentSlot equipment) {
      return InventoryUtil.find((stack) -> !(stack.getItem() instanceof ArmorItem) ? false : this.getEquipmentSlot(stack).equals(equipment));
   }

   private boolean checkArmor(ItemStack armorStack) {
      float percent = ItemUtil.getStackPercent(armorStack) * 100.0F;
      return !(percent < (float)(Integer)this.armorPercent.getValue()) && !armorStack.isEmpty();
   }

   private EquipmentSlot getEquipmentSlot(ItemStack itemStack) {
      return ((EquippableComponent)itemStack.method_57824(DataComponentTypes.EQUIPPABLE)).slot();
   }

   private class Click {
      private final int slot;
      private final int target;
      private int fastSlot;
      private Item fastItem;

      public Click(int slot, int target) {
         this.slot = slot;
         this.target = target;
         this.fastSlot = -1;
      }

      public void execute() {
         InventoryManager inventory = Managers.INVENTORY;
         ScreenHandler handler = AutoArmorModule.mc.player.field_7498;
         if (this.slot != -1 && this.fastSlot != -1) {
            inventory.clickSwap(this.fastSlot, this.slot, this.fastItem);
         } else {
            if (this.slot != -1) {
               inventory.pickupSlot(handler, this.slot);
               if (this.target != -1 && (Boolean)AutoArmorModule.this.multiClick.getValue()) {
                  inventory.pickupSlot(handler, this.target);
                  inventory.pickupSlot(handler, this.slot);
               }
            }

         }
      }

      public Click setFast(int fastSlot, Item fastItem) {
         this.fastSlot = fastSlot;
         this.fastItem = fastItem;
         return this;
      }
   }
}
