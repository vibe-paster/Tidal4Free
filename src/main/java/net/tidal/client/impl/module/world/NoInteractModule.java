package net.tidal.client.impl.module.world;

import java.util.Collection;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.RegistryConfig;
import net.tidal.client.api.config.ToggleableConfigGroup;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.network.InteractBlockEvent;
import net.tidal.client.util.world.BlockUtil;
import net.tidal.eventbus.annotation.EventListener;

public class NoInteractModule extends Toggleable {
   public static NoInteractModule INSTANCE;
   Config<Collection<Item>> whileHolding;
   Config<Boolean> player;
   Config<Boolean> client;

   public NoInteractModule() {
      super("NoInteract", "Prevents interacting with storage blocks", GuiCategory.PLAYER);
      this.whileHolding = (new RegistryConfig.Builder("WhileHolding")).setRegistry(Registries.ITEM).setDescription("Only blocks storage interaction while holding one of these items").build();
      this.player = (new ToggleableConfigGroup.Builder("Player")).add(this.whileHolding).setDefaultValue(true).setDescription("Prevents you from interacting with storage blocks while holding a whitelisted item").build();
      this.client = (new BooleanConfig.Builder("Client")).setDescription("Prevents the client's own placement modules (FeetTrap, AutoTrap, SelfTrap, etc.) from placing using a storage block as the referenced/clicked face").setDefaultValue(true).build();
      INSTANCE = this;
   }

   @EventListener
   public void onInteractBlock(InteractBlockEvent event) {
      if (!this.checkNull() && (Boolean)this.player.getValue() && BlockUtil.isStorageBlock(event.getPos())) {
         ItemStack stack = mc.player.method_5998(event.getHand());
         if (((Collection)this.whileHolding.getValue()).contains(stack.getItem())) {
            event.cancel();
         }

      }
   }

   public boolean shouldBlockClientInteract() {
      return this.isEnabled() && (Boolean)this.client.getValue();
   }
}
