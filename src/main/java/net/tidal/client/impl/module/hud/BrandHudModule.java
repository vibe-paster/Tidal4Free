package net.tidal.client.impl.module.hud;

import net.tidal.client.impl.module.impl.hud.DynamicEntry;
import net.tidal.client.impl.module.impl.hud.DynamicHudModule;

public class BrandHudModule extends DynamicHudModule {
   public BrandHudModule() {
      super("Brand", "Displays the server brand", 200, 300);
   }

   public void loadEntries() {
      this.getHudEntries().add(new DynamicEntry(this, this::getBrandText, () -> true));
   }

   public String getBrandText() {
      return mc.player.networkHandler.method_52790();
   }
}
