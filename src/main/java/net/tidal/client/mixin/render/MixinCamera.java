package net.tidal.client.mixin.render;

import net.minecraft.client.render.Camera;
import net.tidal.client.impl.event.render.CameraClipEvent;
import net.tidal.client.impl.event.render.CameraEvent;
import net.tidal.client.impl.imixin.ICamera;
import net.tidal.eventbus.EventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Camera.class})
public abstract class MixinCamera implements ICamera {
   @Shadow
   private float field_47549;

   @Shadow
   protected abstract void method_19327(double var1, double var3, double var5);

   @Shadow
   protected abstract void method_19325(float var1, float var2);

   @Accessor("cameraY")
   public abstract float getCameraY();

   @Accessor("lastCameraY")
   public abstract float getLastCameraY();

   @Redirect(
      method = {"update"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/render/Camera;setPos(DDD)V"
)
   )
   private void hookUpdatePosition(Camera instance, double x, double y, double z) {
      CameraEvent.Position cameraPositionEvent = new CameraEvent.Position(x, y, z, this.field_47549);
      EventBus.INSTANCE.dispatch(cameraPositionEvent);
      if (cameraPositionEvent.isCanceled()) {
         this.method_19327(cameraPositionEvent.getX(), cameraPositionEvent.getY(), cameraPositionEvent.getZ());
      } else {
         this.method_19327(x, y, z);
      }
   }

   @Redirect(
      method = {"update"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V"
)
   )
   private void hookUpdateRotation(Camera instance, float yaw, float pitch) {
      CameraEvent.Rotation cameraRotationEvent = new CameraEvent.Rotation(yaw, pitch, this.field_47549);
      EventBus.INSTANCE.dispatch(cameraRotationEvent);
      if (cameraRotationEvent.isCanceled()) {
         this.method_19325(cameraRotationEvent.getYaw(), cameraRotationEvent.getPitch());
      } else {
         this.method_19325(yaw, pitch);
      }
   }

   @Inject(
      method = {"clipToSpace"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void hookClipToSpace(float f, CallbackInfoReturnable<Float> cir) {
      CameraClipEvent cameraClipEvent = new CameraClipEvent();
      EventBus.INSTANCE.dispatch(cameraClipEvent);
      if (cameraClipEvent.isCanceled()) {
         cir.setReturnValue(cameraClipEvent.getDistance());
         cir.cancel();
      }

   }
}
