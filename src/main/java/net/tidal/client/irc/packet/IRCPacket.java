package net.tidal.client.irc.packet;

import com.google.gson.JsonObject;
import net.tidal.client.irc.IRCManager;

public abstract class IRCPacket {
   private final String name;

   public IRCPacket(String name) {
      this.name = name;
   }

   public abstract void addData(JsonObject var1);

   public void onSend(IRCManager ircManager) {
   }

   public final String fullySerialize() {
      JsonObject object = new JsonObject();
      object.addProperty("Packet", this.name);
      this.addData(object);
      return object.toString();
   }
}
