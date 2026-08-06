package net.tidal.client.impl.module.combat;

import java.util.Collection;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.Potion;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Hand;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.RegistryConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.interact.ItemInteraction;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.client.impl.inventory.SilentSwapType;
import net.tidal.client.impl.rotation.ClientRotationEvent;
import net.tidal.client.impl.rotation.RotateMode;
import net.tidal.client.impl.rotation.Rotation;
import net.tidal.eventbus.annotation.EventListener;

public class KeyPotModule extends Toggleable {
   Config<RotateMode> rotateConfig;
   Config<SilentSwapType> swapType;
   Config<Boolean> swingConfig;
   Config<FilterMode> filterMode;
   Config<Collection<Potion>> potions;

   public KeyPotModule() {
      super("KeyPot", "Throws a potion using a silent swap, then disables", GuiCategory.COMBAT);
      this.rotateConfig = (new EnumConfig.Builder<RotateMode>("Rotate")).setValues(RotateMode.values()).setDescription("Rotates before throwing the potion").setDefaultValue(RotateMode.OFF).build();
      this.swapType = (new EnumConfig.Builder<SilentSwapType>("Swap")).setValues(SilentSwapType.values()).setDescription("The silent swap type").setDefaultValue(SilentSwapType.HOTBAR).build();
      this.swingConfig = (new BooleanConfig.Builder("Swing")).setDescription("Swings the hand when throwing").setDefaultValue(true).build();
      this.filterMode = (new EnumConfig.Builder<FilterMode>("Filter")).setValues(KeyPotModule.FilterMode.values()).setDescription("Whether the Potions list is used as a whitelist, a blacklist, or ignored entirely").setDefaultValue(KeyPotModule.FilterMode.ANY).build();
      this.potions = (new RegistryConfig.Builder("Potions")).setRegistry(Registries.POTION).setVisible(() -> this.filterMode.getValue() != KeyPotModule.FilterMode.ANY).setDescription("Potion types considered by Filter - .keypot potions add/remove <id>, e.g. minecraft:swiftness").build();
   }

   @EventListener(
      priority = 2147483635
   )
   public void onClientRotation(ClientRotationEvent event) {
      if (!this.checkNull()) {
         if (this.rotateConfig.getValue() != RotateMode.NORMAL || !event.isCanceled()) {
            int slot = InventoryUtil.getItemSlot(this::isEligible, this.swapType.getValue()).getSlot();
            if (slot == -1) {
               this.sendErrorChatMessage("No matching potions found in inventory.");
               this.disable();
            } else {
               Rotation throwRotation = new Rotation(mc.player.method_36454(), mc.player.method_36455());
               switch ((RotateMode)this.rotateConfig.getValue()) {
                  case SILENT:
                     Managers.ROTATION.setSilentRotation(throwRotation);
                     break;
                  case NORMAL:
                     event.cancel();
                     event.setYaw(throwRotation.getYaw());
                     event.setPitch(throwRotation.getPitch());
               }

               if (Managers.INVENTORY.startSwap(slot, this.swapType.getValue())) {
                  Managers.INTERACT.interactItem(new ItemInteraction(mc.player.method_31548().method_5438(slot).getItem(), Hand.MAIN_HAND, throwRotation, true));
                  if ((Boolean)this.swingConfig.getValue()) {
                     mc.player.method_6104(Hand.MAIN_HAND);
                  }

                  Managers.INVENTORY.endSwap(this.swapType.getValue());
               }

               if (this.rotateConfig.getValue() == RotateMode.SILENT) {
                  Managers.ROTATION.resetSilentRotation();
               }

               this.disable();
            }
         }
      }
   }

   private boolean isEligible(ItemStack stack) {
      if (!stack.isOf(Items.SPLASH_POTION) && !stack.isOf(Items.LINGERING_POTION)) {
         return false;
      } else {
         FilterMode mode = this.filterMode.getValue();
         if (mode == KeyPotModule.FilterMode.ANY) {
            return true;
         } else {
            PotionContentsComponent contents = (PotionContentsComponent)stack.method_57824(DataComponentTypes.POTION_CONTENTS);
            Potion potion = contents == null ? null : (Potion)contents.potion().map(RegistryEntry::value).orElse((Object)null);
            boolean listed = potion != null && ((Collection)this.potions.getValue()).contains(potion);
            return mode == KeyPotModule.FilterMode.WHITELIST ? listed : !listed;
         }
      }
   }

   private static enum FilterMode {
      WHITELIST,
      BLACKLIST,
      ANY;

      // $FF: synthetic method
      private static FilterMode[] $values() {
         return new FilterMode[]{WHITELIST, BLACKLIST, ANY};
      }
   }
}
