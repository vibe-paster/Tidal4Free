package net.tidal.client.impl.module.hud;

import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.impl.module.impl.hud.DynamicEntry;
import net.tidal.client.impl.module.impl.hud.DynamicHudModule;

public class CoordsHudModule extends DynamicHudModule {
   Config<Boolean> netherConfig = (new BooleanConfig.Builder("Nether")).setDescription("Show nether coordinates").setDefaultValue(true).build();
   Config<Boolean> showDecimal = (new BooleanConfig.Builder("ShowDecimal")).setDescription("Shows exact decimal coordinates").setDefaultValue(false).build();

   public CoordsHudModule() {
      super("Coords", "Displays the player coordinates", 200, 400);
   }

   public void loadEntries() {
      this.getHudEntries().add(new DynamicEntry(this, this::getCoordsText, () -> true));
   }

   public String getCoordsText() {
      double x = mc.player.method_23317();
      double y = mc.player.method_23318();
      double z = mc.player.method_23321();
      boolean nether = mc.world.method_27983() == World.NETHER;
      double nX = nether ? x * (double)8.0F : x / (double)8.0F;
      double nZ = nether ? z * (double)8.0F : z / (double)8.0F;
      return String.format("XYZ " + String.valueOf(Formatting.WHITE) + "%s, %s, %s " + ((Boolean)this.netherConfig.getValue() ? "§g(" + String.valueOf(Formatting.WHITE) + "%s, %s§g)" : ""), this.format(x), this.format(y), this.format(z), this.format(nX), this.format(nZ));
   }

   public String format(double n) {
      return (Boolean)this.showDecimal.getValue() ? DECIMAL.format(n) : WHOLE.format(n);
   }
}
