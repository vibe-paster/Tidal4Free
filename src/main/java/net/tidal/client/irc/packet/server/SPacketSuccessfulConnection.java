package net.tidal.client.irc.packet.server;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.tidal.client.irc.IRCManager;
import net.tidal.client.irc.packet.ServerPacket;
import net.tidal.loader.Loader;

public final class SPacketSuccessfulConnection extends ServerPacket {
   private final String reconnectionToken;

   public static SPacketSuccessfulConnection newInstance(String packet) {
      try {
         SPacketSuccessfulConnection packetSuccessfulConnection = new SPacketSuccessfulConnection(packet);
         return packetSuccessfulConnection;
      } catch (Throwable var3) {
         return null;
      }
   }

   private SPacketSuccessfulConnection(String packet) {
      JsonObject object = JsonParser.parseString(packet).getAsJsonObject();
      this.reconnectionToken = object.get("Reconnection-Token").getAsString();
   }

   public void apply(IRCManager ircManager) {
      ircManager.CONNECTED = true;
      ircManager.DID_EVER_CONNECT = true;
      ircManager.setBackupToken(this.reconnectionToken);
      String message = String.format("Successfully %sconnected to the online users network.", ircManager.ATTEMPTED_RECONNECT_AT_SOME_POINT ? "re-" : "");
      Loader.info(message);
      ircManager.addToChat(message);
   }
}
