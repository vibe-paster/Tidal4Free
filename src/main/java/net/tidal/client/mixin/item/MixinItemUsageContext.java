package net.tidal.client.mixin.item;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.tidal.client.impl.event.item.ItemUseEvent;
import net.tidal.eventbus.EventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ItemUsageContext.class})
public class MixinItemUsageContext {
   @Inject(
      method = {"getStack"},
      at = {@At("RETURN")},
      cancellable = true
   )
   public void hookGetStack(CallbackInfoReturnable<ItemStack> info) {
      ItemUseEvent.Block event = new ItemUseEvent.Block();
      EventBus.INSTANCE.dispatch(event);
      if (MinecraftClient.getInstance().player != null && event.isCanceled() && ((ItemStack)info.getReturnValue()).equals(MinecraftClient.getInstance().player.method_6047())) {
         info.setReturnValue(event.getItemStack());
      }

   }
}
