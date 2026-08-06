package net.tidal.client.irc.packet.server;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.util.Formatting;
import net.tidal.client.impl.module.client.IRCModule;
import net.tidal.client.irc.CapeType;
import net.tidal.client.irc.IRCManager;
import net.tidal.client.irc.packet.ServerPacket;
import net.tidal.client.irc.user.OnlineUser;

public final class SPacketDirectMessage extends ServerPacket {
   private final String message;
   private final OnlineUser sender;

   public static SPacketDirectMessage newInstance(String packet) {
      try {
         SPacketDirectMessage packetDirectMessage = new SPacketDirectMessage(packet);
         return packetDirectMessage;
      } catch (Throwable var3) {
         return null;
      }
   }

   private SPacketDirectMessage(String packet) throws Throwable {
      JsonObject object = JsonParser.parseString(packet).getAsJsonObject();
      this.message = object.get("Message").getAsString();
      JsonObject senderObject = object.get("Sender").getAsJsonObject();
      String username = senderObject.get("Username").getAsString();
      String usertype = senderObject.get("User-Type").getAsString();
      OnlineUser.UserType var10000;
      switch (usertype.toLowerCase()) {
         case "release" -> var10000 = OnlineUser.UserType.RELEASE;
         case "beta" -> var10000 = OnlineUser.UserType.BETA;
         case "dev" -> var10000 = OnlineUser.UserType.DEV;
         default -> throw new IllegalStateException("Unrecognized session user type");
      }

      OnlineUser.UserType type = var10000;
      this.sender = new OnlineUser(username, type, CapeType.OFF);
   }

   public void apply(IRCManager ircManager) {
      if (IRCModule.INSTANCE.isEnabled()) {
         String var10000 = String.valueOf(Formatting.ITALIC);
         String message = var10000 + "§7From " + String.valueOf(this.sender.getUsertype().getColorCode()) + this.sender.getName() + String.valueOf(Formatting.ITALIC) + "§7: " + this.message;
         ircManager.addToChat(message);
         ircManager.setLastMessageReceivedUser(this.sender);
      }
   }
}
