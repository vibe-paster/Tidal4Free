package net.tidal.client.mixin.network;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.tidal.client.impl.event.item.ItemUseEvent;
import net.tidal.client.impl.event.network.AttackBlockEvent;
import net.tidal.client.impl.event.network.InteractBlockEvent;
import net.tidal.client.impl.event.network.InteractItemEvent;
import net.tidal.client.impl.event.network.InteractSneakEvent;
import net.tidal.client.impl.imixin.IClientPlayerInteractionManager;
import net.tidal.eventbus.EventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ClientPlayerInteractionManager.class})
public abstract class MixinClientPlayerInteractionManager implements IClientPlayerInteractionManager {
   @Accessor("currentBreakingPos")
   public abstract BlockPos getCurrentBreakingPos();

   @Invoker(
      value = "interactBlockInternal",
      remap = false
   )
   public abstract ActionResult invokeInteractInternal(ClientPlayerEntity var1, Hand var2, BlockHitResult var3);

   @Inject(
      method = {"interactItem"},
      at = {@At("HEAD")}
   )
   private void hookInteractItemHead(PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
      ItemStack itemStack = player.method_5998(hand);
      InteractItemEvent.Pre interactItemEvent = new InteractItemEvent.Pre(itemStack);
      EventBus.INSTANCE.dispatch(interactItemEvent);
   }

   @Inject(
      method = {"interactItem"},
      at = {@At("TAIL")}
   )
   private void hookInteractItemTail(PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
      ItemStack itemStack = player.method_5998(hand);
      InteractItemEvent.Post interactItemEvent = new InteractItemEvent.Post(itemStack);
      EventBus.INSTANCE.dispatch(interactItemEvent);
   }

   @Redirect(
      method = {"interactBlockInternal"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/network/ClientPlayerEntity;getStackInHand(Lnet/minecraft/util/Hand;)Lnet/minecraft/item/ItemStack;"
)
   )
   private ItemStack hookStackInHand(ClientPlayerEntity entity, Hand hand) {
      if (hand.equals(Hand.OFF_HAND)) {
         return entity.method_5998(hand);
      } else {
         ItemUseEvent.Block event = new ItemUseEvent.Block();
         EventBus.INSTANCE.dispatch(event);
         return event.isCanceled() ? event.getItemStack() : entity.method_5998(Hand.MAIN_HAND);
      }
   }

   @Redirect(
      method = {"interactBlockInternal"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/network/ClientPlayerEntity;shouldCancelInteraction()Z"
)
   )
   private boolean hookInteractBlockInternal(ClientPlayerEntity player) {
      InteractSneakEvent packetSneakingEvent = new InteractSneakEvent();
      EventBus.INSTANCE.dispatch(packetSneakingEvent);
      return player.method_5715() || packetSneakingEvent.isCanceled();
   }

   @Inject(
      method = {"attackBlock"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void hookAttackBlock(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
      AttackBlockEvent attackBlockEvent = new AttackBlockEvent(pos, direction);
      EventBus.INSTANCE.dispatch(attackBlockEvent);
      if (attackBlockEvent.isCanceled()) {
         cir.cancel();
         cir.setReturnValue(false);
      }

   }

   @Inject(
      method = {"interactBlock"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void hookInteractBlockHead(ClientPlayerEntity player, Hand hand, BlockHitResult hitResult, CallbackInfoReturnable<ActionResult> cir) {
      InteractBlockEvent event = new InteractBlockEvent(hitResult.getBlockPos(), hand);
      EventBus.INSTANCE.dispatch(event);
      if (event.isCanceled()) {
         cir.cancel();
         cir.setReturnValue(ActionResult.PASS);
      }

   }
}
