package net.tidal.client.impl.module.render;

import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.render.NightVisionEvent;
import net.tidal.client.impl.event.render.WorldGammaEvent;
import net.tidal.eventbus.annotation.EventListener;

public class FullbrightModule extends Toggleable {
   Config<Brightness> modeConfig;

   public FullbrightModule() {
      super("Fullbright", "Brightens the world", GuiCategory.RENDER);
      this.modeConfig = (new EnumConfig.Builder<Brightness>("Mode")).setValues(FullbrightModule.Brightness.values()).setDescription("The client world brightness mode").setDefaultValue(FullbrightModule.Brightness.GAMMA).build();
   }

   @EventListener
   public void onWorldGamma(WorldGammaEvent event) {
      if (this.modeConfig.getValue() == FullbrightModule.Brightness.GAMMA) {
         event.cancel();
      }

   }

   @EventListener
   public void onNightVision(NightVisionEvent event) {
      if (this.modeConfig.getValue() == FullbrightModule.Brightness.POTION) {
         event.cancel();
      }

   }

   public static enum Brightness {
      GAMMA,
      POTION;

      // $FF: synthetic method
      private static Brightness[] $values() {
         return new Brightness[]{GAMMA, POTION};
      }
   }
}
