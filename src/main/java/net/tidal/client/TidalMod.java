package net.tidal.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Formatting;

public class TidalMod implements ClientModInitializer {
   public static final String MOD_NAME = "Tidal";
   public static final String MOD_ID = "tidal";
   public static final String MOD_VER = "2.0";
   public static final String MOD_MC_VER = "1.21.4";

   public void onInitializeClient() {
      Tidal.init();
   }

   public static String getFormattedVersion() {
      return String.format("§g%s " + String.valueOf(Formatting.WHITE) + "%s-%s", "Tidal", "2.0", "ba25960");
   }

   public static boolean isBaritonePresent() {
      return FabricLoader.getInstance().getModContainer("baritone").isPresent();
   }
}
