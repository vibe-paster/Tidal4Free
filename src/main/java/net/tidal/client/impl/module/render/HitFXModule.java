package net.tidal.client.impl.module.render;

import java.awt.Color;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.ColorConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.render.RenderWorldEvent;
import net.tidal.client.impl.module.combat.util.DamageUtil;
import net.tidal.client.impl.module.impl.RenderModule;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.eventbus.annotation.EventListener;

public class HitFXModule extends RenderModule {
   public static HitFXModule INSTANCE;
   Config<Mode> mode;
   Config<Color> particleColor;
   Config<Integer> amount;
   Config<Integer> particleSpeed;
   Config<Color> healColor;
   Config<Color> damageColor;
   Config<Boolean> selfOnly;
   Config<Float> scaling;
   private static final long TEXT_LIFETIME_MS = 1000L;
   private final Random random;
   private final Map<Integer, Float> lastHealth;
   private final List<FloatingText> texts;

   public HitFXModule() {
      super("HitFX", "Renders custom particles or floating text when an entity is hit", GuiCategory.RENDER);
      this.mode = (new EnumConfig.Builder<Mode>("Mode")).setValues(HitFXModule.Mode.values()).setDescription("The effect spawned when an entity is hit").setDefaultValue(HitFXModule.Mode.DUST).build();
      this.particleColor = (new ColorConfig.Builder("Color")).setDescription("The particle color").setVisible(() -> this.mode.getValue() == HitFXModule.Mode.DUST).setDefaultValue(new Color(255, 60, 60)).build();
      this.amount = (new NumberConfig.Builder("Amount")).setMin(1).setMax(5).setDefaultValue(2).setVisible(() -> this.mode.getValue() != HitFXModule.Mode.TEXT).setDescription("Particles spawned per hurt tick").build();
      this.particleSpeed = (new NumberConfig.Builder("Speed")).setMin(1).setMax(20).setDefaultValue(4).setVisible(() -> this.mode.getValue() != HitFXModule.Mode.TEXT).setDescription("The initial particle spread speed").build();
      this.healColor = (new ColorConfig.Builder("HealColor")).setVisible(() -> this.mode.getValue() == HitFXModule.Mode.TEXT).setDefaultValue(new Color(80, 220, 80)).build();
      this.damageColor = (new ColorConfig.Builder("DamageColor")).setVisible(() -> this.mode.getValue() == HitFXModule.Mode.TEXT).setDefaultValue(new Color(220, 60, 60)).build();
      this.selfOnly = (new BooleanConfig.Builder("Self")).setDescription("Only reacts to damage you take, not damage other players take").setDefaultValue(false).build();
      this.scaling = (new NumberConfig.Builder("Scaling")).setMin(0.001F).setMax(0.01F).setDefaultValue(0.003F).setVisible(() -> this.mode.getValue() == HitFXModule.Mode.TEXT).setDescription("Text scale falloff with distance - same formula as Nametags' Scaling").build();
      this.random = new Random();
      this.lastHealth = new ConcurrentHashMap();
      this.texts = new CopyOnWriteArrayList();
      INSTANCE = this;
   }

   public void onDisable() {
      this.lastHealth.clear();
      this.texts.clear();
   }

   @EventListener
   public void onTick(TickEvent.Post event) {
      if (!this.checkNull()) {
         for(LivingEntity entity : (Boolean)this.selfOnly.getValue() ? List.of(mc.player) : mc.world.method_18456()) {
            if (this.mode.getValue() == HitFXModule.Mode.TEXT) {
               this.tickHealthText(entity);
            } else if (entity.hurtTime > 0) {
               this.spawnParticles(entity);
            }
         }

      }
   }

   @EventListener
   public void onRenderWorld(RenderWorldEvent.Post event) {
      if (this.mode.getValue() == HitFXModule.Mode.TEXT && !this.texts.isEmpty()) {
         long now = System.currentTimeMillis();

         for(FloatingText text : this.texts) {
            long elapsed = now - text.spawnTime();
            if (elapsed >= 1000L) {
               this.texts.remove(text);
            } else {
               float progress = (float)elapsed / 1000.0F;
               Vec3d renderPos = text.pos().add((double)0.0F, (double)progress * (double)0.75F, (double)0.0F);
               int color = ColorUtil.withTransparency(text.color(), 1.0F - progress);
               Managers.RENDER.renderNametag(event.getMatrixStack(), renderPos, (Float)this.scaling.getValue(), text.text(), color);
            }
         }

      }
   }

   private void spawnParticles(LivingEntity entity) {
      double s = (double)(Integer)this.particleSpeed.getValue() / (double)50.0F;

      for(int i = 0; i < (Integer)this.amount.getValue(); ++i) {
         double x = entity.method_23317();
         double y = entity.method_23318() + this.random.nextDouble() * (double)entity.method_17682();
         double z = entity.method_23321();
         double vx = (this.random.nextDouble() * (double)2.0F - (double)1.0F) * s;
         double vy = (this.random.nextDouble() * (double)2.0F - (double)1.0F) * s;
         double vz = (this.random.nextDouble() * (double)2.0F - (double)1.0F) * s;
         switch (((Mode)this.mode.getValue()).ordinal()) {
            case 0:
               mc.world.method_8406(new DustParticleEffect(((Color)this.particleColor.getValue()).getRGB() & 16777215, 1.3F), x, y, z, vx, vy, vz);
               break;
            case 1:
               mc.world.method_8406(ParticleTypes.CRIT, x, y, z, vx, vy, vz);
               break;
            case 2:
               mc.world.method_8406(ParticleTypes.HEART, x, y, z, vx, vy, vz);
               break;
            case 3:
               mc.world.method_8406(ParticleTypes.FLAME, x, y, z, vx, vy, vz);
            case 4:
         }
      }

   }

   private void tickHealthText(LivingEntity entity) {
      float health = DamageUtil.getHealth(entity);
      Float previous = (Float)this.lastHealth.put(entity.method_5628(), health);
      if (previous != null) {
         float delta = health - previous;
         if (!(Math.abs(delta) < 0.01F)) {
            Color color = delta > 0.0F ? (Color)this.healColor.getValue() : (Color)this.damageColor.getValue();
            String text = (delta > 0.0F ? "+" : "") + DECIMAL.format((double)delta);
            this.texts.add(new FloatingText(entity.method_19538().add((double)0.0F, (double)entity.method_17682() + 0.3, (double)0.0F), text, color.getRGB(), System.currentTimeMillis()));
         }
      }
   }

   private static record FloatingText(Vec3d pos, String text, int color, long spawnTime) {
   }

   private static enum Mode {
      DUST,
      CRIT,
      HEART,
      FLAME,
      TEXT;

      // $FF: synthetic method
      private static Mode[] $values() {
         return new Mode[]{DUST, CRIT, HEART, FLAME, TEXT};
      }
   }
}
