package net.tidal.client.impl.module.combat;

import java.util.Collection;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.ingame.ShulkerBoxScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.config.RegistryConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.inventory.HotbarCache;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.eventbus.annotation.EventListener;

public class ReplenishModule extends Toggleable {
   Config<Integer> stackPercent = (new NumberConfig.Builder("Min")).setMin(0).setMax(20).setDefaultValue(0).setFormat("%").setDescription("The minimum percent of stack before refill").build();
   Config<FillMode> fillModeConfig;
   Config<Collection<Item>> itemsConfig;
   Config<Boolean> motionConfig;
   Config<Boolean> fallingConfig;
   Config<Boolean> totemFallbackConfig;
   private HotbarCache cache;

   public ReplenishModule() {
      super("Replenish", "Refills items in the hotbar", GuiCategory.COMBAT);
      this.fillModeConfig = (new EnumConfig.Builder<FillMode>("Mode")).setValues(ReplenishModule.FillMode.values()).setDefaultValue(ReplenishModule.FillMode.ALL).setDescription("Which item types are eligible for auto-replenish").build();
      this.itemsConfig = (new RegistryConfig.Builder("Items")).setRegistry(Registries.ITEM).setVisible(() -> this.fillModeConfig.getValue() != ReplenishModule.FillMode.ALL).setDescription("The item list Mode filters by").build();
      this.motionConfig = (new BooleanConfig.Builder("Motion")).setDescription("Doesn't replenish while moving").setDefaultValue(false).build();
      this.fallingConfig = (new BooleanConfig.Builder("Falling")).setDescription("Doesn't replenish while ascending/falling").setDefaultValue(false).build();
      this.totemFallbackConfig = (new BooleanConfig.Builder("TotemFallback")).setDescription("Equips a golden apple instead when totems run out completely, rather than leaving the slot empty").setDefaultValue(true).build();
   }

   @EventListener
   public void onTick(TickEvent.Post event) {
      if (!this.checkNull()) {
         HotbarCache newCache = new HotbarCache(mc.player.method_31548(), true);
         if (this.cache != null && this.shouldReplenish()) {
            for(int i = 0; i < 9; ++i) {
               ItemStack stack = newCache.getStack(i);
               double percentage = (double)stack.getCount() / (double)stack.getMaxCount() * (double)100.0F;
               if (stack.isEmpty() || !(percentage >= (double)(Integer)this.stackPercent.getValue())) {
                  ItemStack cached = this.cache.getStack(i);
                  if (cached != null && !cached.isEmpty() && (stack.isEmpty() || ItemStack.areItemsAndComponentsEqual(cached, stack))) {
                     ItemStack result = stack.isEmpty() ? cached : stack;
                     if (this.isEligible(result.getItem())) {
                        int slot = this.getSlot(result);
                        Item replacementItem = result.getItem();
                        if (slot == -1 && stack.isEmpty() && replacementItem == Items.TOTEM_OF_UNDYING && (Boolean)this.totemFallbackConfig.getValue()) {
                           slot = this.getFallbackAppleSlot();
                           if (slot != -1) {
                              replacementItem = mc.player.method_31548().method_5438(slot).getItem();
                           }
                        }

                        if (slot == -1) {
                           return;
                        }

                        int slot1 = InventoryUtil.getPacketSlotIndex(mc.player.field_7498, i);
                        Managers.INVENTORY.clickSwap(slot, slot1, replacementItem);
                     }
                  }
               }
            }

            this.cache = newCache;
         } else {
            this.updateCache(newCache);
         }
      }
   }

   private boolean isEligible(Item item) {
      boolean var10000;
      switch (((FillMode)this.fillModeConfig.getValue()).ordinal()) {
         case 0 -> var10000 = true;
         case 1 -> var10000 = ((Collection)this.itemsConfig.getValue()).contains(item);
         case 2 -> var10000 = !((Collection)this.itemsConfig.getValue()).contains(item);
         default -> throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   private int getFallbackAppleSlot() {
      PlayerInventory inventory = mc.player.method_31548();
      int best = -1;
      int biggest = 0;

      for(int i = 9; i < 36; ++i) {
         ItemStack iStack = inventory.method_5438(i);
         if ((iStack.isOf(Items.ENCHANTED_GOLDEN_APPLE) || iStack.isOf(Items.GOLDEN_APPLE)) && iStack.getCount() > biggest) {
            biggest = iStack.getCount();
            best = i;
         }
      }

      return best;
   }

   private void updateCache(HotbarCache newCache) {
      if (this.cache == null) {
         this.cache = newCache;
      } else {
         this.cache = null;
      }

   }

   private boolean shouldReplenish() {
      if ((Boolean)this.motionConfig.getValue() && mc.player.method_18798().horizontalLengthSquared() > 1.0E-5) {
         return false;
      } else if ((Boolean)this.fallingConfig.getValue() && mc.player.method_18798().y > (double)0.0F) {
         return false;
      } else {
         return !(mc.currentScreen instanceof GenericContainerScreen) && !(mc.currentScreen instanceof ShulkerBoxScreen) && !(mc.currentScreen instanceof InventoryScreen);
      }
   }

   private int getSlot(ItemStack stack) {
      int slot = -1;
      int biggest = 0;
      int delta = stack.getMaxCount() - stack.getCount();
      PlayerInventory inventory = mc.player.method_31548();

      for(int i = 9; i < 36; ++i) {
         ItemStack iStack = inventory.method_5438(i);
         if (ItemStack.areItemsAndComponentsEqual(iStack, stack)) {
            int count = iStack.getCount();
            if (count > delta) {
               return i;
            }

            if (count > biggest) {
               biggest = count;
               slot = i;
            }
         }
      }

      return slot;
   }

   private static enum FillMode {
      ALL,
      WHITELIST,
      BLACKLIST;

      // $FF: synthetic method
      private static FillMode[] $values() {
         return new FillMode[]{ALL, WHITELIST, BLACKLIST};
      }
   }
}
