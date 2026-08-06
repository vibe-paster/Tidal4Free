package net.tidal.client.irc.packet.client;

import com.google.gson.JsonObject;
import net.minecraft.util.Formatting;
import net.tidal.client.irc.IRCManager;
import net.tidal.client.irc.packet.IRCPacket;
import net.tidal.client.irc.user.OnlineUser;

public final class CPacketDirectServerMsg extends IRCPacket {
   private final OnlineUser user;
   private final String message;

   public CPacketDirectServerMsg(OnlineUser user, String message) {
      super("CPacketDirectServerMsg");
      this.user = user;
      this.message = message;
   }

   public void addData(JsonObject object) {
      object.addProperty("Message", this.message);
      object.addProperty("Target-User", this.user.getName());
   }

   public void onSend(IRCManager ircManager) {
      String var10000 = String.valueOf(this.user.getUsertype().getColorCode());
      String message = "Directed a server message to " + var10000 + this.user.getName() + String.valueOf(Formatting.WHITE) + ".";
      ircManager.addServerMessageToChat(message);
   }
}
