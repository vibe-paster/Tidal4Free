package net.tidal.client.impl.module.world;

import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;

public class AirPlaceModule extends Toggleable {
   public static AirPlaceModule INSTANCE;
   Config<Boolean> grimConfig = (new BooleanConfig.Builder("Grim")).setDescription("Place blocks in the air on Grim servers").setDefaultValue(false).build();

   public AirPlaceModule() {
      super("AirPlace", "Place blocks in the air", GuiCategory.PLAYER);
      INSTANCE = this;
   }

   public boolean isGrim() {
      return (Boolean)this.grimConfig.getValue();
   }

   public boolean isForceAirPlace() {
      return false;
   }
}
