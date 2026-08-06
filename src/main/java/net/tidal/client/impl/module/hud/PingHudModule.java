package net.tidal.client.impl.module.hud;

import net.minecraft.util.Formatting;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.module.client.HeadlessMCModule;
import net.tidal.client.impl.module.client.LatencyModule;
import net.tidal.client.impl.module.impl.hud.DynamicEntry;
import net.tidal.client.impl.module.impl.hud.DynamicHudModule;

public class PingHudModule extends DynamicHudModule {
   public PingHudModule() {
      super("Ping", "Displays current server latency", 200, 250);
   }

   public void loadEntries() {
      this.getHudEntries().add(new DynamicEntry(this, this::getLatencyText, () -> !mc.isInSingleplayer()));
   }

   public String getLatencyText() {
      String headless = HeadlessMCModule.INSTANCE.isEnabled() ? String.valueOf(Formatting.RESET) + " Headless " + String.valueOf(Formatting.WHITE) + "0ms" : "";
      int latency = LatencyModule.INSTANCE.isEnabled() ? LatencyModule.INSTANCE.getCurrentLatency() : Managers.NETWORK.getClientLatency();
      return String.format("Ping " + String.valueOf(Formatting.WHITE) + "%dms" + headless, latency);
   }
}
