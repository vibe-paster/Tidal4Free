package net.tidal.client.mixin.render;

import it.unimi.dsi.fastutil.floats.FloatUnaryOperator;
import net.minecraft.client.render.RenderTickCounter;
import net.tidal.client.impl.event.render.RenderTickCounterEvent;
import net.tidal.eventbus.EventBus;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({RenderTickCounter.Dynamic.class})
public class MixinRenderTickCounter {
   @Shadow
   @Final
   private FloatUnaryOperator field_51965;
   @Shadow
   @Final
   private float field_51964;
   @Shadow
   private float field_51958;
   @Shadow
   private long field_51962;
   @Shadow
   private float field_51959;

   @Inject(
      method = {"beginRenderTick(J)I"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void hookBeginRenderTick(long timeMillis, CallbackInfoReturnable<Integer> cir) {
      RenderTickCounterEvent event = new RenderTickCounterEvent();
      EventBus.INSTANCE.dispatch(event);
      if (event.isCanceled()) {
         this.field_51958 = (float)(timeMillis - this.field_51962) / this.field_51964 * event.getTicks();
         this.field_51962 = timeMillis;
         this.field_51959 += this.field_51958;
         int i = (int)this.field_51959;
         this.field_51959 -= (float)i;
         cir.setReturnValue(i);
      }

   }
}
