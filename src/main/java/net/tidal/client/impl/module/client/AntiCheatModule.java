package net.tidal.client.impl.module.client;

import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.module.Concurrent;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.ac.AntiCheatMode;

public class AntiCheatModule extends Concurrent {
   public static AntiCheatModule INSTANCE;
   Config<AntiCheatMode> modeConfig;

   public AntiCheatModule() {
      super("AntiCheat", "Selects the anticheat-specific behavior used by other modules", GuiCategory.CLIENT);
      this.modeConfig = (new EnumConfig.Builder<AntiCheatMode>("Mode")).setValues(AntiCheatMode.values()).setDescription("The anticheat the current server is assumed to run").setDefaultValue(AntiCheatMode.VANILLA).build();
      INSTANCE = this;
   }

   public AntiCheatMode getMode() {
      return this.modeConfig.getValue();
   }
}
