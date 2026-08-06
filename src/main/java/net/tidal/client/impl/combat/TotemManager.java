package net.tidal.client.impl.combat;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import lombok.Generated;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.tidal.client.api.GenericFeature;
import net.tidal.client.impl.event.WorldEvent;
import net.tidal.client.impl.event.entity.EntityDeathEvent;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.eventbus.EventBus;
import net.tidal.eventbus.annotation.EventListener;

public class TotemManager extends GenericFeature {
   private final ConcurrentMap<UUID, TotemData> totems = new ConcurrentHashMap();

   public TotemManager() {
      super("Totem");
      EventBus.INSTANCE.subscribe(this);
   }

   @EventListener
   public void onPacketInbound(PacketEvent.Inbound event) {
      if (!this.checkNull()) {
         Packet var3 = event.getPacket();
         if (var3 instanceof EntityStatusS2CPacket) {
            EntityStatusS2CPacket p = (EntityStatusS2CPacket)var3;
            Entity entity = p.getEntity(mc.world);
            if (entity == null) {
               return;
            }

            switch (p.getStatus()) {
               case 3:
                  this.clearTotems(entity);
                  EventBus.INSTANCE.dispatch(new EntityDeathEvent(entity, ((TotemData)this.totems.getOrDefault(entity.method_5667(), TotemManager.TotemData.EMPTY)).getPops()));
                  break;
               case 35:
                  if (entity.isAlive()) {
                     this.totems.compute(entity.method_5667(), (uuid, data) -> {
                        int pops = data == null ? 1 : data.getPops() + 1;
                        TotemPopEvent popEvent = new TotemPopEvent(entity, pops);
                        EventBus.INSTANCE.dispatch(popEvent);
                        return new TotemData(System.currentTimeMillis(), pops);
                     });
                  }
            }
         }

      }
   }

   @EventListener
   public void onDisconnect(WorldEvent.Disconnect event) {
      this.totems.clear();
   }

   public void clearTotems(Entity entity) {
      this.totems.remove(entity.method_5667());
   }

   public int getTotems(Entity entity) {
      return ((TotemData)this.totems.getOrDefault(entity.method_5667(), TotemManager.TotemData.EMPTY)).getPops();
   }

   public long getLastPopTime(Entity entity) {
      return ((TotemData)this.totems.getOrDefault(entity.method_5667(), TotemManager.TotemData.EMPTY)).getLastPopTime();
   }

   public static class TotemData {
      public static final TotemData EMPTY = new TotemData(-1L, 0);
      private final long lastPopTime;
      private final int pops;

      public TotemData(long lastPopTime, int pops) {
         this.lastPopTime = lastPopTime;
         this.pops = pops;
      }

      @Generated
      public long getLastPopTime() {
         return this.lastPopTime;
      }

      @Generated
      public int getPops() {
         return this.pops;
      }
   }
}
