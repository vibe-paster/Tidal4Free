package net.tidal.client.impl.module.hud;

import net.minecraft.util.Formatting;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.module.impl.hud.DynamicEntry;
import net.tidal.client.impl.module.impl.hud.DynamicHudModule;

public class TPSHudModule extends DynamicHudModule {
   public TPSHudModule() {
      super("TPS", "Displays current server ticks", 200, 225);
   }

   public void loadEntries() {
      this.getHudEntries().add(new DynamicEntry(this, this::getTPSText, () -> true));
   }

   public String getTPSText() {
      double curr = Managers.TICK.getLatestTPS();
      double avg = Managers.TICK.getAverageTPS();
      String var10000 = String.valueOf(Formatting.WHITE);
      var10000 = "TPS " + var10000 + "%s " + String.valueOf(Formatting.GRAY) + "[" + String.valueOf(Formatting.WHITE) + "%s" + String.valueOf(Formatting.GRAY) + "]";
      Object[] var10001 = new Object[2];
      String var10004 = DECIMAL_TRIMMED.format(curr);
      var10001[0] = var10004 + (Managers.TICK.getSize() == 20 ? "" : "*");
      var10001[1] = DECIMAL_TRIMMED.format(avg);
      return String.format(var10000, var10001);
   }
}
