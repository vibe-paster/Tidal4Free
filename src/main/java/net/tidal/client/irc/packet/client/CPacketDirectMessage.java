package net.tidal.client.irc.packet.client;

import com.google.gson.JsonObject;
import net.minecraft.util.Formatting;
import net.tidal.client.irc.IRCManager;
import net.tidal.client.irc.packet.IRCPacket;
import net.tidal.client.irc.user.OnlineUser;

public final class CPacketDirectMessage extends IRCPacket {
   private final OnlineUser onlineUser;
   private final String message;

   public CPacketDirectMessage(OnlineUser onlineUser, String message) {
      super("CPacketDirectMessage");
      this.onlineUser = onlineUser;
      this.message = message;
   }

   public void addData(JsonObject object) {
      object.addProperty("Message", this.message);
      object.addProperty("Target-User", this.onlineUser.getName());
   }

   public void onSend(IRCManager ircManager) {
      String var10000 = String.valueOf(Formatting.ITALIC);
      String message = var10000 + "§7To " + String.valueOf(this.onlineUser.getUsertype().getColorCode()) + this.onlineUser.getName() + String.valueOf(Formatting.ITALIC) + "§7: " + this.message;
      ircManager.addToChat(message);
      ircManager.setLastMessagedUser(this.onlineUser);
   }
}
