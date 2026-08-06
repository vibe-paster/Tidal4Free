package net.tidal.client.impl.module.movement;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FireworksComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.ac.AntiCheatMode;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.interact.ItemInteraction;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.client.impl.module.client.AntiCheatModule;
import net.tidal.client.util.entity.PlayerUtil;
import net.tidal.eventbus.annotation.EventListener;

public class AutoFireworkModule extends Toggleable {
   Config<Float> targetSpeed = (new NumberConfig.Builder("Speed")).setMin(15.0F).setMax(58.0F).setDefaultValue(35.0F).setFormat("b/s").setDescription("The horizontal speed to maintain while gliding - the slowest setting still lets fireworks sustain level flight, the highest chains boosts as fast as possible").build();
   Config<Boolean> takeoffConfig = (new BooleanConfig.Builder("Takeoff")).setDescription("The moment you jump off the ground with elytra equipped, immediately starts gliding and uses a firework - the same boost ChestSwap's own AutoFirework option applies right after a swap, just triggered by jumping instead of by swapping").setDefaultValue(true).build();
   private boolean wasOnGround;
   private long lastFireworkUsedAtMs;
   private double lastFireworkDurationSeconds = (double)-1.0F;
   private static final double SAFETY_MARGIN_SECONDS = 0.15;

   public AutoFireworkModule() {
      super("AutoFirework", "Uses fireworks to hold a target speed while gliding", GuiCategory.MOVEMENT);
   }

   public void onDisable() {
      this.wasOnGround = false;
      this.lastFireworkUsedAtMs = 0L;
      this.lastFireworkDurationSeconds = (double)-1.0F;
   }

   @EventListener
   public void onTick(TickEvent.Post event) {
      if (!this.checkNull()) {
         boolean onGround = mc.player.method_24828();
         boolean elytraEquipped = mc.player.method_6118(EquipmentSlot.CHEST).getItem() == Items.ELYTRA;
         if ((Boolean)this.takeoffConfig.getValue() && elytraEquipped && !mc.player.method_6128() && this.wasOnGround && !onGround && mc.options.jumpKey.isPressed()) {
            this.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
            mc.player.method_23669();
            this.tryUseFirework();
         }

         this.wasOnGround = onGround;
         if (mc.player.method_6128()) {
            this.tryMaintainSpeed();
         }

      }
   }

   private void tryMaintainSpeed() {
      Vec3d velocity = mc.player.method_18798();
      double horizontalSpeed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z) * (double)20.0F;
      if (!(horizontalSpeed >= (double)(Float)this.targetSpeed.getValue())) {
         this.tryUseFirework();
      }
   }

   private void tryUseFirework() {
      if (!PlayerUtil.isEatingOrAttemptingToEat(mc.player) || AntiCheatModule.INSTANCE.getMode() != AntiCheatMode.TWO_B_TWO_T) {
         double elapsedSeconds = (double)(System.currentTimeMillis() - this.lastFireworkUsedAtMs) / (double)1000.0F;
         double useAtSeconds = this.lastFireworkDurationSeconds < (double)0.0F ? (double)0.0F : this.lastFireworkDurationSeconds - 0.15;
         if (this.lastFireworkUsedAtMs == 0L || !(elapsedSeconds < useAtSeconds)) {
            int slot = InventoryUtil.getItemSlot(Items.FIREWORK_ROCKET);
            if (slot != -1) {
               ItemStack stack = mc.player.method_31548().method_5438(slot);
               FireworksComponent fireworks = (FireworksComponent)stack.method_57824(DataComponentTypes.FIREWORKS);
               int flightDuration = fireworks != null ? fireworks.flightDuration() : 1;
               this.lastFireworkDurationSeconds = (double)flightDuration * (double)0.5F + (double)0.5F;
               if (Managers.INVENTORY.startSwap(slot)) {
                  Managers.INTERACT.interactItem(new ItemInteraction(Items.FIREWORK_ROCKET, Hand.MAIN_HAND, true));
                  Managers.INVENTORY.endSwap();
               }

               this.lastFireworkUsedAtMs = System.currentTimeMillis();
            }
         }
      }
   }
}
