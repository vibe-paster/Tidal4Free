package net.tidal.client.mixin.render.entity;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EndCrystalEntityRenderer;
import net.minecraft.client.render.entity.model.EndCrystalEntityModel;
import net.minecraft.client.render.entity.state.EndCrystalEntityRenderState;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.imixin.IModel;
import net.tidal.client.impl.module.render.ChamsModule;
import net.tidal.client.impl.module.render.ModelsModule;
import net.tidal.client.impl.render.ChamsRenderer;
import net.tidal.client.impl.render.Interpolation;
import net.tidal.client.impl.render.Layers;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({EndCrystalEntityRenderer.class})
public class MixinEndCrystalEntityRenderer {
   @Shadow
   @Final
   private EndCrystalEntityModel field_53187;
   @Unique
   private EndCrystalEntity last;

   @Inject(
      method = {"updateRenderState(Lnet/minecraft/entity/decoration/EndCrystalEntity;Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;F)V"},
      at = {@At("HEAD")}
   )
   private void updateRenderStateHook(EndCrystalEntity endCrystalEntity, EndCrystalEntityRenderState endCrystalEntityRenderState, float f, CallbackInfo info) {
      this.last = endCrystalEntity;
   }

   @Inject(
      method = {"render(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/render/entity/model/EndCrystalEntityModel;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;II)V",
   shift = Shift.AFTER
)}
   )
   private void setAnglesHook(EndCrystalEntityRenderState endCrystalEntityRenderState, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, CallbackInfo info) {
      if (!ChamsRenderer.rendering) {
         boolean valid = ChamsModule.getInstance().isValid(this.last);
         ((IModel)this.field_53187).cancelModel(valid);
         if (ChamsModule.getInstance().isEnabled() && valid) {
            int fillColor = ChamsModule.getInstance().getFillColor(this.last).getRGB();
            int lineColor = ChamsModule.getInstance().getLineColor(this.last).getRGB();
            if (ChamsModule.getInstance().isShining()) {
               int shineColor = ChamsModule.getInstance().getShineColor(this.last).getRGB();
               Layers.QUADS_GLINT.method_23516();
               VertexConsumerProvider provider = MinecraftClient.getInstance().getBufferBuilders().getEffectVertexConsumers();
               VertexConsumer consumer = ItemRenderer.getArmorGlintConsumer(provider, Layers.QUADS_GLINT, false);
               this.field_53187.method_62100(matrixStack, consumer, i, OverlayTexture.DEFAULT_UV, shineColor);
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
      method = {"render(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V"
)
   )
   private void hookScale(MatrixStack instance, float x, float y, float z) {
      float scale = ModelsModule.INSTANCE.isEnabled() ? ModelsModule.INSTANCE.getCrystalScale(this.last.endCrystalAge) : 1.0F;
      instance.scale(2.0F * scale, 2.0F * scale, 2.0F * scale);
   }
}
