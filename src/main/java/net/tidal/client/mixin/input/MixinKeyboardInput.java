package net.tidal.client.mixin.input;

import net.minecraft.client.input.KeyboardInput;
import net.tidal.client.impl.event.input.PlayerInputEvent;
import net.tidal.eventbus.EventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({KeyboardInput.class})
public abstract class MixinKeyboardInput extends MixinInput {
   @Inject(
      method = {"tick"},
      at = {@At("TAIL")},
      cancellable = true
   )
   private void hookTick(CallbackInfo ci) {
      PlayerInputEvent inputEvent = new PlayerInputEvent(this.field_3905, this.field_3907);
      EventBus.INSTANCE.dispatch(inputEvent);
      if (inputEvent.isCanceled()) {
         ci.cancel();
         this.field_3905 = inputEvent.getMovementForward();
         this.field_3907 = inputEvent.getMovementSideways();
      }

   }
}
