package net.tidal.client.mixin.render.entity;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.tidal.client.impl.event.render.EntityLightEvent;
import net.tidal.client.impl.event.render.entity.RenderEntityLabelEvent;
import net.tidal.eventbus.EventBus;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({EntityRenderer.class})
public abstract class MixinEntityRenderer<T extends Entity, S extends EntityRenderState> {
   @Shadow
   @Final
   protected EntityRenderDispatcher field_4676;

   @Shadow
   public void method_62354(T entity, S state, float tickDelta) {
   }

   @Inject(
      method = {"renderLabelIfPresent"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void hookRenderLabelIfPresent(EntityRenderState state, Text text, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
      RenderEntityLabelEvent renderLabelEvent = new RenderEntityLabelEvent(this.field_4676.targetedEntity);
      EventBus.INSTANCE.dispatch(renderLabelEvent);
      if (renderLabelEvent.isCanceled()) {
         ci.cancel();
      }

   }

   @Inject(
      method = {"getSkyLight"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void getSkylightHook(T entity, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
      EntityLightEvent.Skylight event = new EntityLightEvent.Skylight();
      EventBus.INSTANCE.dispatch(event);
      if (event.isCanceled()) {
         cir.cancel();
         cir.setReturnValue(event.getLight());
      }

   }

   @Inject(
      method = {"getBlockLight"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void getBlocklightHook(T entity, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
      EntityLightEvent.Block event = new EntityLightEvent.Block();
      EventBus.INSTANCE.dispatch(event);
      if (event.isCanceled()) {
         cir.cancel();
         cir.setReturnValue(event.getLight());
      }

   }
}
