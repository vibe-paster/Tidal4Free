package net.tidal.client.impl.module.misc;

import net.minecraft.client.gui.screen.DeathScreen;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.OpenScreenEvent;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.eventbus.annotation.EventListener;

public class AutoRespawnModule extends Toggleable {
   private boolean respawn;

   public AutoRespawnModule() {
      super("AutoRespawn", "Respawns immediately after death", GuiCategory.MISCELLANEOUS);
   }

   @EventListener
   public void onTick(TickEvent.Pre event) {
      if (!this.checkNull() && this.respawn && mc.player.method_29504()) {
         mc.player.method_7331();
         this.respawn = false;
      }

   }

   @EventListener
   public void onOpenScreen(OpenScreenEvent event) {
      if (event.getScreen() instanceof DeathScreen) {
         this.respawn = true;
      }

   }
}
