package net.tidal.client.impl.module.client;

import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;

public class SoundsModule extends Toggleable {
   Config<Boolean> loginSound = (new BooleanConfig.Builder("Login")).setDescription("Plays a sound when a player logs in").setDefaultValue(false).build();
   Config<Boolean> logoutSound = (new BooleanConfig.Builder("Logout")).setDescription("Plays a sound when a player logs out").setDefaultValue(false).build();
   Config<Boolean> pmSound = (new BooleanConfig.Builder("PM")).setDescription("Plays a sound when you receive a message").setDefaultValue(false).build();

   public SoundsModule() {
      super("Sounds", "Manage client sounds", GuiCategory.CLIENT);
   }
}
