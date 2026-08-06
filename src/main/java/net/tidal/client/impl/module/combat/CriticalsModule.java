package net.tidal.client.impl.module.combat;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.ac.AntiCheatMode;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.impl.imixin.IPlayerInteractEntityC2S;
import net.tidal.client.impl.module.combat.util.PhaseUtil;
import net.tidal.client.impl.module.impl.MovementModule;
import net.tidal.client.impl.rotation.Rotation;
import net.tidal.client.util.text.Formatter;
import net.tidal.eventbus.annotation.EventListener;

public class CriticalsModule extends MovementModule {
   Config<CritMode> modeConfig;
   private boolean postUpdateGround;

   public CriticalsModule() {
      super("Criticals", "Always land critical hits", GuiCategory.COMBAT);
      this.modeConfig = (new EnumConfig.Builder<CritMode>("Mode")).setValues(CriticalsModule.CritMode.values()).setDescription("The critical attack packet mode").setDefaultValue(CriticalsModule.CritMode.NCP).build();
   }

   public String getModuleData() {
      return Formatter.formatEnum(this.modeConfig.getValue());
   }

   public void onDisable() {
      this.postUpdateGround = false;
   }

   @EventListener
   public void onPacketOutbound(PacketEvent.Outbound event) {
      if (!this.checkNull() && mc.player.method_24828()) {
         Packet var3 = event.getPacket();
         if (var3 instanceof IPlayerInteractEntityC2S) {
            IPlayerInteractEntityC2S packet = (IPlayerInteractEntityC2S)var3;
            Entity attacked = packet.getEntity(mc.world);
            if (attacked == null || !attacked.isAlive() || !(attacked instanceof LivingEntity)) {
               return;
            }

            this.sendCritPackets();
         }

      }
   }

   @EventListener
   public void onPacketOutbound(PacketEvent.OutboundPost event) {
      if (!this.checkNull()) {
         if (event.getPacket() instanceof PlayerInteractEntityC2SPacket && this.postUpdateGround) {
            this.sendPacketInternal((double)0.0F, false);
            this.postUpdateGround = false;
         }

      }
   }

   public void sendCritPackets() {
      switch (((CritMode)this.modeConfig.getValue()).ordinal()) {
         case 0:
            this.sendPacketInternal((double)0.0625F, false);
            this.sendPacketInternal((double)0.0F, false);
            break;
         case 1:
            this.sendPacketInternal((double)1.1E-7F, false);
            this.sendPacketInternal((double)1.0E-8F, false);
            this.postUpdateGround = true;
            break;
         case 2:
            if (mc.player.input.movementForward != 0.0F || mc.player.input.movementSideways != 0.0F || !PhaseUtil.isInsideBlock(mc.player) || !PhaseUtil.isInsideWall(mc.player)) {
               return;
            }

            float offset = AntiCheatMode.GCD_DIVISOR;
            Rotation playerRotation = Managers.ROTATION.hasClientRotation() ? Managers.ROTATION.getClientRotation() : new Rotation(mc.player);
            this.sendRotatePacketInternal((double)0.0F, playerRotation.getYaw(), playerRotation.getPitch(), true);
            this.sendRotatePacketInternal((double)0.0625F, playerRotation.getYaw(), Math.clamp(playerRotation.getPitch() + offset, -90.0F, 90.0F), false);
            this.sendRotatePacketInternal((double)0.04535F, playerRotation.getYaw(), Math.clamp(playerRotation.getPitch() - offset, -90.0F, 90.0F), false);
      }

   }

   private void sendPacketInternal(double yOffset, boolean onGround) {
      this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(mc.player.method_23317(), mc.player.method_23318() + yOffset, mc.player.method_23321(), onGround, mc.player.field_5976));
   }

   private void sendRotatePacketInternal(double yOffset, float yaw, float pitch, boolean onGround) {
      this.sendPacket(new PlayerMoveC2SPacket.Full(mc.player.method_23317(), mc.player.method_23318() + yOffset, mc.player.method_23321(), yaw, pitch, onGround, mc.player.field_5976));
   }

   public static enum CritMode {
      NCP,
      STRICT_NCP,
      GRIM;

      // $FF: synthetic method
      private static CritMode[] $values() {
         return new CritMode[]{NCP, STRICT_NCP, GRIM};
      }
   }
}
