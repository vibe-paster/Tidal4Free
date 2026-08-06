package net.tidal.client.impl.rotation;

import java.util.List;
import lombok.Generated;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.tidal.client.impl.event.entity.PlayerJumpEvent;
import net.tidal.client.impl.event.entity.PlayerVelocityEvent;
import net.tidal.client.impl.event.entity.player.TravelEvent;
import net.tidal.client.impl.event.input.PlayerInputEvent;
import net.tidal.client.impl.event.network.InteractItemEvent;
import net.tidal.client.impl.event.network.MovementPacketsEvent;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.impl.event.network.PlayerUpdateEvent;
import net.tidal.client.impl.event.network.RotationUpdateEvent;
import net.tidal.client.impl.event.render.entity.PlayerTransformsEvent;
import net.tidal.client.impl.module.client.RotationsModule;
import net.tidal.client.impl.network.NetworkHandler;
import net.tidal.client.impl.render.animation.Smoother;
import net.tidal.eventbus.EventBus;
import net.tidal.eventbus.annotation.EventListener;

public class RotationManager extends NetworkHandler {
   private final RotationsModule rotationsConfig;
   private Rotation clientRotation;
   private final RotationHandler handler;
   private final MovementCorrection moveFix;
   private final Rotation serverRotation;
   private Rotation preJumpRotation;
   private final Smoother yawAnim;
   private final Smoother pitchAnim;
   private static final List<Item> PROJECTILE_ITEMS;
   private String motionRequestId;
   private Rotation motionTarget;
   private float motionYawSpeed;
   private float motionPitchSpeed;
   private static final float MOTION_TURN_SPEED = 360.0F;
   private static final float MOTION_EASE = 1.0F;
   private static final float MOTION_SETTLE_THRESHOLD = 5.0F;
   private static final float MOTION_JITTER_MIN = 1.25F;
   private static final float MOTION_JITTER_MAX = 2.5F;

   public RotationManager() {
      super("Rotations");
      this.rotationsConfig = RotationsModule.INSTANCE;
      this.yawAnim = new Smoother();
      this.pitchAnim = new Smoother();
      this.handler = new RotationHandler();
      this.moveFix = new MovementCorrection();
      this.serverRotation = new Rotation(0.0F, 0.0F);
      EventBus.INSTANCE.subscribe(this);
   }

   @EventListener
   public void onRotationUpdate(RotationUpdateEvent event) {
      Rotation rotationUpdate = new Rotation(event.getYaw(), event.getPitch());
      if (!(Boolean)this.rotationsConfig.getNoServerRotate().getValue()) {
         this.setClientRotation(rotationUpdate);
      }

      this.serverRotation.setYaw(rotationUpdate.getYaw());
      this.serverRotation.setPitch(rotationUpdate.getPitch());
   }

   @EventListener
   public void onJumpPre(PlayerJumpEvent.Pre event) {
      if (this.rotationsConfig.getMoveFixConfig().getValue() != RotationsModule.MoveFix.OFF) {
         this.preJumpRotation = new Rotation(mc.player);
         if (this.hasClientRotation()) {
            this.clientRotation.applyToPlayer();
         }
      }

   }

   @EventListener
   public void onJumpPost(PlayerJumpEvent.Post event) {
      if (this.rotationsConfig.getMoveFixConfig().getValue() != RotationsModule.MoveFix.OFF) {
         this.preJumpRotation.applyToPlayer();
      }

   }

   @EventListener
   public void onPlayerVelocity(PlayerVelocityEvent event) {
      if (this.hasClientRotation() && this.rotationsConfig.getMoveFixConfig().getValue() != RotationsModule.MoveFix.OFF) {
         event.cancel();
         event.setYaw(this.clientRotation.getYaw());
      }

   }

   @EventListener
   public void onPlayerInput(PlayerInputEvent event) {
      if (!this.checkNull() && this.hasClientRotation() && this.rotationsConfig.getMoveFixConfig().getValue() != RotationsModule.MoveFix.OFF) {
         float deltaYaw = mc.player.method_36454() - this.clientRotation.getYaw();
         Vec2f corrected = this.moveFix.correctMovement(deltaYaw, event.getMovementForward(), event.getMovementSideways());
         event.cancel();
         event.setMovementForward(corrected.y);
         event.setMovementSideways(corrected.x);
      }

   }

   @EventListener
   public void onPacketOutbound(PacketEvent.Outbound event) {
      if (!this.checkNull()) {
         Packet var3 = event.getPacket();
         if (var3 instanceof PlayerMoveC2SPacket) {
            PlayerMoveC2SPacket packet = (PlayerMoveC2SPacket)var3;
            if (packet.changesLook()) {
               this.serverRotation.setYaw(packet.getYaw(0.0F));
               this.serverRotation.setPitch(packet.getPitch(0.0F));
            }
         }

      }
   }

   @EventListener(
      priority = Integer.MIN_VALUE
   )
   public void onUpdatePre(PlayerUpdateEvent.PrePacket event) {
      if (this.hasClientRotation()) {
         this.handler.applyRotations(mc.player);
      }

   }

   @EventListener(
      priority = Integer.MAX_VALUE
   )
   public void onUpdatePost(PlayerUpdateEvent.Post event) {
      this.handler.revertRotations(mc.player);
   }

   @EventListener(
      priority = Integer.MIN_VALUE
   )
   public void onUpdatePre(PlayerUpdateEvent.Pre event) {
      Rotation playerRotation = new Rotation(mc.player);
      ClientRotationEvent rotationEvent = new ClientRotationEvent(playerRotation);
      EventBus.INSTANCE.dispatch(rotationEvent);
      if (rotationEvent.isCanceled()) {
         this.setClientRotation(rotationEvent.getRotation());
      } else if (this.hasClientRotation() && this.motionRequestId == null) {
         this.handler.resetRotations(playerRotation, 1.0F);
      }

   }

   @EventListener
   public void onInteractItem(InteractItemEvent.Pre event) {
      if (PROJECTILE_ITEMS.contains(event.getItem()) && this.hasClientRotation()) {
         if ((Boolean)this.rotationsConfig.getItemFixConfig().getValue()) {
            this.setSilentRotation(new Rotation(mc.player));
         } else {
            this.handler.applyRotations(mc.player);
         }

      }
   }

   @EventListener
   public void onInteractItem(InteractItemEvent.Post event) {
      if ((Boolean)this.rotationsConfig.getItemFixConfig().getValue() && this.hasClientRotation()) {
         this.resetSilentRotation();
      } else {
         this.handler.revertRotations(mc.player);
      }

   }

   @EventListener
   public void onMovementPackets(MovementPacketsEvent.Update event) {
      if ((Boolean)this.rotationsConfig.getTickSyncConfig().getValue()) {
         event.cancel();
      }

   }

   @EventListener
   public void onMovementPackets(MovementPacketsEvent.Send event) {
      if ((Boolean)this.rotationsConfig.getLookSyncConfig().getValue()) {
         Packet var4 = event.getPacket();
         if (var4 instanceof PlayerMoveC2SPacket.PositionAndOnGround) {
            PlayerMoveC2SPacket.PositionAndOnGround posGround = (PlayerMoveC2SPacket.PositionAndOnGround)var4;
            event.cancel();
            event.setPacket(new PlayerMoveC2SPacket.Full(posGround.method_12269((double)0.0F), posGround.method_12268((double)0.0F), posGround.method_12274((double)0.0F), mc.player.method_36454(), mc.player.method_36455(), mc.player.method_24828(), mc.player.field_5976));
         } else {
            var4 = event.getPacket();
            if (var4 instanceof PlayerMoveC2SPacket.LookAndOnGround) {
               PlayerMoveC2SPacket.LookAndOnGround lookGround = (PlayerMoveC2SPacket.LookAndOnGround)var4;
               event.cancel();
               event.setPacket(new PlayerMoveC2SPacket.Full(mc.player.method_23317(), mc.player.method_23318(), mc.player.method_23321(), lookGround.method_12271(0.0F), lookGround.method_12270(0.0F), mc.player.method_24828(), mc.player.field_5976));
            }
         }
      }

   }

   @EventListener
   public void onTravelPre(TravelEvent.Pre event) {
      if ((Boolean)this.rotationsConfig.getFixTravel().getValue() && this.hasClientRotation()) {
         this.handler.applyRotations(mc.player);
      }

   }

   @EventListener
   public void onTravelPost(TravelEvent.Post event) {
      if ((Boolean)this.rotationsConfig.getFixTravel().getValue()) {
         this.handler.revertRotations(mc.player);
      }

   }

   @EventListener
   public void onPlayerTransforms(PlayerTransformsEvent event) {
      if ((Boolean)this.rotationsConfig.getRenderRotationsConfig().getValue()) {
         float yaw = MathHelper.wrapDegrees(this.serverRotation.getYaw());
         float delta = event.getTickDelta() * 0.05F;
         float renderYaw = (float)this.yawAnim.smooth((double)yaw, (double)5.0F, (double)delta);
         float renderPitch = (float)this.pitchAnim.smooth((double)this.serverRotation.getPitch(), (double)5.0F, (double)delta);
         event.cancel();
         event.setYaw(renderYaw);
         event.setPitch(renderPitch);
      }

   }

   public void setSilentRotation(Rotation rotation) {
      if (!(Math.abs(this.serverRotation.getYaw() - rotation.getYaw()) < 0.01F) || !(Math.abs(this.serverRotation.getPitch() - rotation.getPitch()) < 0.01F)) {
         float jitter = (float)((Math.random() * (double)2.0F - (double)1.0F) * (double)0.001F);
         float jitteredPitch = MathHelper.clamp(rotation.getPitch() + jitter, -90.0F, 90.0F);
         this.sendPacket(new PlayerMoveC2SPacket.Full(mc.player.method_23317(), mc.player.method_23318(), mc.player.method_23321(), rotation.getYaw(), jitteredPitch, mc.player.method_24828(), mc.player.field_5976));
      }
   }

   public void resetSilentRotation() {
      Rotation playerRotation = this.hasClientRotation() ? this.clientRotation : new Rotation(mc.player);
      this.setSilentRotation(playerRotation);
   }

   public void requestMotionRotation(String id, float targetYaw, float targetPitch) {
      this.requestMotionRotation(id, targetYaw, targetPitch, 360.0F, 1.0F, true);
   }

   public void requestMotionRotation(String id, float targetYaw, float targetPitch, float turnSpeed, float ease) {
      this.requestMotionRotation(id, targetYaw, targetPitch, turnSpeed, ease, true);
   }

   public void requestMotionRotation(String id, float targetYaw, float targetPitch, float turnSpeed, float ease, boolean jitter) {
      if (!id.equals(this.motionRequestId)) {
         this.motionRequestId = id;
         this.motionYawSpeed = 0.0F;
         this.motionPitchSpeed = 0.0F;
      }

      this.motionTarget = new Rotation(targetYaw, targetPitch);
      Rotation current = this.hasClientRotation() ? this.clientRotation : new Rotation(mc.player);
      float yawDiff = MathHelper.wrapDegrees(targetYaw - current.getYaw());
      float pitchDiff = targetPitch - current.getPitch();
      this.motionYawSpeed = lerp(this.motionYawSpeed, yawDiff, ease);
      this.motionPitchSpeed = lerp(this.motionPitchSpeed, pitchDiff, ease);
      float clampedYawSpeed = MathHelper.clamp(this.motionYawSpeed, -turnSpeed, turnSpeed);
      float clampedPitchSpeed = MathHelper.clamp(this.motionPitchSpeed, -turnSpeed, turnSpeed);
      float newYaw = current.getYaw() + clampedYawSpeed;
      float newPitch = current.getPitch() + clampedPitchSpeed;
      if (jitter) {
         float jitterYaw = 1.25F + (float)(Math.random() * (double)1.25F);
         float jitterPitch = 1.25F + (float)(Math.random() * (double)1.25F);
         newYaw += Math.random() < (double)0.5F ? -jitterYaw : jitterYaw;
         newPitch += Math.random() < (double)0.5F ? -jitterPitch : jitterPitch;
      }

      this.setClientRotation(new Rotation(newYaw, MathHelper.clamp(newPitch, -90.0F, 90.0F)));
   }

   public void withClientRotation(Runnable action) {
      boolean applied = this.hasClientRotation();
      if (applied) {
         this.handler.applyRotations(mc.player);
      }

      try {
         action.run();
      } finally {
         if (applied) {
            this.handler.revertRotations(mc.player);
         }

      }

   }

   public boolean isRotationSettled(String id) {
      return this.isRotationSettled(id, 5.0F);
   }

   public boolean isRotationSettled(String id, float threshold) {
      if (id.equals(this.motionRequestId) && this.motionTarget != null && this.hasClientRotation()) {
         float yawDiff = MathHelper.wrapDegrees(this.motionTarget.getYaw() - this.clientRotation.getYaw());
         float pitchDiff = this.motionTarget.getPitch() - this.clientRotation.getPitch();
         return Math.abs(yawDiff) <= threshold && Math.abs(pitchDiff) <= threshold;
      } else {
         return false;
      }
   }

   public void releaseMotionRotation(String id) {
      if (id.equals(this.motionRequestId)) {
         this.motionRequestId = null;
         this.motionTarget = null;
         this.motionYawSpeed = 0.0F;
         this.motionPitchSpeed = 0.0F;
         this.clearClientRotation();
      }

   }

   private static float lerp(float from, float to, float factor) {
      return from + (to - from) * factor;
   }

   public boolean isFacingYaw(float yaw) {
      float dyaw = MathHelper.wrapDegrees(this.serverRotation.getYaw() - yaw);
      return Math.abs(dyaw) <= 0.1F;
   }

   public boolean isFacingPitch(float pitch) {
      float p2 = MathHelper.clamp(pitch, -90.0F, 90.0F);
      return Math.abs(this.serverRotation.getPitch() - p2) <= 0.1F;
   }

   public boolean isFacing(float yaw, float pitch) {
      return this.isFacingYaw(yaw) && this.isFacingPitch(pitch);
   }

   public void clearClientRotation() {
      this.clientRotation = null;
   }

   public boolean hasClientRotation() {
      return this.clientRotation != null;
   }

   @Generated
   public RotationsModule getRotationsConfig() {
      return this.rotationsConfig;
   }

   @Generated
   public Rotation getClientRotation() {
      return this.clientRotation;
   }

   @Generated
   public RotationHandler getHandler() {
      return this.handler;
   }

   @Generated
   public MovementCorrection getMoveFix() {
      return this.moveFix;
   }

   @Generated
   public Rotation getServerRotation() {
      return this.serverRotation;
   }

   @Generated
   public Rotation getPreJumpRotation() {
      return this.preJumpRotation;
   }

   @Generated
   public Smoother getYawAnim() {
      return this.yawAnim;
   }

   @Generated
   public Smoother getPitchAnim() {
      return this.pitchAnim;
   }

   @Generated
   public String getMotionRequestId() {
      return this.motionRequestId;
   }

   @Generated
   public Rotation getMotionTarget() {
      return this.motionTarget;
   }

   @Generated
   public float getMotionYawSpeed() {
      return this.motionYawSpeed;
   }

   @Generated
   public float getMotionPitchSpeed() {
      return this.motionPitchSpeed;
   }

   @Generated
   public void setClientRotation(Rotation clientRotation) {
      this.clientRotation = clientRotation;
   }

   @Generated
   public void setPreJumpRotation(Rotation preJumpRotation) {
      this.preJumpRotation = preJumpRotation;
   }

   @Generated
   public void setMotionRequestId(String motionRequestId) {
      this.motionRequestId = motionRequestId;
   }

   @Generated
   public void setMotionTarget(Rotation motionTarget) {
      this.motionTarget = motionTarget;
   }

   @Generated
   public void setMotionYawSpeed(float motionYawSpeed) {
      this.motionYawSpeed = motionYawSpeed;
   }

   @Generated
   public void setMotionPitchSpeed(float motionPitchSpeed) {
      this.motionPitchSpeed = motionPitchSpeed;
   }

   static {
      PROJECTILE_ITEMS = List.of(Items.SNOWBALL, Items.EGG, Items.ENDER_PEARL, Items.EXPERIENCE_BOTTLE, Items.SPLASH_POTION, Items.LINGERING_POTION, Items.WIND_CHARGE, Items.FIRE_CHARGE);
   }
}
