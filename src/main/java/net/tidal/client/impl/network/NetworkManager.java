package net.tidal.client.impl.network;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.LongAdder;
import lombok.Generated;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PendingUpdateManager;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.SequencedPacketCreator;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.Text;
import net.tidal.client.api.ListeningFeature;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.WorldEvent;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.impl.imixin.IClientPlayNetworkHandler;
import net.tidal.client.impl.imixin.IClientWorld;
import net.tidal.eventbus.EventBus;
import net.tidal.eventbus.annotation.EventListener;

public class NetworkManager extends ListeningFeature {
   private final List<NetworkHandler> handlers = new ArrayList();
   private final ConcurrentMap<NetworkHandler, LongAdder> sentCount = new ConcurrentHashMap();
   private final Map<Packet<?>, SentPacketData> sentFromClient = Collections.synchronizedMap(new ConcurrentHashMap());

   public NetworkManager() {
      super("Network");
      EventBus.INSTANCE.subscribe(this);
   }

   @EventListener
   public void onWorldDisconnect(WorldEvent.Disconnect event) {
      this.sentFromClient.clear();
   }

   @EventListener
   public void onTick(TickEvent.Post event) {
      for(Map.Entry<Packet<?>, SentPacketData> entry : this.sentFromClient.entrySet()) {
         SentPacketData data = (SentPacketData)entry.getValue();
         long timeSince = System.currentTimeMillis() - data.timestamp;
         if (timeSince > 1000L) {
            this.sentFromClient.remove(entry.getKey());
            if (this.sentCount.containsKey(data.handler)) {
               ((LongAdder)this.sentCount.get(data.handler)).decrement();
            }
         }
      }

   }

   public void disconnect(String disconnectReason) {
      ClientPlayNetworkHandler handler = mc.getNetworkHandler();
      if (handler == null) {
         mc.world.method_8525();
      } else {
         handler.getConnection().disconnect(Text.of(disconnectReason));
      }
   }

   public void sendPacket(NetworkHandler clientHandler, Packet<?> packet) {
      ClientPlayNetworkHandler handler = mc.getNetworkHandler();
      if (mc.world != null && handler != null) {
         handler.method_52787(packet);
         this.logPacket(clientHandler, packet);
      }

   }

   public void sendQuietPacket(NetworkHandler clientHandler, Packet<?> packet) {
      ClientPlayNetworkHandler handler = mc.getNetworkHandler();
      if (mc.world != null && handler != null) {
         ((IClientPlayNetworkHandler)handler).sendQuietPacket(packet);
         this.logPacket(clientHandler, packet);
      }

   }

   public void sendSequencedPacket(NetworkHandler clientHandler, SequencedPacketCreator packetCreator) {
      ClientPlayNetworkHandler handler = mc.getNetworkHandler();
      if (mc.world != null && handler != null) {
         PendingUpdateManager pendingUpdateManager = ((IClientWorld)mc.world).getUpdateManager().incrementSequence();

         try {
            int i = pendingUpdateManager.getSequence();
            Packet<ServerPlayPacketListener> packet = packetCreator.predict(i);
            handler.method_52787(packet);
            this.logPacket(clientHandler, packet);
         } catch (Throwable var8) {
            if (pendingUpdateManager != null) {
               try {
                  pendingUpdateManager.close();
               } catch (Throwable var7) {
                  var8.addSuppressed(var7);
               }
            }

            throw var8;
         }

         if (pendingUpdateManager != null) {
            pendingUpdateManager.close();
         }

      }
   }

   private void logPacket(NetworkHandler handler, Packet<?> packet) {
      this.sentFromClient.put(packet, new SentPacketData(handler, System.currentTimeMillis()));
      ((LongAdder)this.sentCount.computeIfAbsent(handler, (k) -> new LongAdder())).increment();
   }

   public void receivePacket(Packet<ClientPlayPacketListener> packet) {
      ClientPlayNetworkHandler handler = mc.getNetworkHandler();
      if (handler != null) {
         PacketEvent.Inbound event = new PacketEvent.Inbound(handler, packet, false);
         EventBus.INSTANCE.dispatch(event);
         if (!event.isCanceled()) {
            this.runOnThread(() -> packet.apply(handler));
         }
      }
   }

   public int getClientLatency() {
      ClientPlayNetworkHandler handler = mc.getNetworkHandler();
      if (handler != null) {
         PlayerListEntry playerEntry = handler.getPlayerListEntry(mc.player.method_7334().getId());
         if (playerEntry != null) {
            return playerEntry.getLatency();
         }
      }

      return 0;
   }

   public void registerHandler(NetworkHandler h) {
      this.handlers.add(h);
   }

   public long getPacketsSent(NetworkHandler handler) {
      return ((LongAdder)this.sentCount.getOrDefault(handler, new LongAdder())).longValue();
   }

   public boolean wasSentFromClient(Packet<?> packet) {
      return this.sentFromClient.containsKey(packet);
   }

   @Generated
   public List<NetworkHandler> getHandlers() {
      return this.handlers;
   }

   private static record SentPacketData(NetworkHandler handler, Long timestamp) {
   }
}
