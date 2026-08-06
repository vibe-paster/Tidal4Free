package net.tidal.client.irc.packet.client;

import com.google.gson.JsonObject;
import net.tidal.client.impl.module.client.CapesModule;
import net.tidal.client.impl.module.client.IRCModule;
import net.tidal.client.irc.CapeType;
import net.tidal.client.irc.packet.IRCPacket;

public final class CPacketPing extends IRCPacket {
   private final String currentSessionUsername;
   private final String currentConnectedServer;

   public CPacketPing(String currentSessionUsername, String currentConnectedServer) {
      super("CPacketPing");
      this.currentSessionUsername = currentSessionUsername;
      this.currentConnectedServer = currentConnectedServer;
   }

   public void addData(JsonObject data) {
      data.addProperty("Session-Username", this.currentSessionUsername);
      data.addProperty("Connected-Server", this.currentConnectedServer);
      data.addProperty("Cape-Color", ((CapeType)CapesModule.INSTANCE.getCapeType().getValue()).name());
      data.addProperty("Chat-Enabled", IRCModule.INSTANCE.isEnabled());
   }
}
