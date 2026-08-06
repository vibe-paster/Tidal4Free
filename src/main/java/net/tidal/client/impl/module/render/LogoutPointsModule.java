package net.tidal.client.impl.module.render;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.UUID;
import lombok.Generated;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRemoveS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket.Action;
import net.minecraft.util.math.Box;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.impl.event.render.RenderWorldEvent;
import net.tidal.client.impl.module.client.ThemeModule;
import net.tidal.client.impl.module.impl.RenderModule;
import net.tidal.client.impl.render.BoxRender;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Easing;
import net.tidal.client.impl.render.animation.Animation;
import net.tidal.eventbus.annotation.EventListener;

public class LogoutPointsModule extends RenderModule {
   Config<Boolean> showDistance = (new BooleanConfig.Builder("Distance")).setDescription("Shows distance from the logout").setDefaultValue(false).build();
   Config<Boolean> showTimePassed = (new BooleanConfig.Builder("TimePassed")).setDescription("Shows time passed since logout").setDefaultValue(false).build();
   private final Map<UUID, LogoutData> onlinePlayers = Maps.newConcurrentMap();
   private final Map<UUID, LogoutData> offlinePlayers = Maps.newConcurrentMap();

   public LogoutPointsModule() {
      super("LogoutPoints", new String[]{"LogoutSpots"}, "Marks nearby logouts", GuiCategory.RENDER);
   }

   public void onDisable() {
      this.onlinePlayers.clear();
      this.offlinePlayers.clear();
   }

   @EventListener
   public void onTick(TickEvent.Post event) {
      if (!this.checkNull()) {
         for(PlayerEntity player : mc.world.method_18456()) {
            if (player != null && player.getGameProfile() != null && !player.equals(mc.player)) {
               this.onlinePlayers.put(player.getGameProfile().getId(), new LogoutData(player));
            }
         }

      }
   }

   @EventListener
   public void onPacketInbound(PacketEvent.Inbound event) {
      if (!this.checkNull()) {
         Packet var5 = event.getPacket();
         if (var5 instanceof PlayerListS2CPacket) {
            PlayerListS2CPacket packet = (PlayerListS2CPacket)var5;
            if (packet.getActions().contains(Action.ADD_PLAYER)) {
               for(PlayerListS2CPacket.Entry player : packet.getPlayerAdditionEntries()) {
                  for(UUID uuid : this.offlinePlayers.keySet()) {
                     if (uuid.equals(player.profile().getId()) && this.offlinePlayers.containsKey(uuid)) {
                        LogoutData data = (LogoutData)this.offlinePlayers.get(uuid);
                        data.setState(false);
                     }
                  }
               }

               this.onlinePlayers.clear();
               return;
            }
         }

         var5 = event.getPacket();
         if (var5 instanceof PlayerRemoveS2CPacket) {
            PlayerRemoveS2CPacket var3 = (PlayerRemoveS2CPacket)var5;
            PlayerRemoveS2CPacket var10000 = var3;

            try {
               var19 = var10000.profileIds();
            } catch (Throwable var10) {
               throw new MatchException(var10.toString(), var10);
            }

            for(UUID uuid2 : var19) {
               for(UUID uuid : this.onlinePlayers.keySet()) {
                  if (uuid.equals(uuid2)) {
                     LogoutData data = (LogoutData)this.onlinePlayers.get(uuid);
                     if (!this.offlinePlayers.containsKey(uuid)) {
                        this.offlinePlayers.put(uuid, data);
                        data.setState(true);
                     }
                  }
               }
            }

            this.onlinePlayers.clear();
         }

      }
   }

   @EventListener
   public void onRenderWorld(RenderWorldEvent.Post event) {
      if (!this.checkNull()) {
         for(UUID uuid : this.offlinePlayers.keySet()) {
            LogoutData data = (LogoutData)this.offlinePlayers.get(uuid);
            if (data != null) {
               double factor = data.getAnimation().getFactor();
               if (!data.getAnimation().getState() && factor <= (double)0.01F) {
                  this.offlinePlayers.remove(uuid);
                  return;
               }

               PlayerEntity offlinePlayer = data.getOfflinePlayer();
               StringBuilder logoutTag = new StringBuilder(offlinePlayer.method_5477().getString() + "'s Logout");
               boolean hasExtraInfo = false;
               if ((Boolean)this.showDistance.getValue()) {
                  hasExtraInfo = true;
                  double dist = Math.sqrt(mc.player.method_5707(offlinePlayer.method_19538()));
                  logoutTag.append(" - ").append(DECIMAL.format(dist)).append("m");
               }

               if ((Boolean)this.showTimePassed.getValue()) {
                  if (!hasExtraInfo) {
                     logoutTag.append(" -");
                  }

                  long seconds = (System.currentTimeMillis() - data.getLogoutTime()) / 1000L;
                  if (seconds < 60L) {
                     logoutTag.append(" ").append(seconds).append("s");
                  } else {
                     long minutes = seconds / 60L;
                     logoutTag.append(" ").append(minutes).append("min");
                  }
               }

               double animFactor = Easing.SMOOTH_STEP.ease(factor);
               Box box = offlinePlayer.method_5829();
               BoxRender.OUTLINE.render(event.getMatrixStack(), box, ColorUtil.withTransparency(ThemeModule.INSTANCE.getPrimaryColor(), (float)animFactor));
               Managers.RENDER.renderNametag(event.getMatrixStack(), box.getHorizontalCenter().add((double)0.0F, box.getLengthY() + (double)0.2F, (double)0.0F), 0.003F, logoutTag.toString(), ColorUtil.withTransparency(-1, (float)animFactor));
            }
         }

      }
   }

   private static class LogoutData {
      private final PlayerEntity offlinePlayer;
      private final long logoutTime;
      private final Animation animation;

      public LogoutData(PlayerEntity offlinePlayer) {
         this.offlinePlayer = offlinePlayer;
         this.logoutTime = System.currentTimeMillis();
         this.animation = new Animation(false, 500.0F);
      }

      public void setState(boolean state) {
         this.animation.setState(state);
      }

      @Generated
      public PlayerEntity getOfflinePlayer() {
         return this.offlinePlayer;
      }

      @Generated
      public long getLogoutTime() {
         return this.logoutTime;
      }

      @Generated
      public Animation getAnimation() {
         return this.animation;
      }
   }
}
