package net.tidal.client.mixin.render.entity.model;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.EndCrystalEntityRenderer;
import net.minecraft.client.render.entity.model.EndCrystalEntityModel;
import net.minecraft.client.render.entity.state.EndCrystalEntityRenderState;
import net.tidal.client.impl.module.render.ModelsModule;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({EndCrystalEntityModel.class})
public abstract class MixinEndCrystalEntityModel {
   @Shadow
   @Final
   public ModelPart field_52899;
   @Shadow
   @Final
   public ModelPart field_52900;
   @Shadow
   @Final
   public ModelPart field_52901;
   @Shadow
   @Final
   public ModelPart field_52902;

   @Inject(
      method = {"setAngles(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;)V"},
      at = {@At("TAIL")}
   )
   private void hookPartVisibility(EndCrystalEntityRenderState state, CallbackInfo ci) {
      if (ModelsModule.INSTANCE.isEnabled()) {
         if (ModelsModule.INSTANCE.isBottomHidden()) {
            this.field_52899.visible = false;
         }

         if (ModelsModule.INSTANCE.isOuterHidden()) {
            this.field_52900.visible = false;
         }

         if (ModelsModule.INSTANCE.isInnerHidden()) {
            this.field_52901.visible = false;
         }

         if (ModelsModule.INSTANCE.isCoreHidden()) {
            this.field_52902.visible = false;
         }

      }
   }

   @ModifyConstant(
      method = {"setAngles(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;)V"},
      constant = {@Constant(
   floatValue = 3.0F
)},
      require = 1
   )
   private float hookAngles(float constant) {
      return ModelsModule.INSTANCE.isEnabled() ? (Float)ModelsModule.INSTANCE.getCrystalSpin().getValue() * constant : constant;
   }

   @Redirect(
      method = {"setAngles(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;)V"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/render/entity/EndCrystalEntityRenderer;getYOffset(F)F"
)
   )
   private float hookYOffset(float f) {
      float baseline = -1.1F;
      if (ModelsModule.INSTANCE.isEnabled() && (Boolean)ModelsModule.INSTANCE.getCrystalBounce().getValue()) {
         float realOffset = EndCrystalEntityRenderer.getYOffset(f);
         float height = (Float)ModelsModule.INSTANCE.getCrystalBounceHeight().getValue();
         return -1.1F + (realOffset - -1.1F) * height;
      } else {
         return -1.1F;
      }
   }
}
