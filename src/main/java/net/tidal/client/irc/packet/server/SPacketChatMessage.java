package net.tidal.client.irc.packet.server;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.util.Formatting;
import net.tidal.client.impl.module.client.IRCModule;
import net.tidal.client.irc.CapeType;
import net.tidal.client.irc.IRCManager;
import net.tidal.client.irc.packet.ServerPacket;
import net.tidal.client.irc.user.OnlineUser;

public final class SPacketChatMessage extends ServerPacket {
   private final String message;
   private final OnlineUser sender;

   public static SPacketChatMessage newInstance(String packet) {
      try {
         SPacketChatMessage packetChatMessage = new SPacketChatMessage(packet);
         return packetChatMessage;
      } catch (Throwable var3) {
         return null;
      }
   }

   private SPacketChatMessage(String packet) throws Throwable {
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
      if (IRCModule.INSTANCE.isEnabled() && !(Boolean)IRCModule.INSTANCE.getDmsOnly().getValue()) {
         String var10000 = String.valueOf(this.sender.getUsertype().getColorCode());
         String message = var10000 + "<" + this.sender.getName() + "> " + String.valueOf(Formatting.GRAY) + this.message;
         ircManager.addToChat(message);
      }
   }
}
