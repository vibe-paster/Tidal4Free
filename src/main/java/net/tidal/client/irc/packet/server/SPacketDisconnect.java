package net.tidal.client.irc.packet.server;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.util.Formatting;
import net.tidal.client.irc.IRCManager;
import net.tidal.client.irc.packet.ServerPacket;
import net.tidal.loader.Loader;

public final class SPacketDisconnect extends ServerPacket {
   private final String reason;
   private final boolean fullyKilled;

   public static SPacketDisconnect newInstance(String packet) {
      try {
         SPacketDisconnect packetDisconnect = new SPacketDisconnect(packet);
         return packetDisconnect;
      } catch (Throwable var3) {
         return null;
      }
   }

   private SPacketDisconnect(String packet) {
      JsonObject object = JsonParser.parseString(packet).getAsJsonObject();
      this.reason = object.get("Reason").getAsString();
      this.fullyKilled = object.get("Fully-Killed").getAsBoolean();
   }

   public void apply(IRCManager ircManager) {
      ircManager.clearOutboundPackets();
      String message = "You were";
      if (this.fullyKilled) {
         message = message + " permanently";
      }

      message = message + " disconnected from the online users network.";
      String finalMessage = String.format(message + " %s", this.reason);
      Loader.error(finalMessage);
      String var10001 = String.valueOf(Formatting.RED);
      ircManager.addToChat(var10001 + message);
      var10001 = String.valueOf(Formatting.RED);
      ircManager.addToChat(var10001 + "Reason: " + this.reason);
      if (this.fullyKilled) {
         ircManager.pinger.shutdown();
         ircManager.manager.shutdown();
         ircManager.FULLY_KILLED = true;
      } else {
         ircManager.addToChat("Attempting to reconnect...");
      }

      ircManager.CONNECTED = false;
   }
}
