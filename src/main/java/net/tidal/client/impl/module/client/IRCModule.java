package net.tidal.client.impl.module.client;

import lombok.Generated;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;

public class IRCModule extends Toggleable {
   public static IRCModule INSTANCE;
   Config<Boolean> dmsOnly = (new BooleanConfig.Builder("OnlyDMS")).setDescription("Only show direct messages").setDefaultValue(false).build();

   public IRCModule() {
      super("IRC", "The client online chat", GuiCategory.CLIENT);
      INSTANCE = this;
   }

   @Generated
   public Config<Boolean> getDmsOnly() {
      return this.dmsOnly;
   }
}
