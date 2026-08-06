package net.tidal.client.irc.packet.client;

import com.google.gson.JsonObject;
import net.minecraft.util.Formatting;
import net.tidal.client.irc.IRCManager;
import net.tidal.client.irc.packet.IRCPacket;
import net.tidal.loader.Loader;

public final class CPacketChatMessage extends IRCPacket {
   private final String message;

   public CPacketChatMessage(String message) {
      super("CPacketChatMessage");
      this.message = message;
   }

   public void addData(JsonObject data) {
      data.addProperty("Message", this.message);
   }

   public void onSend(IRCManager ircManager) {
      Formatting var10000;
      switch (Loader.SESSION.getUserType()) {
         case "dev" -> var10000 = Formatting.RED;
         case "beta" -> var10000 = Formatting.BLUE;
         case "release" -> var10000 = Formatting.GRAY;
         default -> throw new IllegalStateException("unknown type");
      }

      Formatting colorCode = var10000;
      String var6 = String.valueOf(colorCode);
      message = var6 + "<" + Loader.SESSION.getUsername() + "> " + String.valueOf(Formatting.GRAY) + this.message;
      if (!ircManager.MUTED) {
         ircManager.addToChat(message);
      }
   }
}
