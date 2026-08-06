package net.tidal.client.irc.packet.server;

import net.minecraft.util.Formatting;
import net.tidal.client.irc.IRCManager;
import net.tidal.client.irc.packet.ServerPacket;

public final class SPacketRateLimit extends ServerPacket {
   public void apply(IRCManager ircManager) {
      ircManager.addToChat(String.valueOf(Formatting.RED) + "You have been rate limited.");
   }
}
