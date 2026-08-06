package net.tidal.client.impl.module.client;

import lombok.Generated;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.gui.titlescreen.TidalMenuScreen;
import net.tidal.client.gui.titlescreen.particle.snow.SnowManager;

public class TitleScreenModule extends Toggleable {
   public static TitleScreenModule INSTANCE;
   Config<Integer> snowflakes = (new NumberConfig.Builder("Snowflakes")).setMin(0).setMax(2000).setDefaultValue(750).build();

   public TitleScreenModule() {
      super("TitleScreen", "Enables the custom title screen", GuiCategory.CLIENT);
      INSTANCE = this;
   }

   protected void onEnable() {
      super.onDisable();
      TidalMenuScreen.setSnowManager(this.getManager());
   }

   public SnowManager getManager() {
      return new SnowManager((Integer)this.snowflakes.getValue());
   }

   @Generated
   public Config<Integer> getSnowflakes() {
      return this.snowflakes;
   }
}
