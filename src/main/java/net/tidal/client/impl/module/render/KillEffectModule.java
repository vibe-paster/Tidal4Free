package net.tidal.client.impl.module.render;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.particle.FireworksSparkParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.Tidal;
import net.tidal.client.api.config.ColorConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.config.SoundListConfig;
import net.tidal.client.api.config.ToggleableConfigGroup;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.entity.EntityDeathEvent;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.impl.module.impl.RenderModule;
import net.tidal.client.mixin.network.packet.c2s.AccessorPlayerInteractC2SPacket;
import net.tidal.eventbus.annotation.EventListener;

public class KillEffectModule extends RenderModule {
   public static KillEffectModule INSTANCE;
   private static final long ATTACK_CREDIT_WINDOW_MS = 3000L;
   private static final double BURST_SIZE = (double)0.5F;
   private static final int BURST_AMOUNT = 4;
   Config<Mode> mode;
   Config<Integer> thunderStrikes;
   Config<Color> fireworkColorA;
   Config<Color> fireworkColorB;
   Config<Color> flameColor;
   Config<Collection<String>> killSoundFiles;
   Config<Boolean> killSound;
   private final Map<Integer, Long> recentAttacks;
   private final Random random;
   private int fireworkParticleIndex;

   public KillEffectModule() {
      super("KillEffect", "Plays a cosmetic effect where an enemy you killed died", GuiCategory.RENDER);
      this.mode = (new EnumConfig.Builder<Mode>("Mode")).setValues(KillEffectModule.Mode.values()).setDescription("The effect played where the entity died").setDefaultValue(KillEffectModule.Mode.THUNDER).build();
      this.thunderStrikes = (new NumberConfig.Builder("Strikes")).setMin(1).setMax(5).setDefaultValue(1).setVisible(() -> this.mode.getValue() == KillEffectModule.Mode.THUNDER).setDescription("How many bolts strike at once, all on the same tick").build();
      this.fireworkColorA = (new ColorConfig.Builder("ColorA")).setVisible(() -> this.mode.getValue() == KillEffectModule.Mode.FIREWORK).setDescription("The first particle color in the burst").setDefaultValue(Color.RED).build();
      this.fireworkColorB = (new ColorConfig.Builder("ColorB")).setVisible(() -> this.mode.getValue() == KillEffectModule.Mode.FIREWORK).setDescription("The second particle color in the burst").setDefaultValue(Color.YELLOW).build();
      this.flameColor = (new ColorConfig.Builder("Color")).setVisible(() -> this.mode.getValue() == KillEffectModule.Mode.FLAMES).setDescription("The color of the flame particles").setDefaultValue(new Color(255, 90, 0)).build();
      this.killSoundFiles = (new SoundListConfig.Builder("Sounds")).setDescription("Drop .wav/.mp3 files into the killsound folder, then pick which ones to use here - one is chosen at random each kill when more than one is selected. Use \".killeffects killsound refresh\" to see newly-added files without restarting").build();
      this.killSound = (new ToggleableConfigGroup.Builder("KillSound")).addAll(this.killSoundFiles).setDefaultValue(false).setDescription("Plays a random sound from the selection below whenever you kill another player").build();
      this.recentAttacks = new ConcurrentHashMap();
      this.random = new Random();
      INSTANCE = this;
   }

   public void onDisable() {
      this.recentAttacks.clear();
   }

   @EventListener
   public void onPacketOutbound(PacketEvent.Outbound event) {
      if (!this.checkNull()) {
         Packet var3 = event.getPacket();
         if (var3 instanceof PlayerInteractEntityC2SPacket) {
            PlayerInteractEntityC2SPacket packet = (PlayerInteractEntityC2SPacket)var3;
            AccessorPlayerInteractC2SPacket accessor = (AccessorPlayerInteractC2SPacket)packet;
            if (accessor.getInteractType() != PlayerInteractEntityC2SPacket.ATTACK) {
               return;
            }

            this.recentAttacks.put(accessor.getEntityId(), System.currentTimeMillis());
            return;
         }
      }

   }

   @EventListener
   public void onEntityDeath(EntityDeathEvent event) {
      if (!this.checkNull()) {
         Entity entity = event.getEntity();
         Long attackedAt = (Long)this.recentAttacks.remove(entity.method_5628());
         if (attackedAt != null && System.currentTimeMillis() - attackedAt <= 3000L) {
            Vec3d pos = entity.getPos();
            switch (((Mode)this.mode.getValue()).ordinal()) {
               case 0 -> this.triggerThunder(pos);
               case 1 -> this.triggerFirework(pos);
               case 2 -> this.triggerFlames(pos);
            }

            if ((Boolean)this.killSound.getValue() && entity instanceof PlayerEntity) {
               this.triggerKillSound();
            }

         }
      }
   }

   private void triggerKillSound() {
      List<String> sounds = new ArrayList(this.killSoundFiles.getValue());
      if (!sounds.isEmpty()) {
         String chosen = (String)sounds.get(this.random.nextInt(sounds.size()));
         Managers.SOUND.play(Tidal.CONFIG.getKillSoundDirectory(), chosen);
      }
   }

   private void triggerThunder(Vec3d pos) {
      for(int i = 0; i < (Integer)this.thunderStrikes.getValue(); ++i) {
         LightningEntity lightning = new LightningEntity(EntityType.LIGHTNING_BOLT, mc.world);
         lightning.method_23327(pos.x, pos.y, pos.z);
         mc.world.addEntity(lightning);
      }

   }

   private void triggerFirework(Vec3d pos) {
      int colorA = ((Color)this.fireworkColorA.getValue()).getRGB();
      int colorB = ((Color)this.fireworkColorB.getValue()).getRGB();
      Vec3d center = pos.add((double)0.0F, (double)1.0F, (double)0.0F);
      this.fireworkParticleIndex = 0;
      this.explosionBurst(center, (x, y, z, vx, vy, vz) -> {
         int color = this.fireworkParticleIndex++ % 2 == 0 ? colorA : colorB;
         Particle patt0$temp = mc.particleManager.addParticle(ParticleTypes.FIREWORK, x, y, z, vx, vy, vz);
         if (patt0$temp instanceof FireworksSparkParticle.Explosion explosion) {
            explosion.setTrail(false);
            explosion.setFlicker(false);
            explosion.method_3093(color);
         }

      });
   }

   private void triggerFlames(Vec3d pos) {
      int color = ((Color)this.flameColor.getValue()).getRGB() & 16777215;
      Vec3d center = pos.add((double)0.0F, (double)1.0F, (double)0.0F);
      this.explosionBurst(center, (x, y, z, vx, vy, vz) -> mc.world.method_8406(new DustParticleEffect(color, 1.5F), x, y, z, vx, vy, vz));
   }

   private void explosionBurst(Vec3d center, BurstParticleSpawner spawner) {
      for(int i = -4; i <= 4; ++i) {
         for(int j = -4; j <= 4; ++j) {
            for(int k = -4; k <= 4; ++k) {
               double g = (double)j + (this.random.nextDouble() - this.random.nextDouble()) * (double)0.5F;
               double h = (double)i + (this.random.nextDouble() - this.random.nextDouble()) * (double)0.5F;
               double l = (double)k + (this.random.nextDouble() - this.random.nextDouble()) * (double)0.5F;
               double m = Math.sqrt(g * g + h * h + l * l) / (double)0.5F + this.random.nextGaussian() * 0.05;
               spawner.spawn(center.x, center.y, center.z, g / m, h / m, l / m);
               if (i != -4 && i != 4 && j != -4 && j != 4) {
                  k += 7;
               }
            }
         }
      }

   }

   private static enum Mode {
      THUNDER,
      FIREWORK,
      FLAMES;

      // $FF: synthetic method
      private static Mode[] $values() {
         return new Mode[]{THUNDER, FIREWORK, FLAMES};
      }
   }

   @FunctionalInterface
   private interface BurstParticleSpawner {
      void spawn(double var1, double var3, double var5, double var7, double var9, double var11);
   }
}
