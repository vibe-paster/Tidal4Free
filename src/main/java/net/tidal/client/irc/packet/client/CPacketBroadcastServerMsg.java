package net.tidal.client.irc.packet.client;

import com.google.gson.JsonObject;
import net.tidal.client.irc.packet.IRCPacket;

public final class CPacketBroadcastServerMsg extends IRCPacket {
   private final String message;

   public CPacketBroadcastServerMsg(String message) {
      super("CPacketBroadcastServerMsg");
      this.message = message;
   }

   public void addData(JsonObject data) {
      data.addProperty("Message", this.message);
   }
}
