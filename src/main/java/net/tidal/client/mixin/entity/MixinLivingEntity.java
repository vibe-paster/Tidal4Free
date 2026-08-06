package net.tidal.client.mixin.entity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.registry.tag.TagKey;
import net.tidal.client.impl.event.entity.ClimbEvent;
import net.tidal.client.impl.event.entity.DeathProtectionEvent;
import net.tidal.client.impl.event.entity.HandSwingDurationEvent;
import net.tidal.client.impl.event.entity.JumpDelayEvent;
import net.tidal.client.impl.event.entity.PlayerJumpEvent;
import net.tidal.client.impl.event.entity.StepHeightEvent;
import net.tidal.client.impl.imixin.ILivingEntity;
import net.tidal.eventbus.EventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({LivingEntity.class})
public abstract class MixinLivingEntity implements ILivingEntity {
   @Shadow
   private int field_6228;

   @Accessor("leaningPitch")
   public abstract void setLeaningPitch(float var1);

   @Accessor("lastLeaningPitch")
   public abstract void setLastLeaningPitch(float var1);

   @Inject(
      method = {"jump"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void hookJumpPre(CallbackInfo ci) {
      if (this == MinecraftClient.getInstance().player) {
         PlayerJumpEvent.Pre event = new PlayerJumpEvent.Pre();
         EventBus.INSTANCE.dispatch(event);
         if (event.isCanceled()) {
            ci.cancel();
         }
      }

   }

   @Inject(
      method = {"jump"},
      at = {@At("TAIL")}
   )
   private void hookJumpPost(CallbackInfo ci) {
      if (this == MinecraftClient.getInstance().player) {
         PlayerJumpEvent.Post event = new PlayerJumpEvent.Post();
         EventBus.INSTANCE.dispatch(event);
      }

   }

   @ModifyExpressionValue(
      method = {"jump"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/entity/LivingEntity;getYaw()F"
)}
   )
   private float hookJumpYaw(float original) {
      if (this == MinecraftClient.getInstance().player) {
         PlayerJumpEvent.Yaw event = new PlayerJumpEvent.Yaw(original);
         EventBus.INSTANCE.dispatch(event);
         if (event.isCanceled()) {
            return event.getYaw();
         }
      }

      return original;
   }

   @Inject(
      method = {"tickMovement"},
      at = {@At("HEAD")}
   )
   private void hookTickMovement(CallbackInfo ci) {
      if (this == MinecraftClient.getInstance().player) {
         JumpDelayEvent jumpDelayEvent = new JumpDelayEvent();
         EventBus.INSTANCE.dispatch(jumpDelayEvent);
         if (jumpDelayEvent.isCanceled()) {
            this.field_6228 = 0;
         }
      }

   }

   @Inject(
      method = {"getStepHeight"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void hookGetStepHeight(CallbackInfoReturnable<Float> cir) {
      if (this == MinecraftClient.getInstance().player) {
         StepHeightEvent stepHeightEvent = new StepHeightEvent();
         EventBus.INSTANCE.dispatch(stepHeightEvent);
         if (stepHeightEvent.isCancelable()) {
            cir.cancel();
            cir.setReturnValue(stepHeightEvent.getStepHeight());
         }
      }

   }

   @Inject(
      method = {"getHandSwingDuration"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void hookGetHandSwingDuration(CallbackInfoReturnable<Integer> cir) {
      HandSwingDurationEvent swingSpeedEvent = new HandSwingDurationEvent();
      EventBus.INSTANCE.dispatch(swingSpeedEvent);
      if (swingSpeedEvent.isCanceled()) {
         cir.cancel();
         cir.setReturnValue(swingSpeedEvent.getSwingDuration());
      }

   }

   @Redirect(
      method = {"isClimbing"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/block/BlockState;isIn(Lnet/minecraft/registry/tag/TagKey;)Z"
)
   )
   private boolean hookIsClimbing(BlockState instance, TagKey<Block> tagKey) {
      ClimbEvent event = new ClimbEvent(instance.method_26204());
      EventBus.INSTANCE.dispatch(event);
      return event.isCanceled() ? false : instance.method_26164(tagKey);
   }

   @Inject(
      method = {"tryUseDeathProtector"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void hookTryUseDeathProtector(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
      if (this == MinecraftClient.getInstance().player) {
         DeathProtectionEvent deathProtectionEvent = new DeathProtectionEvent();
         EventBus.INSTANCE.dispatch(deathProtectionEvent);
         if (deathProtectionEvent.isCanceled()) {
            cir.cancel();
         }
      }

   }
}
