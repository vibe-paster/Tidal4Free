package net.tidal.client.irc.packet.server;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.util.Formatting;
import net.tidal.client.irc.IRCManager;
import net.tidal.client.irc.packet.ServerPacket;

public final class SPacketServerMessage extends ServerPacket {
   private final String message;

   public static SPacketServerMessage newInstance(String packet) {
      try {
         SPacketServerMessage packetServerMessage = new SPacketServerMessage(packet);
         return packetServerMessage;
      } catch (Throwable var3) {
         return null;
      }
   }

   private SPacketServerMessage(String packet) throws Throwable {
      JsonObject object = JsonParser.parseString(packet).getAsJsonObject();
      this.message = object.get("Message").getAsString();
   }

   public void apply(IRCManager ircManager) {
      String var10001 = String.valueOf(Formatting.RED);
      ircManager.addServerMessageToChat(var10001 + this.message);
   }
}
