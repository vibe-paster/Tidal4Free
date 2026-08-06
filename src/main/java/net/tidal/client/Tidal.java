package net.tidal.client;

import net.tidal.client.api.font.FontManager;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.file.ModConfiguration;
import net.tidal.loader.Loader;

public class Tidal {
   public static final long UPTIME = System.currentTimeMillis();
   public static ModConfiguration CONFIG;
   public static ShutdownHook SHUTDOWN;

   public static void init() {
      info("Starting Tidal...");
      Managers.init();
      CONFIG = new ModConfiguration();
      CONFIG.loadModConfiguration();
      SHUTDOWN = new ShutdownHook();
      Runtime.getRuntime().addShutdownHook(SHUTDOWN);
   }

   public static void postInit() {
      FontManager.init();
   }

   public static void info(String message) {
      Loader.info(message);
   }

   public static void info(String message, Object... params) {
      Loader.info(message, params);
   }
}
