package net.tidal.client.mixin.render.item;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.tidal.client.impl.event.render.item.RenderHandEvent;
import net.tidal.client.impl.event.render.item.RenderHeldItemEvent;
import net.tidal.client.impl.event.render.item.SwingAnimFactorEvent;
import net.tidal.eventbus.EventBus;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({HeldItemRenderer.class})
public class MixinHeldItemRenderer {
   @Shadow
   @Final
   private MinecraftClient field_4050;
   @Shadow
   private ItemStack field_4047;
   @Shadow
   private float field_4043;

   @ModifyArg(
      method = {"updateHeldItems"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/util/math/MathHelper;clamp(FFF)F",
   ordinal = 2
),
      index = 0
   )
   private float renderFirstPersonItemHook_HandProgressMainhand(float value) {
      RenderHeldItemEvent.EquipProgress event = new RenderHeldItemEvent.EquipProgress(Hand.MAIN_HAND, value);
      EventBus.INSTANCE.dispatch(event);
      return event.isCanceled() ? value - event.getHeight() : value;
   }

   @ModifyArg(
      method = {"updateHeldItems"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/util/math/MathHelper;clamp(FFF)F",
   ordinal = 3
),
      index = 0
   )
   private float renderFirstPersonItemHook_HandProgressOffhand(float value) {
      RenderHeldItemEvent.EquipProgress event = new RenderHeldItemEvent.EquipProgress(Hand.OFF_HAND, value);
      EventBus.INSTANCE.dispatch(event);
      return event.isCanceled() ? value - event.getHeight() : value;
   }

   @ModifyVariable(
      method = {"renderFirstPersonItem"},
      at = @At("HEAD"),
      ordinal = 2,
      argsOnly = true
   )
   private float renderFirstPersonItemHook_SwingProgress(float value, @Local(argsOnly = true) Hand hand) {
      RenderHeldItemEvent.HandSwing event = new RenderHeldItemEvent.HandSwing(hand, value);
      EventBus.INSTANCE.dispatch(event);
      return event.isCanceled() ? value + event.getSwingProgress() : value;
   }

   @Inject(
      method = {"renderFirstPersonItem"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/util/math/MatrixStack;push()V",
   shift = Shift.AFTER
)}
   )
   private void renderItemHook(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo info) {
      RenderHeldItemEvent.Scaling event = new RenderHeldItemEvent.Scaling(matrices);
      EventBus.INSTANCE.dispatch(event);
   }

   @Inject(
      method = {"renderFirstPersonItem"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"
)}
   )
   private void hookRenderItem(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
      RenderHeldItemEvent.Size renderHeldItemEvent = new RenderHeldItemEvent.Size(matrices);
      EventBus.INSTANCE.dispatch(renderHeldItemEvent);
   }

   @Inject(
      method = {"renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V"},
      at = {@At("HEAD")}
   )
   private void renderFirstPersonItemHook(float tickDelta, MatrixStack matrices, VertexConsumerProvider.Immediate vertexConsumers, ClientPlayerEntity player, int light, CallbackInfo info) {
      RenderHeldItemEvent.Translation event = new RenderHeldItemEvent.Translation(matrices);
      EventBus.INSTANCE.dispatch(event);
   }

   @WrapOperation(
      method = {"renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"
)}
   )
   private void hookRenderItem(HeldItemRenderer instance, AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, Operation<Void> original) {
      RenderHandEvent event = new RenderHandEvent(vertexConsumers);
      EventBus.INSTANCE.dispatch(event);
      original.call(new Object[]{instance, player, tickDelta, pitch, hand, swingProgress, item, equipProgress, matrices, event.isCanceled() ? event.getVertexConsumerProvider() : vertexConsumers, light});
   }

   @Inject(
      method = {"renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V"},
      at = {@At("TAIL")}
   )
   private void hookRenderItemPost(float tickDelta, MatrixStack matrices, VertexConsumerProvider.Immediate vertexConsumers, ClientPlayerEntity player, int light, CallbackInfo ci) {
      RenderHandEvent.Post event = new RenderHandEvent.Post();
      EventBus.INSTANCE.dispatch(event);
   }

   @Inject(
      method = {"applyEatOrDrinkTransformation"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onApplyEatOrDrinkTransformation(MatrixStack matrices, float tickDelta, Arm arm, ItemStack stack, PlayerEntity player, CallbackInfo ci) {
      RenderHeldItemEvent.Eating renderHeldItemEvent = new RenderHeldItemEvent.Eating();
      EventBus.INSTANCE.dispatch(renderHeldItemEvent);
      if (renderHeldItemEvent.isCanceled()) {
         ci.cancel();
         float var10 = (float)this.field_4050.player.method_6014() - tickDelta + 1.0F;
         float var11 = var10 / (float)stack.getMaxUseTime(player);
         if (var11 < 0.8F) {
            float var9 = MathHelper.abs(MathHelper.cos(var10 / (float)renderHeldItemEvent.getDuration() * (float)Math.PI) * 0.1F);
            matrices.translate(0.0F, var9 * renderHeldItemEvent.getFactorY(), 0.0F);
         }

         float var13 = 1.0F - (float)Math.pow((double)var11, (double)27.0F);
         int var12 = arm == Arm.RIGHT ? 1 : -1;
         matrices.translate(var13 * 0.6F * (float)var12, var13 * -0.5F, var13 * 0.0F);
         matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)var12 * var13 * 90.0F));
         matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(var13 * 10.0F));
         matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)var12 * var13 * 30.0F));
      }

   }

   @Redirect(
      method = {"updateHeldItems"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/network/ClientPlayerEntity;getAttackCooldownProgress(F)F"
)
   )
   private float hookUpdateHeldItems(ClientPlayerEntity instance, float v) {
      SwingAnimFactorEvent animFactorEvent = new SwingAnimFactorEvent();
      EventBus.INSTANCE.dispatch(animFactorEvent);
      return animFactorEvent.isCanceled() ? 1.0F : instance.method_7261(v);
   }
}
