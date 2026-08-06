package net.tidal.client.impl.module.movement;

import net.minecraft.block.AbstractBlock;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.impl.event.network.PlayerUpdateEvent;
import net.tidal.client.impl.imixin.IPlayerMoveC2SPacket;
import net.tidal.client.impl.module.impl.MovementModule;
import net.tidal.client.util.text.Formatter;
import net.tidal.eventbus.annotation.EventListener;

public class FlightModule extends MovementModule {
   public static FlightModule INSTANCE;
   Config<FlightMode> modeConfig;
   Config<Float> speedConfig;
   Config<Float> vSpeedConfig;
   Config<AntiKick> antiKickConfig;
   private double speed;
   private double lastY;
   private boolean floating;
   private int floatingTicks;
   private boolean modifyY;

   public FlightModule() {
      super("Flight", "Fly like a bird", GuiCategory.MOVEMENT);
      this.modeConfig = (new EnumConfig.Builder<FlightMode>("Mode")).setValues(FlightModule.FlightMode.values()).setDefaultValue(FlightModule.FlightMode.NORMAL).build();
      this.speedConfig = (new NumberConfig.Builder("Speed")).setMin(0.1F).setMax(10.0F).setDefaultValue(2.5F).setDescription("Movement speed").build();
      this.vSpeedConfig = (new NumberConfig.Builder("Vertical")).setMin(0.1F).setMax(5.0F).setDefaultValue(1.0F).setDescription("Vertical movement speed").build();
      this.antiKickConfig = (new EnumConfig.Builder<AntiKick>("AntiKick")).setValues(FlightModule.AntiKick.values()).setDescription("Prevents getting kicked by vanilla flight detection").setDefaultValue(FlightModule.AntiKick.OFF).build();
      INSTANCE = this;
   }

   public String getModuleData() {
      return Formatter.formatEnum(this.modeConfig.getValue());
   }

   public void onEnable() {
      if (this.modeConfig.getValue() == FlightModule.FlightMode.VANILLA) {
         this.enableVanillaFly();
      }

      this.speed = (double)0.0F;
   }

   public void onDisable() {
      if (this.modeConfig.getValue() == FlightModule.FlightMode.VANILLA) {
         this.disableVanillaFly();
      }

      this.modifyY = false;
   }

   @EventListener
   public void onPlayerUpdate(PlayerUpdateEvent.Pre event) {
      this.speed = (double)(Float)this.speedConfig.getValue();
      if (((FlightMode)this.modeConfig.getValue()).equals(FlightModule.FlightMode.VANILLA)) {
         this.enableVanillaFly();
         mc.player.method_31549().setFlySpeed((float)(this.speed * (double)0.05F));
      } else {
         this.disableVanillaFly();
      }

      boolean stopVerticalMovement = false;
      if (this.floating) {
         ++this.floatingTicks;
         if (this.floatingTicks >= 20) {
            if (this.antiKickConfig.getValue() == FlightModule.AntiKick.PACKET) {
               this.modifyY = true;
            } else if (this.antiKickConfig.getValue() == FlightModule.AntiKick.NORMAL) {
               mc.player.method_5814(mc.player.method_23317(), mc.player.method_23318() - 0.0313, mc.player.method_23321());
               if (this.modeConfig.getValue() == FlightModule.FlightMode.VANILLA) {
                  this.disableVanillaFly();
                  this.setMotionY((double)0.0F);
                  stopVerticalMovement = true;
               }
            }

            this.floatingTicks = 0;
            this.floating = false;
         }
      }

      if (this.modeConfig.getValue() == FlightModule.FlightMode.NORMAL) {
         this.setMotionY((double)0.0F);
         if (mc.options.jumpKey.isPressed() && !stopVerticalMovement) {
            this.setMotionY((double)(Float)this.vSpeedConfig.getValue());
         } else if (mc.options.sneakKey.isPressed()) {
            this.setMotionY((double)(-(Float)this.vSpeedConfig.getValue()));
         }

         Vec2f strafeVec = this.strafe((Float)this.speedConfig.getValue());
         this.setMotionXZ((double)strafeVec.x, (double)strafeVec.y);
      }

   }

   @EventListener
   public void onPacketOutbound(PacketEvent.Outbound event) {
      if (!this.checkNull()) {
         Packet var3 = event.getPacket();
         if (var3 instanceof PlayerMoveC2SPacket) {
            PlayerMoveC2SPacket packet = (PlayerMoveC2SPacket)var3;
            if (this.antiKickConfig.getValue() != FlightModule.AntiKick.OFF) {
               double packetY = packet.getY(Double.NaN);
               if (!Double.isNaN(packetY)) {
                  if (this.modifyY) {
                     ((IPlayerMoveC2SPacket)packet).setY(this.lastY - 0.04);
                     this.modifyY = false;
                     return;
                  }

                  this.floating = this.floatingCheck(packet);
                  this.lastY = packetY;
                  return;
               }

               if (this.modifyY) {
                  PlayerMoveC2SPacket packet1 = (PlayerMoveC2SPacket)(packet.changesLook() ? new PlayerMoveC2SPacket.Full(mc.player.method_23317(), mc.player.method_23318() - 0.04, mc.player.method_23321(), mc.player.method_36454(), mc.player.method_36455(), packet.isOnGround(), mc.player.field_5976) : new PlayerMoveC2SPacket.PositionAndOnGround(mc.player.method_23317(), mc.player.method_23318() - 0.04, mc.player.method_23321(), packet.isOnGround(), mc.player.field_5976));
                  event.cancel();
                  this.sendQuietPacket(packet1);
                  this.modifyY = false;
               }
            }
         }

      }
   }

   private boolean floatingCheck(PlayerMoveC2SPacket packet) {
      double e = MathHelper.clamp(packet.getY(mc.player.method_23318()), (double)-2.0E7F, (double)2.0E7F);
      double s = e - this.lastY;
      return s >= (double)-0.03125F && !mc.player.field_36331 && this.isEntityOnAir(mc.player);
   }

   private boolean isEntityOnAir(Entity entity) {
      return entity.getWorld().method_29546(entity.method_5829().expand((double)0.0625F).stretch((double)0.0F, -0.55, (double)0.0F)).allMatch(AbstractBlock.AbstractBlockState::isAir);
   }

   private void enableVanillaFly() {
      mc.player.method_31549().allowFlying = true;
      mc.player.method_31549().flying = true;
   }

   private void disableVanillaFly() {
      if (!mc.player.method_7337()) {
         mc.player.method_31549().allowFlying = false;
      }

      mc.player.method_31549().flying = false;
      mc.player.method_31549().setFlySpeed(0.05F);
   }

   public static enum FlightMode {
      NORMAL,
      VANILLA;

      // $FF: synthetic method
      private static FlightMode[] $values() {
         return new FlightMode[]{NORMAL, VANILLA};
      }
   }

   public static enum AntiKick {
      NORMAL,
      PACKET,
      OFF;

      // $FF: synthetic method
      private static AntiKick[] $values() {
         return new AntiKick[]{NORMAL, PACKET, OFF};
      }
   }
}
