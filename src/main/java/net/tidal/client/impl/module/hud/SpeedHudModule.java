package net.tidal.client.impl.module.hud;

import net.minecraft.util.Formatting;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.impl.module.impl.hud.DynamicEntry;
import net.tidal.client.impl.module.impl.hud.DynamicHudModule;
import net.tidal.client.impl.module.world.TimerModule;

public class SpeedHudModule extends DynamicHudModule {
   Config<Format> formatMode;

   public SpeedHudModule() {
      super("Speedometer", "Displays the player speed", 200, 250);
      this.formatMode = (new EnumConfig.Builder<Format>("Format")).setValues(SpeedHudModule.Format.values()).setDescription("The speed value format").setDefaultValue(SpeedHudModule.Format.KMH).build();
   }

   public void loadEntries() {
      this.getHudEntries().add(new DynamicEntry(this, this::getSpeedometerText, () -> true));
   }

   private String getSpeedometerText() {
      double x = mc.player.method_23317() - mc.player.field_6014;
      double z = mc.player.method_23321() - mc.player.field_5969;
      float timer = TimerModule.INSTANCE.getTimerTicks();
      double speed;
      if (this.formatMode.getValue() == SpeedHudModule.Format.KMH) {
         double dist = Math.sqrt(x * x + z * z) / (double)1000.0F;
         double div = 1.388888888888889E-5;
         speed = dist / div * (double)timer;
      } else {
         x *= (double)20.0F;
         z *= (double)20.0F;
         double dist = Math.sqrt(x * x + z * z);
         speed = Math.abs(dist) * (double)timer;
      }

      String format = this.formatMode.getValue() == SpeedHudModule.Format.KMH ? "km/h" : "b/s";
      return String.format("Speed " + String.valueOf(Formatting.WHITE) + "%s%s", DECIMAL_TRIMMED.format(speed), format);
   }

   public static enum Format {
      KMH,
      BPS;

      // $FF: synthetic method
      private static Format[] $values() {
         return new Format[]{KMH, BPS};
      }
   }
}
