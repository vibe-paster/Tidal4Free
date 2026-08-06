package net.tidal.client.impl.module.render;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import lombok.Generated;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.ConfigGroup;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.config.RegistryConfig;
import net.tidal.client.api.config.ToggleableConfigGroup;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.event.entity.EntityHurtEvent;
import net.tidal.client.impl.event.entity.RenderOnFireEvent;
import net.tidal.client.impl.event.gui.hud.HudOverlayEvent;
import net.tidal.client.impl.event.gui.hud.OverlayEvent;
import net.tidal.client.impl.event.particle.BlockBreakParticleEvent;
import net.tidal.client.impl.event.particle.EmitParticleEvent;
import net.tidal.client.impl.event.particle.ParticleEvent;
import net.tidal.client.impl.event.render.GlyphShadowEvent;
import net.tidal.client.impl.event.render.RenderBlockEvent;
import net.tidal.client.impl.event.render.RenderEntityWorldEvent;
import net.tidal.client.impl.event.render.RenderFloatingItemEvent;
import net.tidal.client.impl.event.render.RenderNauseaEvent;
import net.tidal.client.impl.event.render.TiltViewEvent;
import net.tidal.client.impl.event.render.entity.feature.RenderArmorEvent;
import net.tidal.client.impl.event.toast.RenderGuiToastEvent;
import net.tidal.client.impl.module.impl.RenderModule;
import net.tidal.eventbus.annotation.EventListener;

public class NoRenderModule extends RenderModule {
   public static NoRenderModule INSTANCE;
   Config<Boolean> hurtCamConfig = (new BooleanConfig.Builder("HurtCam")).setDescription("Cancels the camera shake when taking damage").setDefaultValue(true).build();
   Config<Boolean> armorConfig = (new BooleanConfig.Builder("Armor")).setDescription("Removes armor rendering").setDefaultValue(false).build();
   Config<Boolean> fireOverlay = (new BooleanConfig.Builder("Fire")).setDescription("Cancels the burning screen overlay").setDefaultValue(true).build();
   Config<Boolean> waterOverlay = (new BooleanConfig.Builder("Water")).setDescription("Cancels the water screen overlay").setDefaultValue(true).build();
   Config<Boolean> frostbiteOverlay = (new BooleanConfig.Builder("Frostbite")).setDescription("Cancels the water screen overlay").setDefaultValue(true).build();
   Config<Boolean> blockOverlay = (new BooleanConfig.Builder("Blocks")).setDescription("Cancels the block screen overlay").setDefaultValue(true).build();
   Config<Boolean> spyglassOverlay = (new BooleanConfig.Builder("Spyglass")).setDescription("Cancels the spyglass overlay").setDefaultValue(false).build();
   Config<Boolean> bossBarOverlay = (new BooleanConfig.Builder("BossBar")).setDescription("Cancels the boss bar screen overlay").setDefaultValue(false).build();
   Config<Boolean> portalOverlay = (new BooleanConfig.Builder("Portal")).setDescription("Cancels the nether portal screen overlay").setDefaultValue(false).build();
   Config<Void> overlayConfig;
   Config<Boolean> totemEffects;
   Config<Integer> totemParticles;
   Config<Integer> totemTicks;
   Config<Boolean> fireEffect;
   Config<Boolean> hurt;
   Config<Void> effectConfig;
   Config<Boolean> explosionsConfig;
   Config<Boolean> statusEffectsConfig;
   Config<Boolean> fireworkConfig;
   Config<Boolean> splashConfig;
   Config<Boolean> portalConfig;
   Config<Boolean> drippingBlocksConfig;
   Config<Boolean> walkingConfig;
   Config<Boolean> eatingConfig;
   Config<Boolean> breakingConfig;
   Config<Void> particlesConfig;
   Config<Boolean> potionsHud;
   Config<Boolean> itemName;
   Config<Boolean> toastConfig;
   Config<Boolean> textShadow;
   Config<Void> hudConfig;
   Config<Collection<Block>> blockBlackListConfig;
   Config<Boolean> blocksConfig;
   Config<Boolean> hideCrystals;
   Config<Boolean> hidePlayers;
   Config<Void> entitiesConfig;
   Config<Boolean> nauseaConfig;
   Config<Boolean> blindnessConfig;
   Config<Boolean> totemConfig;
   private static final VertexConsumerProvider INVISIBLE_PROVIDER = (layer) -> newInvisibleConsumer();
   private final Set<ParticleType<?>> drippingParticles;

   private static VertexConsumer newInvisibleConsumer() {
      return new VertexConsumer() {
         public VertexConsumer method_22912(float x, float y, float z) {
            return this;
         }

         public VertexConsumer method_1336(int red, int green, int blue, int alpha) {
            return this;
         }

         public VertexConsumer method_22913(float u, float v) {
            return this;
         }

         public VertexConsumer method_60796(int u, int v) {
            return this;
         }

         public VertexConsumer method_22921(int u, int v) {
            return this;
         }

         public VertexConsumer method_22914(float x, float y, float z) {
            return this;
         }
      };
   }

   public NoRenderModule() {
      super("NoRender", "Prevents certain game elements from rendering", GuiCategory.RENDER);
      this.overlayConfig = (new ConfigGroup.Builder("Overlays")).addAll(this.fireOverlay, this.waterOverlay, this.frostbiteOverlay, this.blockOverlay, this.spyglassOverlay, this.bossBarOverlay, this.portalOverlay).build();
      this.totemEffects = (new BooleanConfig.Builder("TotemEffects")).setDescription("Cancels the totem effects when a player pops").setDefaultValue(false).build();
      this.totemParticles = (new NumberConfig.Builder("TotemParticles")).setMin(3).setDefaultValue(16).setMax(16).setVisible(() -> !(Boolean)this.totemEffects.getValue()).setDescription("The number of particles for the totem effect").build();
      this.totemTicks = (new NumberConfig.Builder("TotemTicks")).setMin(5).setDefaultValue(30).setMax(30).setVisible(() -> !(Boolean)this.totemEffects.getValue()).setDescription("The time in ticks that the totem effect will last").build();
      this.fireEffect = (new BooleanConfig.Builder("EntityFire")).setDescription("Cancels the fire effect on entities").setDefaultValue(false).build();
      this.hurt = (new BooleanConfig.Builder("Hurt")).setDescription("Cancels the red effect when you hurt a entity").setDefaultValue(false).build();
      this.effectConfig = (new ConfigGroup.Builder("Effects")).addAll(this.totemEffects, this.totemParticles, this.totemTicks, this.fireEffect, this.hurt).build();
      this.explosionsConfig = (new BooleanConfig.Builder("Explosion")).setDescription("Cancels the explosion particles").setDefaultValue(false).build();
      this.statusEffectsConfig = (new BooleanConfig.Builder("StatusEffect")).setDescription("Cancels the potion effect particles").setDefaultValue(false).build();
      this.fireworkConfig = (new BooleanConfig.Builder("Firework")).setDescription("Cancels the firework particles").setDefaultValue(false).build();
      this.splashConfig = (new BooleanConfig.Builder("BottleSplash")).setDescription("Cancels the bottle splash particles").setDefaultValue(false).build();
      this.portalConfig = (new BooleanConfig.Builder("Portal")).setDescription("Cancels the portal particles").setDefaultValue(false).build();
      this.drippingBlocksConfig = (new BooleanConfig.Builder("DrippingBlocks")).setDescription("Cancels the block dripping particles").setDefaultValue(false).build();
      this.walkingConfig = (new BooleanConfig.Builder("Walking")).setDescription("Cancels the walking particles").setDefaultValue(false).build();
      this.eatingConfig = (new BooleanConfig.Builder("Eating")).setDescription("Cancels the eating particles").setDefaultValue(false).build();
      this.breakingConfig = (new BooleanConfig.Builder("Breaking")).setDescription("Cancels the block breaking particles").setDefaultValue(false).build();
      this.particlesConfig = (new ConfigGroup.Builder("Particles")).addAll(this.explosionsConfig, this.statusEffectsConfig, this.fireworkConfig, this.splashConfig, this.portalConfig, this.drippingBlocksConfig, this.walkingConfig, this.eatingConfig, this.breakingConfig).build();
      this.potionsHud = (new BooleanConfig.Builder("PotionEffects")).setDescription("Cancels the status effects hud element").setDefaultValue(false).build();
      this.itemName = (new BooleanConfig.Builder("ItemName")).setDescription("Cancels the item name hud element").setDefaultValue(false).build();
      this.toastConfig = (new BooleanConfig.Builder("Toast")).setDescription("Cancels the toast hud element").setDefaultValue(true).build();
      this.textShadow = (new BooleanConfig.Builder("TextShadow")).setDescription("Reduces the vanilla text shadow").setDefaultValue(false).build();
      this.hudConfig = (new ConfigGroup.Builder("HUD")).addAll(this.potionsHud, this.itemName, this.toastConfig, this.textShadow).build();
      this.blockBlackListConfig = (new RegistryConfig.Builder("Blacklist")).setValues(Blocks.CAVE_VINES, Blocks.CAVE_VINES_PLANT).setRegistry(Registries.BLOCK).setDescription("List of blocks that you dont want to render").build();
      this.blocksConfig = (new ToggleableConfigGroup.Builder("Blocks")).add(this.blockBlackListConfig).setDefaultValue(false).build();
      this.hideCrystals = (new BooleanConfig.Builder("Crystals")).setDescription("Removes the end crystal texture/model").setDefaultValue(false).build();
      this.hidePlayers = (new BooleanConfig.Builder("Players")).setDescription("Removes other players' texture/model").setDefaultValue(false).build();
      this.entitiesConfig = (new ConfigGroup.Builder("Entities")).addAll(this.hideCrystals, this.hidePlayers).build();
      this.nauseaConfig = (new BooleanConfig.Builder("Nausea")).setDescription("Cancels the nausea effect").setDefaultValue(false).build();
      this.blindnessConfig = (new BooleanConfig.Builder("Blindness")).setDescription("Cancels the blindness effect").setDefaultValue(false).build();
      this.totemConfig = (new BooleanConfig.Builder("Totem")).setDescription("Cancels the totem pop animation").setDefaultValue(false).build();
      this.drippingParticles = new HashSet(Set.of(ParticleTypes.FALLING_OBSIDIAN_TEAR, ParticleTypes.DRIPPING_OBSIDIAN_TEAR, ParticleTypes.LANDING_OBSIDIAN_TEAR, ParticleTypes.FALLING_DRIPSTONE_WATER, ParticleTypes.DRIPPING_DRIPSTONE_WATER, ParticleTypes.FALLING_DRIPSTONE_LAVA, ParticleTypes.DRIPPING_DRIPSTONE_LAVA, ParticleTypes.FALLING_LAVA, ParticleTypes.DRIPPING_LAVA, ParticleTypes.FALLING_WATER, ParticleTypes.DRIPPING_WATER, ParticleTypes.FALLING_HONEY, ParticleTypes.DRIPPING_HONEY, ParticleTypes.FALLING_NECTAR));
      INSTANCE = this;
      this.blockBlackListConfig.addObserver((v) -> this.reload(true));
      this.blocksConfig.addObserver((v) -> this.reload(true));
   }

   @EventListener
   public void onTiltView(TiltViewEvent event) {
      if ((Boolean)this.hurtCamConfig.getValue()) {
         event.cancel();
      }

   }

   @EventListener
   public void onRenderArmor(RenderArmorEvent event) {
      if ((Boolean)this.armorConfig.getValue()) {
         event.cancel();
      }

   }

   @EventListener
   public void onFireOverlay(OverlayEvent.Fire event) {
      if ((Boolean)this.fireOverlay.getValue()) {
         event.cancel();
      }

   }

   @EventListener
   public void onWaterOverlay(OverlayEvent.Water event) {
      if ((Boolean)this.waterOverlay.getValue()) {
         event.cancel();
      }

   }

   @EventListener
   public void onBlocksOverlay(OverlayEvent.Blocks event) {
      if ((Boolean)this.blockOverlay.getValue()) {
         event.cancel();
      }

   }

   @EventListener
   public void onFrostbiteOverlay(OverlayEvent.Frostbite event) {
      if ((Boolean)this.frostbiteOverlay.getValue()) {
         event.cancel();
      }

   }

   @EventListener
   public void onSpyglassOverlay(OverlayEvent.Spyglass event) {
      if ((Boolean)this.spyglassOverlay.getValue()) {
         event.cancel();
      }

   }

   @EventListener
   public void onPortalOverlay(OverlayEvent.Portal event) {
      if ((Boolean)this.portalOverlay.getValue()) {
         event.cancel();
      }

   }

   @EventListener
   public void onBossBarOverlay(OverlayEvent.BossBar event) {
      if ((Boolean)this.bossBarOverlay.getValue()) {
         event.cancel();
      }

   }

   @EventListener
   public void onParticle(ParticleEvent event) {
      if (this.shouldCancelParticle(event.getParticleType())) {
         event.cancel();
      }

   }

   @EventListener
   public void onBlockBreakParticle(BlockBreakParticleEvent event) {
      if ((Boolean)this.breakingConfig.getValue()) {
         event.cancel();
      }

   }

   @EventListener
   public void onPotionsHudOverlay(HudOverlayEvent.Potions event) {
      if ((Boolean)this.potionsHud.getValue()) {
         event.cancel();
      }

   }

   @EventListener
   public void onItemNameHudOverlay(HudOverlayEvent.ItemName event) {
      if ((Boolean)this.itemName.getValue()) {
         event.cancel();
      }

   }

   @EventListener
   public void onRenderGuiToast(RenderGuiToastEvent event) {
      if ((Boolean)this.toastConfig.getValue()) {
         event.cancel();
      }

   }

   @EventListener
   public void onRenderNausea(RenderNauseaEvent event) {
      if ((Boolean)this.nauseaConfig.getValue()) {
         event.cancel();
      }

   }

   @EventListener
   public void onRenderEntityFire(RenderOnFireEvent event) {
      if ((Boolean)this.fireEffect.getValue()) {
         event.cancel();
      }

   }

   @EventListener
   public void onRenderFloatingItem(RenderFloatingItemEvent event) {
      if ((Boolean)this.totemConfig.getValue() && event.getStack().getItem() == Items.TOTEM_OF_UNDYING) {
         event.cancel();
      }

   }

   @EventListener
   public void onGlyphShadow(GlyphShadowEvent event) {
      if ((Boolean)this.textShadow.getValue()) {
         event.cancel();
         event.setShadowOffset(0.5F);
      }

   }

   @EventListener
   public void onEmitParticle(EmitParticleEvent event) {
      if (event.getEffect() == ParticleTypes.TOTEM_OF_UNDYING) {
         if ((Boolean)this.totemEffects.getValue()) {
            event.cancel();
            event.setMaxCount(0);
         } else {
            event.setMaxCount((Integer)this.totemParticles.getValue());
            event.setMaxTicks((Integer)this.totemTicks.getValue());
         }
      }
   }

   @EventListener
   public void onEntityHurt(EntityHurtEvent event) {
      if ((Boolean)this.hurt.getValue()) {
         event.cancel();
      }

   }

   @EventListener(
      priority = 100
   )
   public void onRenderEntity(RenderEntityWorldEvent event) {
      Entity entity = event.getEntity();
      if ((Boolean)this.hideCrystals.getValue() && entity instanceof EndCrystalEntity || (Boolean)this.hidePlayers.getValue() && entity instanceof PlayerEntity && entity != mc.player) {
         event.cancel();
         event.setVertexConsumerProvider(INVISIBLE_PROVIDER);
      }

   }

   @EventListener
   public void onRenderBlock(RenderBlockEvent event) {
      if ((Boolean)this.blocksConfig.getValue()) {
         Block block = event.getState().method_26204();
         if (((Collection)this.blockBlackListConfig.getValue()).contains(block)) {
            event.cancel();
         }

      }
   }

   private boolean shouldCancelParticle(ParticleType<?> type) {
      return type == ParticleTypes.ENTITY_EFFECT && (Boolean)this.statusEffectsConfig.getValue() || (type == ParticleTypes.EXPLOSION || type == ParticleTypes.EXPLOSION_EMITTER) && (Boolean)this.explosionsConfig.getValue() || type == ParticleTypes.FIREWORK && (Boolean)this.fireworkConfig.getValue() || (type == ParticleTypes.EFFECT || type == ParticleTypes.INSTANT_EFFECT) && (Boolean)this.splashConfig.getValue() || (type == ParticleTypes.PORTAL || type == ParticleTypes.REVERSE_PORTAL) && (Boolean)this.portalConfig.getValue() || type == ParticleTypes.BLOCK && (Boolean)this.walkingConfig.getValue() || type == ParticleTypes.ITEM && (Boolean)this.eatingConfig.getValue() || this.drippingParticles.contains(type) && (Boolean)this.drippingBlocksConfig.getValue();
   }

   @Generated
   public Config<Boolean> getPotionsHud() {
      return this.potionsHud;
   }
}
