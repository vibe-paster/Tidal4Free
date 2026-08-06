package net.tidal.client.impl.module.render;

import lombok.Generated;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.eventbus.annotation.EventListener;

public class NoWeatherModule extends Toggleable {
   Config<Weather> weatherConfig;
   Config<Time> timeConfig;
   private Weather prevWeather;
   private long prevTime;

   public NoWeatherModule() {
      super("NoWeather", "Disables client weather", GuiCategory.RENDER);
      this.weatherConfig = (new EnumConfig.Builder<Weather>("Weather")).setValues(NoWeatherModule.Weather.values()).setDescription("The client world weather").setDefaultValue(NoWeatherModule.Weather.CLEAR).build();
      this.timeConfig = (new EnumConfig.Builder<Time>("Time")).setValues(NoWeatherModule.Time.values()).setDescription("The client world time").setDefaultValue(NoWeatherModule.Time.AFTERNOON).build();
   }

   public void onEnable() {
      if (!this.checkNull()) {
         this.prevTime = mc.world.getLevelProperties().method_217();
         if (mc.world.method_8546()) {
            this.prevWeather = NoWeatherModule.Weather.THUNDER;
         } else if (mc.world.method_8419()) {
            this.prevWeather = NoWeatherModule.Weather.RAIN;
         } else {
            this.prevWeather = NoWeatherModule.Weather.CLEAR;
         }

      }
   }

   public void onDisable() {
      if (mc.world != null && this.prevWeather != null) {
         this.setWeather(this.prevWeather);
         mc.world.getLevelProperties().setTimeOfDay(this.prevTime);
      }

   }

   @EventListener
   public void onTickPost(TickEvent.Post event) {
      if (!this.checkNull()) {
         this.setWeather(this.weatherConfig.getValue());
         mc.world.getLevelProperties().setTimeOfDay(((Time)this.timeConfig.getValue()).getTime());
      }

   }

   @EventListener
   public void onPacketInbound(PacketEvent.Inbound event) {
      Packet var3 = event.getPacket();
      if (var3 instanceof GameStateChangeS2CPacket packet) {
         if (packet.getReason() == GameStateChangeS2CPacket.RAIN_STARTED || packet.getReason() == GameStateChangeS2CPacket.RAIN_STOPPED || packet.getReason() == GameStateChangeS2CPacket.RAIN_GRADIENT_CHANGED || packet.getReason() == GameStateChangeS2CPacket.THUNDER_GRADIENT_CHANGED) {
            event.cancel();
         }
      }

      if (event.getPacket() instanceof WorldTimeUpdateS2CPacket) {
         event.cancel();
      }

   }

   private void setWeather(Weather weather) {
      switch (weather.ordinal()) {
         case 0:
            mc.world.getLevelProperties().method_157(false);
            mc.world.method_8519(0.0F);
            mc.world.method_8496(0.0F);
            break;
         case 1:
            mc.world.getLevelProperties().method_157(true);
            mc.world.method_8519(1.0F);
            mc.world.method_8496(0.0F);
            break;
         case 2:
            mc.world.getLevelProperties().method_157(true);
            mc.world.method_8519(2.0F);
            mc.world.method_8496(1.0F);
      }

   }

   private static enum Weather {
      CLEAR,
      RAIN,
      THUNDER;

      // $FF: synthetic method
      private static Weather[] $values() {
         return new Weather[]{CLEAR, RAIN, THUNDER};
      }
   }

   private static enum Time {
      SUNRISE(0L),
      MORNING(3000L),
      NOON(6000L),
      AFTERNOON(9000L),
      SUNSET(12000L),
      EVENING(15000L),
      MIDNIGHT(18000L);

      private final long time;

      @Generated
      private Time(final long time) {
         this.time = time;
      }

      @Generated
      public long getTime() {
         return this.time;
      }

      // $FF: synthetic method
      private static Time[] $values() {
         return new Time[]{SUNRISE, MORNING, NOON, AFTERNOON, SUNSET, EVENING, MIDNIGHT};
      }
   }
}
