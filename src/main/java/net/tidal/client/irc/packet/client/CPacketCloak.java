package net.tidal.client.irc.packet.client;

import com.google.gson.JsonObject;
import net.tidal.client.irc.packet.IRCPacket;

public final class CPacketCloak extends IRCPacket {
   private final String cloakType;

   public CPacketCloak(String cloakType) {
      super("CPacketCloak");
      this.cloakType = cloakType;
   }

   public void addData(JsonObject data) {
      data.addProperty("Cloak-Type", this.cloakType);
   }
}
