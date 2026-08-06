package net.tidal.client.impl.module.render;

import lombok.Generated;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.option.GameOptions;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.MouseEvent;
import net.tidal.client.impl.event.WorldEvent;
import net.tidal.client.impl.event.entity.PlayerVecEvent;
import net.tidal.client.impl.event.render.CameraEvent;
import net.tidal.client.impl.event.render.RenderPlayerThirdPersonEvent;
import net.tidal.client.impl.event.render.item.RenderHeldItemEvent;
import net.tidal.client.impl.rotation.ClientRotationEvent;
import net.tidal.client.impl.rotation.RotationUtil;
import net.tidal.client.util.world.RaytraceUtil;
import net.tidal.eventbus.annotation.EventListener;

public class FreecamModule extends Toggleable {
   public static FreecamModule INSTANCE;
   Config<Float> speedConfig = (new NumberConfig.Builder("Speed")).setMin(0.1F).setMax(10.0F).setDefaultValue(5.0F).setDescription("The camera move speed").build();
   Config<Interact> interactConfig;
   Config<Boolean> rotateConfig;
   private Vec3d position;
   private Vec3d lastPosition;
   private float yaw;
   private float pitch;

   public FreecamModule() {
      super("Freecam", "Look around freely", GuiCategory.RENDER);
      this.interactConfig = (new EnumConfig.Builder<Interact>("Interact")).setValues(FreecamModule.Interact.values()).setDefaultValue(FreecamModule.Interact.CAMERA).setDescription("Where to interact from").build();
      this.rotateConfig = (new BooleanConfig.Builder("Rotate")).setDescription("Rotates the player before interacting").setVisible(() -> this.interactConfig.getValue() == FreecamModule.Interact.CAMERA).setDefaultValue(false).build();
      INSTANCE = this;
   }

   protected void onEnable() {
      if (this.checkNull()) {
         this.disable();
      } else {
         this.position = mc.gameRenderer.getCamera().getPos();
         this.lastPosition = this.position;
         this.yaw = mc.player.method_36454();
         this.pitch = mc.player.method_36455();
         mc.player.input = new FreecamKeyboardInput(mc.options);
      }
   }

   protected void onDisable() {
      if (!this.checkNull()) {
         mc.player.input = new KeyboardInput(mc.options);
      }
   }

   @EventListener
   public void onWorldDisconnect(WorldEvent.Disconnect event) {
      this.disable();
   }

   @EventListener
   public void onCameraPosition(CameraEvent.Position event) {
      Vec3d pos = this.lastPosition.lerp(this.position, (double)event.getTickDelta());
      event.cancel();
      event.setX(pos.x);
      event.setY(pos.y);
      event.setZ(pos.z);
   }

   @EventListener
   public void onCameraRotation(CameraEvent.Rotation event) {
      event.cancel();
      event.setYaw(this.yaw);
      event.setPitch(this.pitch);
   }

   @EventListener
   public void onMouseUpdate(MouseEvent event) {
      event.cancel();
      this.changeLookDirection(event.getCursorDeltaX(), event.getCursorDeltaY());
   }

   @EventListener
   public void onEntityCameraPosition(PlayerVecEvent.Camera event) {
      if (this.interactConfig.getValue() == FreecamModule.Interact.CAMERA) {
         event.cancel();
         event.setVec(this.position);
      }

   }

   @EventListener
   public void onEntityRotation(PlayerVecEvent.Rotation event) {
      if (this.interactConfig.getValue() == FreecamModule.Interact.CAMERA) {
         event.cancel();
         event.setVec(RotationUtil.getRotationVector(this.yaw, this.pitch));
      }

   }

   @EventListener
   public void onRenderPlayerThirdPerson(RenderPlayerThirdPersonEvent event) {
      event.cancel();
   }

   @EventListener
   public void onClientRotation(ClientRotationEvent event) {
      if (!event.isCanceled()) {
         if ((Boolean)this.rotateConfig.getValue()) {
            float[] currentAngles = new float[]{this.yaw, this.pitch};
            Vec3d eyePos = this.position;
            HitResult result = RaytraceUtil.raycast(mc.player.method_55754(), eyePos, currentAngles);
            if (result instanceof BlockHitResult) {
               BlockHitResult blockResult = (BlockHitResult)result;
               float[] newAngles = RotationUtil.getRotationsTo(mc.player.method_33571(), blockResult.getBlockPos().toCenterPos());
               event.cancel();
               event.setYaw(newAngles[0]);
               event.setPitch(newAngles[1]);
            }
         }

      }
   }

   @EventListener
   public void onRenderHeldItem(RenderHeldItemEvent.Pre event) {
      event.cancel();
   }

   private float getMovementMultiplier(boolean positive, boolean negative) {
      if (positive == negative) {
         return 0.0F;
      } else {
         return positive ? 1.0F : -1.0F;
      }
   }

   private Vec2f handleVanillaMotion(float speed, float forward, float strafe) {
      if (forward == 0.0F && strafe == 0.0F) {
         return Vec2f.ZERO;
      } else {
         if (forward != 0.0F && strafe != 0.0F) {
            forward *= (float)Math.sin((Math.PI / 4D));
            strafe *= (float)Math.cos((Math.PI / 4D));
         }

         return new Vec2f((float)((double)(forward * speed) * -Math.sin(Math.toRadians((double)this.yaw)) + (double)(strafe * speed) * Math.cos(Math.toRadians((double)this.yaw))), (float)((double)(forward * speed) * Math.cos(Math.toRadians((double)this.yaw)) - (double)(strafe * speed) * -Math.sin(Math.toRadians((double)this.yaw))));
      }
   }

   private void changeLookDirection(double cursorDeltaX, double cursorDeltaY) {
      float f = (float)cursorDeltaY * 0.15F;
      float g = (float)cursorDeltaX * 0.15F;
      this.pitch += f;
      this.yaw += g;
      this.pitch = MathHelper.clamp(this.pitch, -90.0F, 90.0F);
   }

   @Generated
   public Config<Float> getSpeedConfig() {
      return this.speedConfig;
   }

   @Generated
   public Config<Interact> getInteractConfig() {
      return this.interactConfig;
   }

   @Generated
   public Config<Boolean> getRotateConfig() {
      return this.rotateConfig;
   }

   @Generated
   public Vec3d getPosition() {
      return this.position;
   }

   @Generated
   public Vec3d getLastPosition() {
      return this.lastPosition;
   }

   @Generated
   public float getYaw() {
      return this.yaw;
   }

   @Generated
   public float getPitch() {
      return this.pitch;
   }

   public static enum Interact {
      PLAYER,
      CAMERA;

      // $FF: synthetic method
      private static Interact[] $values() {
         return new Interact[]{PLAYER, CAMERA};
      }
   }

   public class FreecamKeyboardInput extends KeyboardInput {
      private final GameOptions options;

      public FreecamKeyboardInput(GameOptions options) {
         super(options);
         this.options = options;
      }

      public void method_3129() {
         this.unset();
         float speed = (Float)FreecamModule.this.speedConfig.getValue() / 10.0F;
         float fakeMovementForward = FreecamModule.this.getMovementMultiplier(this.options.forwardKey.isPressed(), this.options.backKey.isPressed());
         float fakeMovementSideways = FreecamModule.this.getMovementMultiplier(this.options.leftKey.isPressed(), this.options.rightKey.isPressed());
         Vec2f dir = FreecamModule.this.handleVanillaMotion(speed, fakeMovementForward, fakeMovementSideways);
         float y = 0.0F;
         if (this.options.jumpKey.isPressed()) {
            y += speed;
         } else if (this.options.sneakKey.isPressed()) {
            y -= speed;
         }

         FreecamModule.this.lastPosition = FreecamModule.this.position;
         FreecamModule.this.position = FreecamModule.this.position.add((double)dir.x, (double)y, (double)dir.y);
      }

      private void unset() {
         this.field_54155 = new PlayerInput(false, false, false, false, false, false, false);
         this.field_3905 = 0.0F;
         this.field_3907 = 0.0F;
      }
   }
}
