package net.tidal.client.mixin.text;

import net.minecraft.client.font.Glyph;
import net.tidal.client.impl.event.render.GlyphShadowEvent;
import net.tidal.eventbus.EventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Glyph.class})
public interface MixinGlyph {
   @Inject(
      method = {"getShadowOffset"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void hookGetShadowOffset(CallbackInfoReturnable<Float> cir) {
      GlyphShadowEvent event = new GlyphShadowEvent();
      EventBus.INSTANCE.dispatch(event);
      if (event.isCanceled()) {
         cir.cancel();
         cir.setReturnValue(event.getShadowOffset());
      }

   }
}
