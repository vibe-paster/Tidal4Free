package net.tidal.client.irc;

import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import net.tidal.client.api.LoggingFeature;
import net.tidal.client.irc.packet.IRCPacket;
import net.tidal.client.irc.packet.ServerPacket;
import net.tidal.client.irc.packet.client.CPacketPing;
import net.tidal.client.irc.user.OnlineUser;
import net.tidal.loader.Loader;

public final class IRCManager extends LoggingFeature {
   private static IRCManager instance;
   public final ScheduledExecutorService pinger = Executors.newScheduledThreadPool(1);
   public final ScheduledExecutorService manager = Executors.newScheduledThreadPool(1);
   private String backupToken;
   private OnlineUser lastMessagedUser;
   private OnlineUser lastMessageReceivedUser;
   public boolean CONNECTED = false;
   public boolean DID_EVER_CONNECT = false;
   public boolean ATTEMPTED_RECONNECT_AT_SOME_POINT = false;
   public boolean FULLY_KILLED = false;
   public boolean MUTED = false;
   private final Queue<IRCPacket> sendQueue = new ConcurrentLinkedQueue();
   private final Set<OnlineUser> activeOnlineUsers = ConcurrentHashMap.newKeySet();
   private final Set<OnlineUser> allOnlineUsers = ConcurrentHashMap.newKeySet();

   private IRCManager() {
      super("IRC");
      this.pinger.scheduleAtFixedRate(() -> {
         CPacketPing packetPing = this.createPingPacket();
         this.sendPacket(packetPing);
      }, 0L, 5L, TimeUnit.SECONDS);
      this.manager.scheduleAtFixedRate(() -> {
         for(String incoming : this.readIncoming()) {
            if (this.FULLY_KILLED) {
               return;
            }

            ServerPacket packet = ServerPacket.deserializeServerPacket(incoming);
            if (packet != null) {
               packet.apply(this);
            } else {
               Loader.error("Received an unknown server packet: {}", incoming);
            }
         }

         while(!this.sendQueue.isEmpty()) {
            IRCPacket packet = (IRCPacket)this.sendQueue.poll();
            this.dispatchPacket(packet.fullySerialize());
            packet.onSend(this);
         }

      }, 0L, 250L, TimeUnit.MILLISECONDS);
   }

   public void sendPacket(IRCPacket packet) {
      if (!this.FULLY_KILLED) {
         if (!this.CONNECTED && this.DID_EVER_CONNECT) {
            this.ATTEMPTED_RECONNECT_AT_SOME_POINT = true;
            this.attemptReconnection(this.backupToken);
         } else {
            this.sendQueue.add(packet);
         }
      }
   }

   public void sendPingPacket() {
      this.sendPacket(this.createPingPacket());
   }

   private native void dispatchPacket(String var1);

   private native void attemptReconnection(String var1);

   private native List<String> readIncoming();

   public OnlineUser findOnlineUser(String playerName) {
      return (OnlineUser)this.activeOnlineUsers.stream().filter((onlineUser) -> onlineUser.getName().equals(playerName)).findFirst().orElse((Object)null);
   }

   public OnlineUser findGlobalOnlineUser(String username) {
      return (OnlineUser)this.allOnlineUsers.stream().filter((onlineUser) -> onlineUser.getName().equals(username)).findFirst().orElse((Object)null);
   }

   public Set<OnlineUser> getActiveOnlineUsers() {
      return this.activeOnlineUsers;
   }

   public Set<OnlineUser> getAllOnlineUsers() {
      return this.allOnlineUsers;
   }

   public void clearOutboundPackets() {
      this.sendQueue.clear();
   }

   public void addToChat(String message) {
      mc.method_63588(() -> {
         if (mc.player != null && mc.world != null) {
            this.sendChatMessage("§s[IRC]§7 " + message);
         }

      });
   }

   public void addServerMessageToChat(String message) {
      mc.method_63588(() -> {
         if (mc.player != null && mc.world != null) {
            this.sendChatMessage("§s[IRC/Server]§7 " + message);
         }

      });
   }

   public void setLastMessagedUser(OnlineUser onlineUser) {
      this.lastMessagedUser = onlineUser;
   }

   public OnlineUser getLastMessagedUser() {
      return this.lastMessagedUser;
   }

   public void setLastMessageReceivedUser(OnlineUser onlineUser) {
      this.lastMessageReceivedUser = onlineUser;
   }

   public OnlineUser getLastMessageReceivedUser() {
      return this.lastMessageReceivedUser;
   }

   public void setBackupToken(String token) {
      this.backupToken = token;
   }

   private CPacketPing createPingPacket() {
      String currentUsername = mc.getSession().getUsername();
      String currentServerName = "null";
      if (mc.getNetworkHandler() != null && mc.getCurrentServerEntry() != null) {
         currentServerName = mc.getCurrentServerEntry().address;
      }

      return new CPacketPing(currentUsername, currentServerName);
   }

   public static IRCManager getInstance() {
      if (instance == null) {
         instance = new IRCManager();
      }

      return instance;
   }
}
