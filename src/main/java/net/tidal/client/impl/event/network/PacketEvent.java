package net.tidal.client.impl.event.network;

import lombok.Generated;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

public class PacketEvent extends Event {
   private final Packet<?> packet;

   @Generated
   public PacketEvent(Packet<?> packet) {
      this.packet = packet;
   }

   @Generated
   public Packet<?> getPacket() {
      return this.packet;
   }

   @Cancelable
   public static class Inbound extends PacketEvent {
      private final PacketListener packetListener;
      private final boolean isBundled;

      public Inbound(PacketListener packetListener, Packet<?> packet, boolean isBundled) {
         super(packet);
         this.packetListener = packetListener;
         this.isBundled = isBundled;
      }

      @Generated
      public PacketListener getPacketListener() {
         return this.packetListener;
      }

      @Generated
      public boolean isBundled() {
         return this.isBundled;
      }
   }

   @Cancelable
   public static class Outbound extends PacketEvent {
      public Outbound(Packet<?> packet) {
         super(packet);
      }
   }

   public static class InboundPost extends PacketEvent {
      public InboundPost(Packet<?> packet) {
         super(packet);
      }
   }

   public static class OutboundPost extends PacketEvent {
      public OutboundPost(Packet<?> packet) {
         super(packet);
      }
   }
}
