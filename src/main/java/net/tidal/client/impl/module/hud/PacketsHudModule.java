package net.tidal.client.impl.module.hud;

import net.minecraft.util.Formatting;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.impl.module.impl.hud.DynamicEntry;
import net.tidal.client.impl.module.impl.hud.DynamicHudModule;
import net.tidal.client.util.math.PerSecond;
import net.tidal.eventbus.annotation.EventListener;

public class PacketsHudModule extends DynamicHudModule {
   private final PerSecond incoming = new PerSecond();
   private final PerSecond outgoing = new PerSecond();

   public PacketsHudModule() {
      super("Packets", "Displays the incoming and outgoing packets", 200, 275);
   }

   public void loadEntries() {
      this.getHudEntries().add(new DynamicEntry(this, this::getPacketsText, () -> true));
   }

   @EventListener
   public void onPacketInbound(PacketEvent.Inbound event) {
      this.incoming.count();
   }

   @EventListener
   public void onPacketOutbound(PacketEvent.Outbound event) {
      this.outgoing.count();
   }

   public String getPacketsText() {
      return String.format("Packets " + String.valueOf(Formatting.WHITE) + "%s<-%s", this.outgoing.getPerSecond(), this.incoming.getPerSecond());
   }
}
