package net.tidal.client.mixin;

import net.minecraft.client.Keyboard;
import net.tidal.client.impl.event.InputEvent;
import net.tidal.eventbus.EventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Keyboard.class})
public class MixinKeyboard {
   @Inject(
      method = {"onKey"},
      at = {@At("HEAD")}
   )
   private void hookOnKey(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
      InputEvent.Keyboard event = new InputEvent.Keyboard(key, scancode, action, modifiers);
      EventBus.INSTANCE.dispatch(event);
   }
}
