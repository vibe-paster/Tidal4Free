package net.tidal.client.impl.ac;

import lombok.Generated;
import net.minecraft.entity.player.PlayerPosition;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.tidal.client.api.GenericFeature;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.impl.module.client.AntiCheatModule;
import net.tidal.eventbus.EventBus;
import net.tidal.eventbus.annotation.EventListener;

public class AnticheatManager extends GenericFeature {
   private SetbackData lastSetback;

   public AntiCheatMode getMode() {
      return AntiCheatModule.INSTANCE.getMode();
   }

   public AnticheatManager() {
      super("Anticheat");
      EventBus.INSTANCE.subscribe(this);
   }

   @EventListener
   public void onPacketInbound(PacketEvent.Inbound event) {
      Packet var3 = event.getPacket();
      if (var3 instanceof PlayerPositionLookS2CPacket packet) {
         PlayerPosition position = packet.change();
         this.lastSetback = new SetbackData(position.position(), System.currentTimeMillis(), packet.teleportId());
      }

   }

   public boolean hasPassedSinceSetback(long timeMS) {
      return this.lastSetback != null && this.lastSetback.timeSince() >= timeMS;
   }

   @Generated
   public SetbackData getLastSetback() {
      return this.lastSetback;
   }
}
