package net.tidal.client.impl.module.hud;

import net.minecraft.util.Formatting;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.media.MediaManager;
import net.tidal.client.impl.module.impl.hud.DynamicEntry;
import net.tidal.client.impl.module.impl.hud.DynamicHudModule;

public class MediaHudModule extends DynamicHudModule {
   public MediaHudModule() {
      super("Media", "Shows what you're currently listening to or watching outside Minecraft", 200, 350);
   }

   public void onEnable() {
      super.onEnable();
      Managers.MEDIA.start();
   }

   public void onDisable() {
      super.onDisable();
      Managers.MEDIA.stop();
   }

   public void loadEntries() {
      this.getHudEntries().add(new DynamicEntry(this, this::getMediaText, () -> Managers.MEDIA.getCurrent() != null));
   }

   public String getMediaText() {
      MediaManager.NowPlaying playing = Managers.MEDIA.getCurrent();
      if (playing == null) {
         return "";
      } else {
         String paused = playing.playing() ? "" : String.valueOf(Formatting.GRAY) + " (Paused)";
         String var10000 = playing.app();
         return var10000 + String.valueOf(Formatting.WHITE) + " " + playing.title() + String.valueOf(Formatting.GRAY) + " - " + String.valueOf(Formatting.WHITE) + playing.artist() + paused;
      }
   }
}
