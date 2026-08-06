package net.tidal.client.impl.module.misc;

import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.eventbus.annotation.EventListener;

public class XCarryModule extends Toggleable {
   public XCarryModule() {
      super("XCarry", "Carry items in the crafting slots", GuiCategory.MISCELLANEOUS);
   }

   @EventListener
   public void onPacketOutbound(PacketEvent.Outbound event) {
      if (!this.checkNull()) {
         Packet var3 = event.getPacket();
         if (var3 instanceof CloseHandledScreenC2SPacket) {
            CloseHandledScreenC2SPacket packet = (CloseHandledScreenC2SPacket)var3;
            if (packet.getSyncId() == mc.player.field_7498.field_7763) {
               event.cancel();
            }
         }

      }
   }
}
