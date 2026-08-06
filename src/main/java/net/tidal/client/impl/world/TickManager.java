package net.tidal.client.impl.world;

import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.tidal.client.api.GenericFeature;
import net.tidal.client.impl.event.WorldEvent;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.util.math.QueueAverage;
import net.tidal.eventbus.EventBus;
import net.tidal.eventbus.annotation.EventListener;

public class TickManager extends GenericFeature {
   private final QueueAverage ticks = new QueueAverage(20);
   private long lastUpdate;

   public TickManager() {
      super("Ticks");
      EventBus.INSTANCE.subscribe(this);
   }

   @EventListener
   public void onDisconnect(WorldEvent.Disconnect event) {
      this.ticks.clear();
   }

   @EventListener
   public void onPacketInbound(PacketEvent.Inbound event) {
      if (!this.checkNull()) {
         if (event.getPacket() instanceof WorldTimeUpdateS2CPacket) {
            float last = 20000.0F / (float)(System.currentTimeMillis() - this.lastUpdate);
            this.ticks.add((double)last);
            this.lastUpdate = System.currentTimeMillis();
         }

      }
   }

   public int getSize() {
      return this.ticks.size();
   }

   public double getAverageTPS() {
      return this.ticks.average();
   }

   public double getLatestTPS() {
      return this.ticks.latest();
   }
}
