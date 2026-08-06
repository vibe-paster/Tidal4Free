package net.tidal.client.mixin.render.entity;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.tidal.client.impl.event.render.entity.PlayerTransformsEvent;
import net.tidal.eventbus.EventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PlayerEntityRenderer.class})
public class MixinPlayerEntityRenderer {
   @Inject(
      method = {"updateRenderState(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void hookUpdateRenderState(AbstractClientPlayerEntity abstractClientPlayerEntity, PlayerEntityRenderState playerEntityRenderState, float f, CallbackInfo ci) {
      if (MinecraftClient.getInstance().player != null && abstractClientPlayerEntity.method_5628() == MinecraftClient.getInstance().player.method_5628()) {
         PlayerTransformsEvent event = new PlayerTransformsEvent(f);
         EventBus.INSTANCE.dispatch(event);
         if (event.isCanceled()) {
            playerEntityRenderState.field_53446 = event.getYaw();
            playerEntityRenderState.field_53448 = event.getPitch();
            playerEntityRenderState.field_53447 = 0.0F;
         }
      }

   }
}
