package net.tidal.client.impl.module.movement;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.MouseEvent;
import net.tidal.client.impl.event.entity.player.TravelEvent;
import net.tidal.client.impl.event.render.CameraEvent;
import net.tidal.client.impl.interact.ItemInteraction;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.client.impl.inventory.SilentSwapType;
import net.tidal.client.impl.module.combat.AutoArmorModule;
import net.tidal.client.impl.rotation.ClientRotationEvent;
import net.tidal.client.mixin.entity.projectile.AccessorFireworkRocketEntity;
import net.tidal.eventbus.annotation.EventListener;

public class ElytraFlyModule extends Toggleable {
   Config<Mode> mode;
   Config<Double> hSpeed;
   Config<Double> vSpeed;
   Config<Float> pitch;
   Config<GrimRocketMode> grimRocketMode;
   Config<Integer> grimRocketDelay;
   Config<Integer> grimRetryDelay;
   Config<Boolean> grimOffhand;
   Config<GrimSteerMode> grimSteerMode;
   Config<Float> grimHoverPitch;
   Config<Float> grimGlidePitch;
   Config<Boolean> grimAutoSwap;
   private float cameraPitch;
   private long grimLastRocketMs;
   private long grimRocketSuppressUntilMs;
   private boolean grimHopNextTick;
   private int grimAirTicks;
   private int grimNotGlidingRetryTicks;
   private int grimGlideRetriesThisLaunch;
   private boolean grimWasInWater;
   private boolean grimWaterLaunchArmed;
   private boolean grimWasFlying;
   private int grimIdleTickPhase;
   private boolean grimSmoothPrimed;
   private float grimSmoothYaw;
   private float grimSmoothPitch;
   private static final int GRIM_NOT_GLIDING_RETRY_PERIOD = 5;
   private static final int GRIM_MAX_GLIDE_RETRIES = 2;

   public ElytraFlyModule() {
      super("ElytraFly", "Fly while wearing elytra", GuiCategory.MOVEMENT);
      this.mode = (new EnumConfig.Builder<Mode>("Mode")).setValues(ElytraFlyModule.Mode.values()).setDefaultValue(ElytraFlyModule.Mode.CONTROL).build();
      this.hSpeed = (new NumberConfig.Builder("H-Speed")).setMin(0.1).setMax((double)10.0F).setDefaultValue((double)2.5F).build();
      this.vSpeed = (new NumberConfig.Builder("V-Speed")).setMin(0.1).setMax((double)5.0F).setDefaultValue((double)1.0F).build();
      this.pitch = (new NumberConfig.Builder("Pitch")).setMin(70.0F).setMax(90.0F).setDefaultValue(80.0F).build();
      this.grimRocketMode = (new EnumConfig.Builder<GrimRocketMode>("RocketMode")).setValues(ElytraFlyModule.GrimRocketMode.values()).setDefaultValue(ElytraFlyModule.GrimRocketMode.AUTOMATIC).setDescription("When to fire rockets").setVisible(() -> this.mode.getValue() == ElytraFlyModule.Mode.GRIM_CONTROL).build();
      this.grimRocketDelay = (new NumberConfig.Builder("RocketDelay")).setMin(100).setMax(10000).setDefaultValue(2250).setFormat("ms").setDescription("Fixed delay between rockets").setVisible(() -> this.mode.getValue() == ElytraFlyModule.Mode.GRIM_CONTROL && this.grimRocketMode.getValue() == ElytraFlyModule.GrimRocketMode.STATIC).build();
      this.grimRetryDelay = (new NumberConfig.Builder("RetryDelay")).setMin(50).setMax(5000).setDefaultValue(200).setFormat("ms").setDescription("Delay before retrying rockets").setVisible(() -> this.mode.getValue() == ElytraFlyModule.Mode.GRIM_CONTROL).build();
      this.grimOffhand = (new BooleanConfig.Builder("Offhand")).setDescription("Uses rockets from the offhand").setVisible(() -> this.mode.getValue() == ElytraFlyModule.Mode.GRIM_CONTROL).setDefaultValue(true).build();
      this.grimSteerMode = (new EnumConfig.Builder<GrimSteerMode>("SteerMode")).setValues(ElytraFlyModule.GrimSteerMode.values()).setDefaultValue(ElytraFlyModule.GrimSteerMode.SNAP).setDescription("Flight rotation control mode").setVisible(() -> this.mode.getValue() == ElytraFlyModule.Mode.GRIM_CONTROL).build();
      this.grimHoverPitch = (new NumberConfig.Builder("HoverPitch")).setMin(-10.0F).setMax(10.0F).setDefaultValue(-1.1F).setDescription("Hover pitch when no movement keys are pressed").setVisible(() -> this.mode.getValue() == ElytraFlyModule.Mode.GRIM_CONTROL).build();
      this.grimGlidePitch = (new NumberConfig.Builder("GlidePitch")).setMin(-10.0F).setMax(10.0F).setDefaultValue(-1.1F).setDescription("Pitch angle when gliding without jump or sneak").setVisible(() -> this.mode.getValue() == ElytraFlyModule.Mode.GRIM_CONTROL).build();
      this.grimAutoSwap = (new BooleanConfig.Builder("AutoSwap")).setDescription("Auto-equips elytra on takeoff and chestplate on landing").setVisible(() -> this.mode.getValue() == ElytraFlyModule.Mode.GRIM_CONTROL).setDefaultValue(true).build();
   }

   public void onEnable() {
      if (this.mode.getValue() == ElytraFlyModule.Mode.GRIM_CONTROL && !this.checkNull() && mc.player.method_24828() && (Boolean)this.grimAutoSwap.getValue() && this.grimHasAnyRockets()) {
         this.grimEquipElytra();
         mc.player.method_6043();
         Vec3d vel = mc.player.method_18798();
         mc.player.method_18800(vel.x, vel.y + 0.1, vel.z);
      }
   }

   public void onDisable() {
      this.resetGrimControl();
   }

   @EventListener
   public void onMouse(MouseEvent event) {
      if (this.mode.getValue() == ElytraFlyModule.Mode.BOUNCE) {
         event.cancel();
         float f = (float)event.getCursorDeltaY() * 0.15F;
         float g = (float)event.getCursorDeltaX() * 0.15F;
         this.cameraPitch += f;
         mc.player.method_36456(mc.player.method_36454() + g);
         this.cameraPitch = MathHelper.clamp(this.cameraPitch, -90.0F, 90.0F);
      }

   }

   @EventListener
   public void onRotation(ClientRotationEvent event) {
      if (!this.checkNull() && mc.player.method_6128()) {
         if (this.mode.getValue() == ElytraFlyModule.Mode.BOUNCE) {
            mc.player.method_36457((Float)this.pitch.getValue());
            event.cancel();
            event.setPitch((Float)this.pitch.getValue());
         }

      }
   }

   @EventListener
   public void onCameraRotation(CameraEvent.Rotation event) {
      if (this.mode.getValue() == ElytraFlyModule.Mode.BOUNCE) {
         event.cancel();
         event.setPitch(this.cameraPitch);
      }

   }

   @EventListener
   public void onTravel_Pre(TravelEvent.Pre event) {
      if (!this.checkNull()) {
         switch (((Mode)this.mode.getValue()).ordinal()) {
            case 0:
               if (!mc.player.method_6128()) {
                  return;
               }

               event.cancel();
               double forward = (double)mc.player.input.movementForward;
               double sideways = (double)mc.player.input.movementSideways;
               double velocityX = (double)0.0F;
               double velocityY = (double)0.0F;
               double velocityZ = (double)0.0F;
               if (forward != (double)0.0F || sideways != (double)0.0F) {
                  float yaw = Managers.ROTATION.hasClientRotation() ? Managers.ROTATION.getClientRotation().getYaw() : mc.player.method_36454();
                  double rad = Math.toRadians((double)(yaw + 90.0F));
                  double cos = Math.cos(rad);
                  double sin = Math.sin(rad);
                  double speed = (Double)this.hSpeed.getValue();
                  velocityX = forward * speed * cos + sideways * speed * sin;
                  velocityZ = forward * speed * sin - sideways * speed * cos;
               }

               if (mc.options.jumpKey.isPressed()) {
                  velocityY = (Double)this.vSpeed.getValue();
               } else if (mc.options.sneakKey.isPressed()) {
                  velocityY = -(Double)this.vSpeed.getValue();
               }

               Vec3d velocity = new Vec3d(velocityX, velocityY, velocityZ);
               mc.player.method_18799(velocity);
               mc.player.method_5784(MovementType.SELF, velocity);
               break;
            case 1:
               if (!mc.player.method_6128()) {
                  this.sendPacket(new ClientCommandC2SPacket(mc.player, net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode.START_FALL_FLYING));
                  mc.player.method_23669();
               }

               if (this.canSprint()) {
                  mc.player.method_5728(true);
               }

               if (mc.player.method_24828()) {
                  mc.player.method_6043();
               }
               break;
            case 2:
               this.tickGrimControl();
         }

      }
   }

   private boolean canSprint() {
      return !mc.player.method_5715() && !mc.player.isRiding() && !mc.player.method_5799() && !mc.player.method_5771() && !mc.player.method_21754() && !mc.player.method_6059(StatusEffects.BLINDNESS) && (float)mc.player.method_7344().getFoodLevel() > 6.0F;
   }

   private void resetGrimControl() {
      this.grimLastRocketMs = 0L;
      this.grimRocketSuppressUntilMs = 0L;
      this.grimHopNextTick = false;
      this.grimAirTicks = 0;
      this.grimNotGlidingRetryTicks = 0;
      this.grimGlideRetriesThisLaunch = 0;
      this.grimWasInWater = false;
      this.grimWaterLaunchArmed = false;
      this.grimWasFlying = false;
      this.grimIdleTickPhase = 0;
      this.grimSmoothPrimed = false;
   }

   private void tickGrimControl() {
      if (!this.grimHasAnyRockets()) {
         this.grimWasFlying = mc.player.method_6128();
      } else {
         boolean flying = mc.player.method_6128();
         if ((Boolean)this.grimAutoSwap.getValue()) {
            if (flying && !this.grimWasFlying) {
               this.grimEquipElytra();
            } else if (!flying && this.grimWasFlying && mc.player.method_6118(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
               this.grimEquipChestplate();
            }
         }

         this.grimWasFlying = flying;
         this.grimTickElytra();
      }
   }

   private void grimTickElytra() {
      if (mc.player.method_24828()) {
         this.grimAirTicks = 0;
         this.grimNotGlidingRetryTicks = 0;
         this.grimGlideRetriesThisLaunch = 0;
         this.grimRocketSuppressUntilMs = 0L;
         if (!(Boolean)this.grimAutoSwap.getValue() && !mc.player.method_6118(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
            this.grimHopNextTick = false;
         } else if (!this.grimHopNextTick) {
            this.sendPacket(new ClientCommandC2SPacket(mc.player, net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode.START_FALL_FLYING));
            this.grimHopNextTick = true;
         } else {
            this.grimHopNextTick = false;
            this.grimEquipElytra();
            mc.player.method_6043();
            Vec3d vel = mc.player.method_18798();
            mc.player.method_18800(vel.x, vel.y + 0.1, vel.z);
            this.grimStartGlideAndBoost();
         }
      } else {
         this.grimHopNextTick = false;
         ++this.grimAirTicks;
         boolean water = mc.player.method_5799() || mc.player.method_5771();
         if (water && mc.player.method_18376() != EntityPose.GLIDING) {
            this.grimWasInWater = true;
            this.grimNotGlidingRetryTicks = 0;
            if (this.grimShouldRocket()) {
               this.grimFireRocket();
            }

            this.grimTickControl();
         } else if (this.grimWasInWater && !water) {
            this.grimWasInWater = false;
            this.grimGlideRetriesThisLaunch = 0;
            this.grimNotGlidingRetryTicks = 0;
            if (this.grimWaterLaunchArmed) {
               this.grimWaterLaunchArmed = false;
               this.grimStartGlideAndBoost();
               this.grimTickControl();
            } else {
               this.grimRequestGlide();
               if (this.grimShouldRocket()) {
                  this.grimFireRocket();
               }

               this.grimTickControl();
            }
         } else {
            if (this.grimAirTicks == 1) {
               this.grimGlideRetriesThisLaunch = 0;
               this.grimRequestGlide();
            } else if (this.grimAirTicks == 11 && mc.player.method_18376() != EntityPose.GLIDING && this.grimGlideRetriesThisLaunch < 2) {
               ++this.grimGlideRetriesThisLaunch;
               this.grimRequestGlide();
            } else if (mc.player.method_18376() != EntityPose.GLIDING) {
               if (this.grimGlideRetriesThisLaunch < 2 && ++this.grimNotGlidingRetryTicks >= 5) {
                  this.grimNotGlidingRetryTicks = 0;
                  ++this.grimGlideRetriesThisLaunch;
                  this.grimRequestGlide();
               }
            } else {
               this.grimNotGlidingRetryTicks = 0;
            }

            if (this.grimShouldRocket()) {
               this.grimFireRocket();
            }

            this.grimTickControl();
         }
      }
   }

   private boolean grimCanGlideNow() {
      return !mc.player.method_24828() && !mc.player.method_5799() && !mc.player.method_5771();
   }

   private void grimRequestGlide() {
      if (this.grimCanGlideNow()) {
         this.sendPacket(new ClientCommandC2SPacket(mc.player, net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode.START_FALL_FLYING));
         mc.player.method_23669();
      }
   }

   private void grimStartGlideAndBoost() {
      if (!this.grimCanGlideNow()) {
         this.grimWaterLaunchArmed = true;
      } else {
         this.grimRequestGlide();
         this.grimAirTicks = 1;
         this.grimRocketSuppressUntilMs = 0L;
         if (!this.grimHasActiveRocket()) {
            this.grimFireRocket();
         }

      }
   }

   private void grimTickControl() {
      if (mc.player.method_6128() && !mc.player.method_24828()) {
         boolean pressJump = mc.options.jumpKey.isPressed();
         boolean pressSneak = mc.options.sneakKey.isPressed();
         boolean pressW = mc.options.forwardKey.isPressed();
         boolean pressA = mc.options.leftKey.isPressed();
         boolean pressS = mc.options.backKey.isPressed();
         boolean pressD = mc.options.rightKey.isPressed();
         boolean anyKey = pressJump || pressSneak || pressW || pressA || pressS || pressD;
         float yawBase = mc.player.method_36454();
         float dirX = 0.0F;
         float dirZ = 0.0F;
         if (pressW) {
            ++dirZ;
         }

         if (pressS) {
            --dirZ;
         }

         if (pressA) {
            --dirX;
         }

         if (pressD) {
            ++dirX;
         }

         boolean hasHorizontal = dirX != 0.0F || dirZ != 0.0F;
         if (!anyKey) {
            boolean lookBack = this.grimIdleTickPhase++ % 2 == 1;
            float yaw = lookBack ? MathHelper.wrapDegrees(yawBase + 180.0F) : yawBase;
            this.grimSmoothPrimed = false;
            this.grimApplyRotation(yaw, (Float)this.grimHoverPitch.getValue());
         } else {
            this.grimIdleTickPhase = 0;
            float targetPitch = pressJump ? (hasHorizontal ? -45.0F : -90.0F) : (pressSneak ? (hasHorizontal ? 45.0F : 90.0F) : (Float)this.grimGlidePitch.getValue());
            float targetYaw = yawBase;
            if (hasHorizontal) {
               double angle = Math.toDegrees(Math.atan2((double)dirX, (double)dirZ));
               targetYaw = MathHelper.wrapDegrees(yawBase + (float)angle);
            }

            if (this.grimSteerMode.getValue() == ElytraFlyModule.GrimSteerMode.SMOOTH) {
               if (!this.grimSmoothPrimed) {
                  this.grimSmoothYaw = yawBase;
                  this.grimSmoothPitch = mc.player.method_36455();
                  this.grimSmoothPrimed = true;
               }

               this.grimSmoothYaw = MathHelper.wrapDegrees(MathHelper.lerpAngleDegrees(0.35F, this.grimSmoothYaw, targetYaw));
               this.grimSmoothPitch = MathHelper.lerp(0.35F, this.grimSmoothPitch, targetPitch);
               targetYaw = this.grimSmoothYaw;
               targetPitch = this.grimSmoothPitch;
            } else {
               this.grimSmoothPrimed = false;
            }

            this.grimApplyRotation(targetYaw, targetPitch);
         }
      } else {
         this.grimIdleTickPhase = 0;
         this.grimSmoothPrimed = false;
      }
   }

   private void grimApplyRotation(float yaw, float pitch) {
      mc.player.method_36456(yaw);
      mc.player.method_36457(MathHelper.clamp(pitch, -90.0F, 90.0F));
   }

   private boolean grimHasActiveRocket() {
      for(Entity entity : mc.world.getEntities()) {
         if (entity instanceof FireworkRocketEntity rocket) {
            if (((AccessorFireworkRocketEntity)rocket).getShooter() == mc.player) {
               return true;
            }
         }
      }

      return false;
   }

   private boolean grimShouldRocket() {
      long now = System.currentTimeMillis();
      boolean water = mc.player.method_5799() || mc.player.method_5771();
      if (water && mc.player.method_18376() != EntityPose.GLIDING) {
         return false;
      } else if (now < this.grimRocketSuppressUntilMs) {
         return false;
      } else {
         long since = now - this.grimLastRocketMs;
         if (this.grimRocketMode.getValue() == ElytraFlyModule.GrimRocketMode.STATIC) {
            return since > (long)(Integer)this.grimRocketDelay.getValue();
         } else {
            return !this.grimHasActiveRocket() && since > (long)(Integer)this.grimRetryDelay.getValue();
         }
      }
   }

   private boolean grimHasAnyRockets() {
      return mc.player.method_6079().isOf(Items.FIREWORK_ROCKET) || InventoryUtil.getItemSlot(Items.FIREWORK_ROCKET, SilentSwapType.INVENTORY) != -1;
   }

   private void grimFireRocket() {
      if ((Boolean)this.grimOffhand.getValue() && mc.player.method_6079().isOf(Items.FIREWORK_ROCKET)) {
         this.grimLastRocketMs = System.currentTimeMillis();
         Managers.INTERACT.interactItem(new ItemInteraction(Items.FIREWORK_ROCKET, Hand.OFF_HAND, true));
         this.grimRocketSuppressUntilMs = System.currentTimeMillis() + (long)(Integer)this.grimRetryDelay.getValue();
      } else {
         int slot = InventoryUtil.getItemSlot(Items.FIREWORK_ROCKET, SilentSwapType.INVENTORY);
         if (slot != -1) {
            this.grimLastRocketMs = System.currentTimeMillis();
            if (Managers.INVENTORY.startSwap(slot, SilentSwapType.INVENTORY)) {
               Managers.INTERACT.interactItem(new ItemInteraction(Items.FIREWORK_ROCKET, Hand.MAIN_HAND, true));
               Managers.INVENTORY.endSwap(SilentSwapType.INVENTORY);
            }

            this.grimRocketSuppressUntilMs = System.currentTimeMillis() + (long)(Integer)this.grimRetryDelay.getValue();
         }
      }
   }

   private void grimEquipElytra() {
      if (!mc.player.method_6118(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
         int slot = InventoryUtil.getItemSlot(Items.ELYTRA, SilentSwapType.INVENTORY);
         if (slot != -1) {
            Managers.INVENTORY.swap(slot, 6);
         }
      }
   }

   private void grimEquipChestplate() {
      int slot = AutoArmorModule.INSTANCE.findArmor(EquipmentSlot.CHEST);
      if (slot != -1) {
         Managers.INVENTORY.swap(slot, 6);
      }
   }

   private static enum Mode {
      CONTROL,
      BOUNCE,
      GRIM_CONTROL;

      // $FF: synthetic method
      private static Mode[] $values() {
         return new Mode[]{CONTROL, BOUNCE, GRIM_CONTROL};
      }
   }

   private static enum GrimRocketMode {
      AUTOMATIC,
      STATIC;

      // $FF: synthetic method
      private static GrimRocketMode[] $values() {
         return new GrimRocketMode[]{AUTOMATIC, STATIC};
      }
   }

   private static enum GrimSteerMode {
      SMOOTH,
      SNAP;

      // $FF: synthetic method
      private static GrimSteerMode[] $values() {
         return new GrimSteerMode[]{SMOOTH, SNAP};
      }
   }
}
