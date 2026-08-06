package net.tidal.client.mixin.render.entity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.entity.EntityHurtEvent;
import net.tidal.client.impl.imixin.IModel;
import net.tidal.client.impl.module.render.ChamsModule;
import net.tidal.client.impl.module.render.ModelsModule;
import net.tidal.client.impl.render.ChamsRenderer;
import net.tidal.client.impl.render.Interpolation;
import net.tidal.client.impl.render.Layers;
import net.tidal.eventbus.EventBus;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LivingEntityRenderer.class})
public abstract class MixinLivingEntityRenderer<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends MixinEntityRenderer<T, S> {
   @Shadow
   protected M field_4737;
   @Shadow
   @Final
   protected ItemModelManager field_55298;
   @Unique
   protected LivingEntity last;

   @Shadow
   protected abstract void method_4042(S var1, MatrixStack var2);

   @Shadow
   protected abstract boolean method_4056(S var1);

   @Shadow
   private static float method_62482(LivingEntity entity, float degrees, float tickDelta) {
      return 0.0F;
   }

   @Shadow
   public static boolean method_38563(LivingEntity entity) {
      return false;
   }

   @ModifyExpressionValue(
      method = {"render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"},
      at = {@At(
   value = "FIELD",
   target = "Lnet/minecraft/client/render/entity/LivingEntityRenderer;features:Ljava/util/List;"
)}
   )
   private List<FeatureRenderer<S, M>> featuresHook(List<FeatureRenderer<S, M>> original) {
      return ChamsRenderer.rendering ? Collections.emptyList() : original;
   }

   @Inject(
      method = {"updateRenderState(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;F)V"},
      at = {@At("HEAD")}
   )
   private void updateRenderStateHook(T livingEntity, S livingEntityRenderState, float f, CallbackInfo info) {
      this.last = livingEntity;
   }

   @Inject(
      method = {"updateRenderState(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;F)V"},
      at = {@At("RETURN")}
   )
   private void updateRenderStateHook_Post(T livingEntity, S livingEntityRenderState, float f, CallbackInfo ci) {
      if (livingEntity instanceof ChamsModule.PopEntity) {
         livingEntityRenderState.limbFrequency = livingEntity.limbAnimator.getPos(1.0F);
         livingEntityRenderState.limbAmplitudeMultiplier = livingEntity.limbAnimator.getSpeed(1.0F);
      }

      if (livingEntity instanceof PlayerEntity && ModelsModule.INSTANCE.isEnabled()) {
         if (ModelsModule.INSTANCE.isNoSwingEnabled()) {
            livingEntityRenderState.limbFrequency = 0.0F;
            livingEntityRenderState.limbAmplitudeMultiplier = 0.0F;
         }

         if (ModelsModule.INSTANCE.isNoSneakEnabled() && livingEntityRenderState.pose == EntityPose.CROUCHING) {
            livingEntityRenderState.pose = EntityPose.STANDING;
         }
      }

   }

   @Inject(
      method = {"render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/render/entity/LivingEntityRenderer;scale(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;)V",
   shift = Shift.AFTER
)}
   )
   private void scaleHook(S livingEntityRenderState, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, CallbackInfo info) {
      if (this.last instanceof PlayerEntity && ModelsModule.INSTANCE.isEnabled()) {
         float scale = (Float)ModelsModule.INSTANCE.getPlayerScale().getValue();
         if (scale != 1.0F) {
            matrixStack.scale(scale, scale, scale);
         }

      }
   }

   @Inject(
      method = {"render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/render/entity/model/EntityModel;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;III)V",
   shift = Shift.AFTER
)}
   )
   private void setAnglesHook(S livingEntityRenderState, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, CallbackInfo info) {
      if (!ChamsRenderer.rendering) {
         boolean valid = ChamsModule.getInstance().isValid(this.last);
         ((IModel)this.field_4737).cancelModel(valid);
         if (ChamsModule.getInstance().isEnabled() && valid) {
            EntityModel var8 = this.field_4737;
            if (var8 instanceof PlayerEntityModel) {
               PlayerEntityModel playerEntityModel = (PlayerEntityModel)var8;
               boolean extraLayer = (Boolean)ChamsModule.getInstance().extraLayer.getValue();
               playerEntityModel.leftPants.visible = extraLayer;
               playerEntityModel.rightPants.visible = extraLayer;
               playerEntityModel.leftSleeve.visible = extraLayer;
               playerEntityModel.rightSleeve.visible = extraLayer;
               playerEntityModel.jacket.visible = extraLayer;
               playerEntityModel.field_3394.visible = extraLayer;
            }

            int fillColor = ChamsModule.getInstance().getFillColor(this.last).getRGB();
            int lineColor = ChamsModule.getInstance().getLineColor(this.last).getRGB();
            if (ChamsModule.getInstance().isShining()) {
               int shineColor = ChamsModule.getInstance().getShineColor(this.last).getRGB();
               Layers.QUADS_GLINT.method_23516();
               VertexConsumerProvider.Immediate provider = MinecraftClient.getInstance().getBufferBuilders().getEffectVertexConsumers();
               VertexConsumer consumer = ItemRenderer.getArmorGlintConsumer(provider, Layers.QUADS_GLINT, false);
               this.field_4737.method_62100(matrixStack, consumer, i, OverlayTexture.DEFAULT_UV, shineColor);
               Layers.QUADS_GLINT.method_23518();
            }

            if (vertexConsumerProvider instanceof VertexConsumerProvider.Immediate) {
               VertexConsumerProvider.Immediate immediate = (VertexConsumerProvider.Immediate)vertexConsumerProvider;
               immediate.draw();
            }

            ChamsRenderer renderer = ChamsModule.getInstance().getRenderer(this.last);
            float tickDelta = MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(false);
            ChamsRenderer.render(renderer, this.last, tickDelta, fillColor, lineColor);
            if ((renderer == ChamsRenderer.LINE || renderer == ChamsRenderer.BOTH) && ChamsModule.getInstance().isLineBloomEnabled()) {
               Managers.BLOOM.glowBox(Interpolation.getCameraRotationMatrixStack(), Interpolation.getEntityRenderBox(this.last, tickDelta), lineColor);
            }
         }

      }
   }

   @Redirect(
      method = {"getOverlay"},
      at = @At(
   value = "FIELD",
   target = "Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;hurt:Z"
)
   )
   private static boolean hurtHook(LivingEntityRenderState instance) {
      EntityHurtEvent event = new EntityHurtEvent();
      EventBus.INSTANCE.dispatch(event);
      return event.isCanceled() ? false : instance.hurt;
   }
}
