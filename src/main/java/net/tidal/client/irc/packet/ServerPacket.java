package net.tidal.client.irc.packet;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.tidal.client.irc.IRCManager;
import net.tidal.client.irc.packet.server.SPacketChatMessage;
import net.tidal.client.irc.packet.server.SPacketDirectMessage;
import net.tidal.client.irc.packet.server.SPacketDisconnect;
import net.tidal.client.irc.packet.server.SPacketPong;
import net.tidal.client.irc.packet.server.SPacketRateLimit;
import net.tidal.client.irc.packet.server.SPacketServerMessage;
import net.tidal.client.irc.packet.server.SPacketSuccessfulConnection;

public abstract class ServerPacket {
   public abstract void apply(IRCManager var1);

   public static ServerPacket deserializeServerPacket(String text) {
      JsonObject object;
      try {
         object = JsonParser.parseString(text).getAsJsonObject();
      } catch (Throwable var6) {
         return null;
      }

      JsonElement packet = object.get("Packet");
      if (packet == null) {
         return null;
      } else {
         Object var10000;
         switch (packet.getAsString()) {
            case "SPacketPong" -> var10000 = SPacketPong.newInstance(text);
            case "SPacketDisconnect" -> var10000 = SPacketDisconnect.newInstance(text);
            case "SPacketSuccessfulConnection" -> var10000 = SPacketSuccessfulConnection.newInstance(text);
            case "SPacketRateLimit" -> var10000 = new SPacketRateLimit();
            case "SPacketChatMessage" -> var10000 = SPacketChatMessage.newInstance(text);
            case "SPacketServerMessage" -> var10000 = SPacketServerMessage.newInstance(text);
            case "SPacketDirectMessage" -> var10000 = SPacketDirectMessage.newInstance(text);
            default -> var10000 = null;
         }

         return (ServerPacket)var10000;
      }
   }
}
