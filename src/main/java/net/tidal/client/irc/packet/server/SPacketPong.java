package net.tidal.client.irc.packet.server;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import net.tidal.client.irc.CapeType;
import net.tidal.client.irc.IRCManager;
import net.tidal.client.irc.packet.ServerPacket;
import net.tidal.client.irc.user.OnlineUser;

public final class SPacketPong extends ServerPacket {
   private final List<OnlineUser> activeOnlineUsers = new ArrayList();
   private final List<OnlineUser> allOnlineUsers = new ArrayList();
   private final boolean muted;

   public static SPacketPong newInstance(String packet) {
      try {
         SPacketPong packetPong = new SPacketPong(packet);
         return packetPong;
      } catch (Throwable var3) {
         return null;
      }
   }

   private SPacketPong(String packet) throws Throwable {
      JsonObject object = JsonParser.parseString(packet).getAsJsonObject();
      JsonArray activeUsers = object.get("Active-Online-Users").getAsJsonArray();

      for(JsonElement user : activeUsers.asList()) {
         JsonObject session = user.getAsJsonObject();
         String userName = session.get("Username").getAsString();
         String userType = session.get("User-Type").getAsString();
         String capeColor = session.get("Cape-Color").getAsString();
         OnlineUser.UserType var10000;
         switch (userType.toLowerCase()) {
            case "release" -> var10000 = OnlineUser.UserType.RELEASE;
            case "beta" -> var10000 = OnlineUser.UserType.BETA;
            case "dev" -> var10000 = OnlineUser.UserType.DEV;
            default -> throw new IllegalStateException("Unrecognized session user type" + userType);
         }

         OnlineUser.UserType type = var10000;
         CapeType var27;
         switch (capeColor.toLowerCase()) {
            case "black" -> var27 = CapeType.BLACK;
            case "white" -> var27 = CapeType.WHITE;
            default -> throw new IllegalStateException("Unrecognized cape color" + capeColor);
         }

         CapeType capes = var27;
         OnlineUser onlineUser = new OnlineUser(userName, type, capes);
         this.activeOnlineUsers.add(onlineUser);
      }

      JsonArray users = object.get("All-Online-Users").getAsJsonArray();

      for(JsonElement user : users.asList()) {
         JsonObject session = user.getAsJsonObject();
         String userName = session.get("Username").getAsString();
         String userType = session.get("User-Type").getAsString();
         OnlineUser.UserType var28;
         switch (userType.toLowerCase()) {
            case "release" -> var28 = OnlineUser.UserType.RELEASE;
            case "beta" -> var28 = OnlineUser.UserType.BETA;
            case "dev" -> var28 = OnlineUser.UserType.DEV;
            default -> throw new IllegalStateException("Unrecognized session user type" + userType);
         }

         OnlineUser.UserType type = var28;
         OnlineUser onlineUser = new OnlineUser(userName, type, CapeType.OFF);
         this.allOnlineUsers.add(onlineUser);
      }

      this.muted = object.get("Muted").getAsBoolean();
   }

   public void apply(IRCManager ircManager) {
      ircManager.getActiveOnlineUsers().clear();
      ircManager.getActiveOnlineUsers().addAll(this.activeOnlineUsers);
      ircManager.getAllOnlineUsers().clear();
      ircManager.getAllOnlineUsers().addAll(this.allOnlineUsers);
      ircManager.MUTED = this.muted;
   }
}
