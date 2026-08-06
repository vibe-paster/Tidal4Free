package net.tidal.client.impl.module.misc;

import lombok.Generated;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.StringConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.text.TextVisitedEvent;
import net.tidal.eventbus.annotation.EventListener;

public class NameProtectModule extends Toggleable {
   public static NameProtectModule INSTANCE;
   Config<String> aliasConfig = (new StringConfig.Builder("Alias")).setDescription("The alias to replace your username with").setDefaultValue("Player").build();

   public NameProtectModule() {
      super("NameProtect", "Censors your name", GuiCategory.MISCELLANEOUS);
      INSTANCE = this;
   }

   @EventListener
   public void onTextVisited(TextVisitedEvent event) {
      if (!this.checkNull()) {
         String username = mc.getSession().getUsername();
         if (event.getText().contains(username)) {
            String replaced = event.getText().replace(username, (CharSequence)this.aliasConfig.getValue());
            event.cancel();
            event.setText(replaced);
         }

      }
   }

   @Generated
   public Config<String> getAliasConfig() {
      return this.aliasConfig;
   }
}
