package net.tidal.client.impl.module.render;

import lombok.Generated;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.ConfigGroup;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;

public class ModelsModule extends Toggleable {
   public static ModelsModule INSTANCE;
   Config<Float> crystalScale = (new NumberConfig.Builder("Scale")).setMin(0.1F).setMax(1.5F).setDefaultValue(1.0F).setDescription("The scale of the crystal model").build();
   Config<Float> crystalSpin = (new NumberConfig.Builder("Spin")).setMin(0.0F).setMax(10.0F).setDefaultValue(1.0F).setDescription("The spin speed of the crystal model").build();
   Config<Boolean> crystalBounce = (new BooleanConfig.Builder("Bounce")).setDescription("Render the crystal bounce animation").setDefaultValue(true).build();
   Config<Float> crystalBounceHeight = (new NumberConfig.Builder("BounceHeight")).setMin(0.0F).setMax(5.0F).setDefaultValue(1.0F).setVisible(() -> this.crystalBounce.getValue()).setDescription("How pronounced the crystal's up-down bounce is - 1.0 matches vanilla exactly").build();
   Config<Boolean> crystalSpawnAnimation = (new BooleanConfig.Builder("SpawnAnimation")).setDescription("Grows the crystal from nothing over its first few ticks after spawning").setDefaultValue(false).build();
   Config<Integer> crystalAnimationTicks = (new NumberConfig.Builder("AnimationTicks")).setMin(1).setMax(30).setDefaultValue(10).setFormat(" ticks").setVisible(() -> this.crystalSpawnAnimation.getValue()).setDescription("How many ticks the spawn-grow animation takes").build();
   Config<Boolean> crystalHideBottom = (new BooleanConfig.Builder("HideBottom")).setDescription("Hides the crystal's bottom base block").setDefaultValue(false).build();
   Config<Boolean> crystalHideOuter = (new BooleanConfig.Builder("HideOuter")).setDescription("Hides the crystal's outer rotating cage").setDefaultValue(false).build();
   Config<Boolean> crystalHideInner = (new BooleanConfig.Builder("HideInner")).setDescription("Hides the crystal's inner rotating cage").setDefaultValue(false).build();
   Config<Boolean> crystalHideCore = (new BooleanConfig.Builder("HideCore")).setDescription("Hides the crystal's center gem").setDefaultValue(false).build();
   Config<Void> crystalsConfig;
   Config<Boolean> noSwing;
   Config<Boolean> noSneak;
   Config<Float> playerScale;
   Config<Void> playersConfig;

   public ModelsModule() {
      super("Models", "Modify entity models", GuiCategory.RENDER);
      this.crystalsConfig = (new ConfigGroup.Builder("Crystals")).addAll(this.crystalScale, this.crystalSpin, this.crystalBounce, this.crystalBounceHeight, this.crystalSpawnAnimation, this.crystalAnimationTicks, this.crystalHideBottom, this.crystalHideOuter, this.crystalHideInner, this.crystalHideCore).build();
      this.noSwing = (new BooleanConfig.Builder("NoSwing")).setDescription("Freezes other players' limb swing animation instead of letting it play normally").setDefaultValue(false).build();
      this.noSneak = (new BooleanConfig.Builder("NoSneak")).setDescription("Ignores other players' sneaking pose, always rendering them standing upright").setDefaultValue(false).build();
      this.playerScale = (new NumberConfig.Builder("PlayerScale")).setMin(0.5F).setMax(2.0F).setDefaultValue(1.0F).setDescription("Uniformly scales other players' models").build();
      this.playersConfig = (new ConfigGroup.Builder("Players")).addAll(this.noSwing, this.noSneak, this.playerScale).build();
      INSTANCE = this;
   }

   public boolean isBottomHidden() {
      return (Boolean)this.crystalHideBottom.getValue();
   }

   public boolean isOuterHidden() {
      return (Boolean)this.crystalHideOuter.getValue();
   }

   public boolean isInnerHidden() {
      return (Boolean)this.crystalHideInner.getValue();
   }

   public boolean isCoreHidden() {
      return (Boolean)this.crystalHideCore.getValue();
   }

   public boolean isNoSwingEnabled() {
      return (Boolean)this.noSwing.getValue();
   }

   public boolean isNoSneakEnabled() {
      return (Boolean)this.noSneak.getValue();
   }

   public float getCrystalScale(int age) {
      float scale = (Float)this.crystalScale.getValue();
      return (Boolean)this.crystalSpawnAnimation.getValue() && age <= (Integer)this.crystalAnimationTicks.getValue() ? scale * ((float)age / (float)(Integer)this.crystalAnimationTicks.getValue()) : scale;
   }

   @Generated
   public Config<Float> getCrystalScale() {
      return this.crystalScale;
   }

   @Generated
   public Config<Float> getCrystalSpin() {
      return this.crystalSpin;
   }

   @Generated
   public Config<Boolean> getCrystalBounce() {
      return this.crystalBounce;
   }

   @Generated
   public Config<Float> getCrystalBounceHeight() {
      return this.crystalBounceHeight;
   }

   @Generated
   public Config<Boolean> getCrystalSpawnAnimation() {
      return this.crystalSpawnAnimation;
   }

   @Generated
   public Config<Integer> getCrystalAnimationTicks() {
      return this.crystalAnimationTicks;
   }

   @Generated
   public Config<Boolean> getCrystalHideBottom() {
      return this.crystalHideBottom;
   }

   @Generated
   public Config<Boolean> getCrystalHideOuter() {
      return this.crystalHideOuter;
   }

   @Generated
   public Config<Boolean> getCrystalHideInner() {
      return this.crystalHideInner;
   }

   @Generated
   public Config<Boolean> getCrystalHideCore() {
      return this.crystalHideCore;
   }

   @Generated
   public Config<Void> getCrystalsConfig() {
      return this.crystalsConfig;
   }

   @Generated
   public Config<Boolean> getNoSwing() {
      return this.noSwing;
   }

   @Generated
   public Config<Boolean> getNoSneak() {
      return this.noSneak;
   }

   @Generated
   public Config<Float> getPlayerScale() {
      return this.playerScale;
   }

   @Generated
   public Config<Void> getPlayersConfig() {
      return this.playersConfig;
   }
}
