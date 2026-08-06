package net.tidal.client.mixin.entity.mob;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.PigEntity;
import net.tidal.client.impl.event.network.MountEvent;
import net.tidal.eventbus.EventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({MobEntity.class})
public class MixinMobEntity {
   @Inject(
      method = {"isAiDisabled"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void hookIsAiDisabled(CallbackInfoReturnable<Boolean> cir) {
      MobEntity mobEntity = (MobEntity)this;
      if (mobEntity instanceof PigEntity) {
         MountEvent.PigAI pigAIEvent = new MountEvent.PigAI((PigEntity)mobEntity);
         EventBus.INSTANCE.dispatch(pigAIEvent);
         if (pigAIEvent.isCanceled()) {
            cir.cancel();
            cir.setReturnValue(true);
         }
      }

   }
}
