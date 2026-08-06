package net.tidal.client.impl.event.network;

import lombok.Generated;
import net.minecraft.network.packet.Packet;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

public class MovementPacketsEvent extends Event {
   @Cancelable
   public static class Update extends MovementPacketsEvent {
   }

   @Cancelable
   public static class Send extends MovementPacketsEvent {
      private Packet<?> packet;

      public Send(Packet<?> packet) {
         this.packet = packet;
      }

      @Generated
      public Packet<?> getPacket() {
         return this.packet;
      }

      @Generated
      public void setPacket(Packet<?> packet) {
         this.packet = packet;
      }
   }
}
