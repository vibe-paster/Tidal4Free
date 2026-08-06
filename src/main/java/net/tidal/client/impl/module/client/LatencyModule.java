package net.tidal.client.impl.module.client;

import java.util.IdentityHashMap;
import java.util.Map;
import lombok.Generated;
import net.minecraft.client.gui.screen.advancement.AdvancementsScreen;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.AdvancementTabC2SPacket;
import net.minecraft.network.packet.c2s.play.AdvancementTabC2SPacket.Action;
import net.minecraft.network.packet.s2c.play.SelectAdvancementTabS2CPacket;
import net.minecraft.util.Identifier;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.eventbus.annotation.EventListener;

public class LatencyModule extends Toggleable {
   public static LatencyModule INSTANCE;
   Config<Latency> modeConfig;
   private int currentLatency;
   private final Map<Integer, Long> trackedLatency;
   private int categoryIndex;
   private final Identifier[] categories;

   public LatencyModule() {
      super("Latency", "Attempts to resolve client latency", GuiCategory.CLIENT);
      this.modeConfig = (new EnumConfig.Builder<Latency>("Mode")).setValues(LatencyModule.Latency.values()).setDescription("The mode to get server latency").setDefaultValue(LatencyModule.Latency.PING).build();
      this.trackedLatency = new IdentityHashMap();
      this.categories = new Identifier[]{Identifier.of("minecraft:story/root"), Identifier.of("minecraft:recipes/root"), Identifier.of("minecraft:nether/root"), Identifier.of("minecraft:adventure/root"), Identifier.of("minecraft:end/root"), Identifier.of("minecraft:husbandry/root")};
      INSTANCE = this;
   }

   public String getModuleData() {
      return this.currentLatency + "ms";
   }

   @EventListener
   public void onTick(TickEvent.Post event) {
      if (!this.checkNull()) {
         if (mc.player.field_6012 % 2 == 0 && !(mc.currentScreen instanceof AdvancementsScreen)) {
            this.sendPacket(new AdvancementTabC2SPacket(Action.OPENED_TAB, this.categories[this.categoryIndex]));
            this.trackedLatency.put(this.categoryIndex, System.currentTimeMillis());
            ++this.categoryIndex;
            if (this.categoryIndex >= 6) {
               this.categoryIndex = 0;
            }
         }

      }
   }

   @EventListener
   public void onPacketInbound(PacketEvent.Inbound event) {
      if (!this.checkNull()) {
         Packet var3 = event.getPacket();
         if (var3 instanceof SelectAdvancementTabS2CPacket) {
            SelectAdvancementTabS2CPacket packet = (SelectAdvancementTabS2CPacket)var3;
            if (packet.getTabId() != null) {
               for(int i = 0; i < 6; ++i) {
                  if (this.categories[i].equals(packet.getTabId())) {
                     this.currentLatency = (int)(System.currentTimeMillis() - (Long)this.trackedLatency.getOrDefault(i, System.currentTimeMillis()));
                     break;
                  }
               }
            }
         }

      }
   }

   @Generated
   public int getCurrentLatency() {
      return this.currentLatency;
   }

   private static enum Latency {
      TAB,
      PING;

      // $FF: synthetic method
      private static Latency[] $values() {
         return new Latency[]{TAB, PING};
      }
   }
}
