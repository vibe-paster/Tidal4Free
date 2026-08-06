package net.tidal.client.impl.module.misc;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.ConfigGroup;
import net.tidal.client.api.math.NanoTimer;
import net.tidal.client.api.math.Timer;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.WorldEvent;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.impl.imixin.IPlayerInteractEntityC2S;
import net.tidal.client.impl.rotation.ClientRotationEvent;
import net.tidal.client.util.entity.DamageableFakePlayer;
import net.tidal.eventbus.annotation.EventListener;

public class FakePlayerModule extends Toggleable {
   Config<Boolean> crawlingPose = (new BooleanConfig.Builder("Crawling")).setDescription("Sets the player in the crawling pose").setDefaultValue(false).build();
   Config<Boolean> record = (new BooleanConfig.Builder("Record")).setDescription("Will record your movement, toggle this and press play to play the recording").setDefaultValue(false).build();
   Config<Boolean> play = (new BooleanConfig.Builder("Play")).setDefaultValue(false).setDescription("Will play the current recording").build();
   Config<Void> movement;
   private DamageableFakePlayer fakePlayer;
   private boolean clear;
   private int index;
   private final List<PositionShot> positions;
   private final Timer gappleTimer;

   public FakePlayerModule() {
      super("FakePlayer", "Spawns a fake player", GuiCategory.MISCELLANEOUS);
      this.movement = (new ConfigGroup.Builder("Movement")).addAll(this.record, this.play).build();
      this.positions = new ArrayList();
      this.gappleTimer = new NanoTimer();
   }

   public void onEnable() {
      if (!this.checkNull()) {
         this.fakePlayer = new DamageableFakePlayer(mc.player, "FakePlayer");
         this.fakePlayer.spawnPlayer();
      }

   }

   public void onDisable() {
      if (!this.checkNull() && this.fakePlayer != null && !this.fakePlayer.method_31481()) {
         this.fakePlayer.despawnPlayer();
      }

   }

   @EventListener
   public void onWorldDisconnect(WorldEvent.Disconnect event) {
      this.disable();
   }

   @EventListener
   public void onTick(TickEvent.Pre event) {
      if (!this.checkNull() && this.fakePlayer != null) {
         this.fakePlayer.method_18380((Boolean)this.crawlingPose.getValue() ? EntityPose.SWIMMING : EntityPose.STANDING);
         this.fakePlayer.method_5670();
         if (this.gappleTimer.hasPassed(1600)) {
            this.fakePlayer.simulateGappleEat();
            this.gappleTimer.reset();
         }

      }
   }

   @EventListener
   public void onPacketOutbound(PacketEvent.Outbound event) {
      if (!this.checkNull()) {
         Packet var3 = event.getPacket();
         if (var3 instanceof IPlayerInteractEntityC2S) {
            IPlayerInteractEntityC2S packet = (IPlayerInteractEntityC2S)var3;
            if (packet.getInteractType() == InteractType.ATTACK) {
               Entity attacked = packet.getEntity(mc.world);
               if (attacked != this.fakePlayer) {
                  return;
               }

               this.fakePlayer.simulateAttackFrom(mc.world, mc.player);
            }
         }

      }
   }

   @EventListener
   public void onPacketInbound(PacketEvent.Inbound event) {
      if (!this.checkNull() && this.fakePlayer != null) {
         Packet var3 = event.getPacket();
         if (var3 instanceof ExplosionS2CPacket) {
            ExplosionS2CPacket packet = (ExplosionS2CPacket)var3;
            this.fakePlayer.simulateExplosionFrom(mc.world, packet.center());
         }

      }
   }

   @EventListener
   public void onPosition(ClientRotationEvent event) {
      if ((Boolean)this.play.getValue()) {
         this.record.setValue(false);
         if (this.positions.isEmpty()) {
            this.play.setValue(false);
            return;
         }

         if (this.index >= this.positions.size()) {
            this.index = 0;
         }

         PositionShot shot = (PositionShot)this.positions.get(this.index++);
         this.fakePlayer.method_5759(shot.x, shot.y, shot.z, shot.yaw, shot.pitch, 2);
         this.fakePlayer.method_5847(shot.headYaw);
         this.fakePlayer.method_18799(shot.velocity);
      } else if ((Boolean)this.record.getValue()) {
         if (!this.clear) {
            this.clear = true;
            this.positions.clear();
         }

         this.play.setValue(false);
         this.fakePlayer.method_18799(new Vec3d((double)0.0F, (double)0.0F, (double)0.0F));
         this.snapPosition();
      } else if (this.clear) {
         this.clear = false;
      }

   }

   public void snapPosition() {
      double x = mc.player.method_23317();
      double y = mc.player.method_23318();
      double z = mc.player.method_23321();
      float yaw = mc.player.method_36454();
      float headYaw = mc.player.method_5791();
      float bodyYaw = mc.player.method_43078();
      float pitch = mc.player.method_36455();
      Vec3d velocity = mc.player.method_18798();
      PositionShot shot = new PositionShot(x, y, z, yaw, headYaw, bodyYaw, pitch, velocity);
      this.positions.add(shot);
   }

   public static record PositionShot(double x, double y, double z, float yaw, float headYaw, float bodyYaw, float pitch, Vec3d velocity) {
   }
}
