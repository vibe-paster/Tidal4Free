package net.tidal.client.impl.module.movement;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FireworksComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.screen.ScreenHandler;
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
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.impl.event.render.CameraEvent;
import net.tidal.client.impl.interact.ItemInteraction;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.client.impl.inventory.SilentSwapType;
import net.tidal.client.impl.rotation.RotationUtil;
import net.tidal.eventbus.annotation.EventListener;

public class FakeFlyModule extends Toggleable {
   private static final int CHEST_SLOT_ID = 6;
   Config<Boolean> grimInventory = (new BooleanConfig.Builder("Inventory")).setDescription("Allows using fireworks from anywhere in the inventory, not just the hotbar").setDefaultValue(true).build();
   Config<Float> grimSafetyMargin = (new NumberConfig.Builder("SafetyMargin")).setMin(0.0F).setMax(2.0F).setDefaultValue(0.2F).setFormat("s").setDescription("How much earlier (in seconds) to use the next firework, to cover ping variance").build();
   Config<Integer> grimPacketGap = (new NumberConfig.Builder("PacketGap")).setMin(1).setMax(100).setDefaultValue(20).setFormat(" ticks").setDescription("While holding still and not flip-flopping, only sends one movement packet this often instead of every tick").build();
   Config<Float> grimTurnSpeed = (new NumberConfig.Builder("TurnSpeed")).setMin(1.0F).setMax(180.0F).setDefaultValue(25.0F).setFormat("°/t").setDescription("Maximum rotation change per tick - lower feels smoother but turns slower to react").build();
   Config<GrimFlipFlopMode> grimFlipFlopMode;
   private boolean grimStill;
   private int grimStillTicks;
   private float grimFlipBaseYaw;
   private boolean grimFlipToggle;
   private boolean grimHasFirework;
   private long grimFireworkUsedAtMs;
   private double grimLastFireworkDurationSeconds;
   private boolean grimFreeLookInitialized;
   private float grimFreeYaw;
   private float grimFreePitch;

   public FakeFlyModule() {
      super("FakeFly", "Starts gliding using an elytra from the inventory, then flies it with GrimControl-style steering", GuiCategory.MOVEMENT);
      this.grimFlipFlopMode = (new EnumConfig.Builder<GrimFlipFlopMode>("FlipFlopMode")).setValues(FakeFlyModule.GrimFlipFlopMode.values()).setDefaultValue(FakeFlyModule.GrimFlipFlopMode.FULL).setDescription("How to hold position while no movement key is held - Full flip-flops rotation and keeps boosting so the server always sees small, real, per-tick movement (safest); WithFirework only does that while a firework is available, otherwise just falls; None never flip-flops, only suppresses packets, which can build up a large unreported drift").build();
      this.grimLastFireworkDurationSeconds = (double)-1.0F;
   }

   public void onDisable() {
      this.resetGrimControl();
   }

   @EventListener
   public void onMouse(MouseEvent event) {
      if (!this.checkNull() && mc.player.method_6128()) {
         event.cancel();
         this.initGrimFreeLook();
         this.grimFreeYaw += (float)event.getCursorDeltaX() * 0.15F;
         this.grimFreePitch += (float)event.getCursorDeltaY() * 0.15F;
         this.grimFreePitch = MathHelper.clamp(this.grimFreePitch, -90.0F, 90.0F);
      }
   }

   @EventListener
   public void onCameraRotation(CameraEvent.Rotation event) {
      if (!this.checkNull() && mc.player.method_6128()) {
         this.initGrimFreeLook();
         event.cancel();
         event.setYaw(this.grimFreeYaw);
         event.setPitch(this.grimFreePitch);
      }
   }

   private void initGrimFreeLook() {
      if (!this.grimFreeLookInitialized) {
         this.grimFreeYaw = mc.player.method_36454();
         this.grimFreePitch = mc.player.method_36455();
         this.grimFreeLookInitialized = true;
      }
   }

   @EventListener
   public void onPacketOutbound(PacketEvent.Outbound event) {
      if (!this.checkNull() && event.getPacket() instanceof PlayerMoveC2SPacket) {
         if (this.shouldSuppressGrimPacket()) {
            event.cancel();
         }

      }
   }

   @EventListener
   public void onTick(TickEvent.Pre event) {
      if (!this.checkNull()) {
         if (!mc.player.method_6128()) {
            this.resetGrimControl();
            this.tryStartGliding();
         } else {
            this.tickGrimControl();
         }
      }
   }

   private void tryStartGliding() {
      if (!mc.player.method_24828() && mc.player.method_6118(EquipmentSlot.CHEST).getItem() != Items.ELYTRA) {
         int elytraSlot = InventoryUtil.getInventorySlot(Items.ELYTRA).getSlot();
         if (elytraSlot != -1) {
            ScreenHandler handler = mc.player.field_7498;
            int elytraPacketSlot = InventoryUtil.getPacketSlotIndex(handler, elytraSlot);
            this.swapChestSlot(handler, elytraPacketSlot);
            this.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
            this.swapChestSlot(handler, elytraPacketSlot);
         }
      }
   }

   private void swapChestSlot(ScreenHandler handler, int otherPacketSlot) {
      Managers.INVENTORY.pickupSlot(handler, 6);
      Managers.INVENTORY.pickupSlot(handler, otherPacketSlot);
      Managers.INVENTORY.pickupSlot(handler, 6);
   }

   private void resetGrimControl() {
      this.grimStill = false;
      this.grimStillTicks = 0;
      this.grimHasFirework = false;
      this.grimFireworkUsedAtMs = 0L;
      this.grimLastFireworkDurationSeconds = (double)-1.0F;
      this.grimFreeLookInitialized = false;
   }

   private void tickGrimControl() {
      Vec3d move = this.grimMovementInput();
      boolean prevStill = this.grimStill;
      this.grimStill = move.lengthSquared() < 1.0E-4;
      if (this.grimStill && !prevStill) {
         this.grimFlipBaseYaw = mc.player.method_36454();
         this.grimFlipToggle = false;
      }

      boolean flipFlopping = true;
      if (this.grimStill) {
         this.grimHasFirework = mc.player.method_6047().isOf(Items.FIREWORK_ROCKET) || mc.player.method_6079().isOf(Items.FIREWORK_ROCKET);
         boolean var10000;
         switch (((GrimFlipFlopMode)this.grimFlipFlopMode.getValue()).ordinal()) {
            case 0 -> var10000 = true;
            case 1 -> var10000 = this.grimHasFirework;
            case 2 -> var10000 = false;
            default -> throw new MatchException((String)null, (Throwable)null);
         }

         flipFlopping = var10000;
      }

      this.grimStillTicks = this.grimStill ? this.grimStillTicks + 1 : 0;
      if (!this.grimStill || flipFlopping) {
         this.tryUseGrimFirework();
      }

      if (this.grimStill) {
         if (flipFlopping) {
            float targetYaw = this.grimFlipToggle ? this.grimFlipBaseYaw + 180.0F : this.grimFlipBaseYaw;
            this.applyGrimRotation(targetYaw, 0.0F);
            this.grimFlipToggle = !this.grimFlipToggle;
         }
      } else {
         if (prevStill && !this.grimHasFirework) {
            mc.player.method_18799(Vec3d.ZERO);
         }

         Vec3d eyePos = mc.player.method_33571();
         float[] rots = RotationUtil.getRotationsTo(eyePos, eyePos.add(move));
         this.applyGrimRotation(rots[0], rots[1]);
      }

   }

   private boolean shouldSuppressGrimPacket() {
      if (!this.grimStill) {
         return false;
      } else {
         boolean var10000;
         switch (((GrimFlipFlopMode)this.grimFlipFlopMode.getValue()).ordinal()) {
            case 0 -> var10000 = true;
            case 1 -> var10000 = this.grimHasFirework;
            case 2 -> var10000 = false;
            default -> throw new MatchException((String)null, (Throwable)null);
         }

         boolean flipFlopping = var10000;
         if (flipFlopping) {
            return false;
         } else {
            return this.grimStillTicks % Math.max(1, (Integer)this.grimPacketGap.getValue()) != 0;
         }
      }
   }

   private Vec3d grimMovementInput() {
      float yaw = mc.player.method_36454();
      Vec3d move = Vec3d.ZERO;
      if (mc.options.forwardKey.isPressed()) {
         move = move.add(fromYaw(yaw));
      }

      if (mc.options.backKey.isPressed()) {
         move = move.add(fromYaw(yaw + 180.0F));
      }

      if (mc.options.leftKey.isPressed()) {
         move = move.add(fromYaw(yaw - 90.0F));
      }

      if (mc.options.rightKey.isPressed()) {
         move = move.add(fromYaw(yaw + 90.0F));
      }

      if (mc.options.jumpKey.isPressed()) {
         move = move.add((double)0.0F, (double)1.0F, (double)0.0F);
      }

      if (mc.options.sneakKey.isPressed()) {
         move = move.add((double)0.0F, (double)-1.0F, (double)0.0F);
      }

      return move;
   }

   private static Vec3d fromYaw(float yaw) {
      double rad = Math.toRadians((double)yaw);
      return new Vec3d(-Math.sin(rad), (double)0.0F, Math.cos(rad));
   }

   private void applyGrimRotation(float targetYaw, float targetPitch) {
      float maxStep = (Float)this.grimTurnSpeed.getValue();
      float currentYaw = mc.player.method_36454();
      float currentPitch = mc.player.method_36455();
      float yawDelta = MathHelper.clamp(MathHelper.subtractAngles(currentYaw, targetYaw), -maxStep, maxStep);
      float pitchDelta = MathHelper.clamp(targetPitch - currentPitch, -maxStep, maxStep);
      mc.player.method_36456(currentYaw + yawDelta);
      mc.player.method_36457(currentPitch + pitchDelta);
   }

   private void tryUseGrimFirework() {
      double elapsedSeconds = (double)(System.currentTimeMillis() - this.grimFireworkUsedAtMs) / (double)1000.0F;
      double useAtSeconds = this.grimLastFireworkDurationSeconds < (double)0.0F ? (double)0.0F : this.grimLastFireworkDurationSeconds - (double)(Float)this.grimSafetyMargin.getValue();
      if (this.grimFireworkUsedAtMs == 0L || !(elapsedSeconds < useAtSeconds)) {
         SilentSwapType swapType = (Boolean)this.grimInventory.getValue() ? SilentSwapType.INVENTORY : SilentSwapType.HOTBAR;
         int slot = InventoryUtil.getItemSlot(Items.FIREWORK_ROCKET, swapType);
         if (slot != -1) {
            ItemStack stack = mc.player.method_31548().method_5438(slot);
            FireworksComponent fireworks = (FireworksComponent)stack.method_57824(DataComponentTypes.FIREWORKS);
            int flightDuration = fireworks != null ? fireworks.flightDuration() : 1;
            this.grimLastFireworkDurationSeconds = (double)flightDuration * (double)0.5F + (double)0.5F;
            if (Managers.INVENTORY.startSwap(slot, swapType)) {
               Managers.INTERACT.interactItem(new ItemInteraction(Items.FIREWORK_ROCKET, Hand.MAIN_HAND, true));
               Managers.INVENTORY.endSwap(swapType);
            }

            this.grimFireworkUsedAtMs = System.currentTimeMillis();
         }
      }
   }

   private static enum GrimFlipFlopMode {
      FULL,
      WITH_FIREWORK,
      NONE;

      // $FF: synthetic method
      private static GrimFlipFlopMode[] $values() {
         return new GrimFlipFlopMode[]{FULL, WITH_FIREWORK, NONE};
      }
   }
}
