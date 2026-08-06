package net.tidal.client.impl.network;

import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;

public final class NetworkUtil {
   public static String getServerIp() {
      ServerInfo serverInfo = MinecraftClient.getInstance().getCurrentServerEntry();
      return serverInfo != null ? serverInfo.address : "Singleplayer";
   }

   @Generated
   private NetworkUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
