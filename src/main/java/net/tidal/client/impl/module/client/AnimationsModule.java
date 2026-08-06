package net.tidal.client.impl.module.client;

import java.awt.Color;
import lombok.Generated;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.ColorConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.ConfigGroup;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.config.ToggleableConfigGroup;
import net.tidal.client.api.module.Concurrent;
import net.tidal.client.api.module.GuiCategory;

public class AnimationsModule extends Concurrent {
   public static AnimationsModule INSTANCE;
   Config<Boolean> speedmineEarlyShrink = (new BooleanConfig.Builder("EarlyShrink")).setDescription("Shrinks the speedmine box in from full size before it grows outward with mining progress").setDefaultValue(false).build();
   Config<Boolean> speedmineEarlyGrow = (new BooleanConfig.Builder("EarlyGrow")).setDescription("The inverse of EarlyShrink - grows the speedmine box out from a point before it settles into its normal mining-progress animation").setDefaultValue(false).build();
   Config<Boolean> speedmineGroup;
   Config<Boolean> autoCrystalSmoothTracking;
   Config<Double> autoCrystalTrackingSpeed;
   Config<Boolean> autoCrystalFade;
   Config<Void> autoCrystalConfig;
   Config<Boolean> pistonCrystalFade;
   Config<Void> pistonCrystalConfig;
   Config<PlacementMode> placementMode;
   Config<Void> placementsConfig;
   Config<GuiFill> guiFillMode;
   Config<Float> guiFillAlpha;
   Config<Float> guiGradientFactor;
   Config<Color> guiGradientColor;
   Config<Integer> guiFlowSpeed;
   Config<Float> guiFlowFactor;
   Config<Integer> guiLiquidSpeed;
   Config<Float> guiLiquidFactor;
   Config<Boolean> guiGroup;
   Config<Float> bloomWidth;
   Config<Float> bloomIntensity;
   Config<Float> bloomOpacity;
   Config<Integer> bloomQuality;
   Config<Boolean> bloomGroup;

   public AnimationsModule() {
      super("Animations", "Customize animations used by other modules", GuiCategory.CLIENT);
      this.speedmineGroup = (new ToggleableConfigGroup.Builder("Speedmine")).addAll(this.speedmineEarlyShrink, this.speedmineEarlyGrow).setDefaultValue(false).setDescription("Animation overrides for the Speedmine block-break box").build();
      this.autoCrystalSmoothTracking = (new BooleanConfig.Builder("SmoothTracking")).setDescription("Smoothly moves the placement box from one block to another instead of just fading between them").setDefaultValue(false).build();
      this.autoCrystalTrackingSpeed = (new NumberConfig.Builder("Speed")).setMin((double)1.0F).setMax((double)20.0F).setDefaultValue((double)6.0F).setDescription("How quickly the placement box catches up to a new block - lower adds more delay/lag behind the target").setVisible(() -> this.autoCrystalSmoothTracking.getValue()).build();
      this.autoCrystalFade = (new BooleanConfig.Builder("Fade")).setDescription("Fades the placement box in and out instead of snapping straight to full opacity").setDefaultValue(true).build();
      this.autoCrystalConfig = (new ConfigGroup.Builder("AutoCrystal")).addAll(this.autoCrystalSmoothTracking, this.autoCrystalTrackingSpeed, this.autoCrystalFade).setDescription("Animation overrides for the AutoCrystal placement box").build();
      this.pistonCrystalFade = (new BooleanConfig.Builder("Fade")).setDescription("Fades the piston/crystal/redstone placement boxes in instead of snapping straight to full opacity").setDefaultValue(true).build();
      this.pistonCrystalConfig = (new ConfigGroup.Builder("PistonCrystal")).addAll(this.pistonCrystalFade).setDescription("Animation overrides for the PistonCrystal placement boxes").build();
      this.placementMode = (new EnumConfig.Builder<PlacementMode>("Mode")).setValues(AnimationsModule.PlacementMode.values()).setDescription("Fade smoothly fades in/out at full size; Flash holds near full opacity before swiftly cutting to 0; Expand pops the box outward from a point to full size").setDefaultValue(AnimationsModule.PlacementMode.FADE).build();
      this.placementsConfig = (new ConfigGroup.Builder("Placements")).addAll(this.placementMode).setDescription("Animation overrides for generic block placement highlight boxes (Scaffold, Filler, Trap, etc.)").build();
      this.guiFillMode = (new EnumConfig.Builder<GuiFill>("FillMode")).setValues(AnimationsModule.GuiFill.values()).setDescription("The shader style used to fill the ClickGUI background").setDefaultValue(AnimationsModule.GuiFill.DEFAULT).build();
      this.guiFillAlpha = (new NumberConfig.Builder("FillAlpha")).setMin(0.0F).setMax(1.0F).setDefaultValue(1.0F).setDescription("Opacity for the shader fill").build();
      this.guiGradientFactor = (new NumberConfig.Builder("GradientFactor")).setMin(0.1F).setDefaultValue(5.0F).setMax(10.0F).setVisible(() -> this.guiFillMode.getValue() == AnimationsModule.GuiFill.GRADIENT).setDescription("The separation between gradient layers").build();
      this.guiGradientColor = (new ColorConfig.Builder("GradientColor")).setTransparency(true).setDescription("The color for the gradient").setVisible(() -> this.guiFillMode.getValue() == AnimationsModule.GuiFill.GRADIENT).setDefaultValue(Color.WHITE).build();
      this.guiFlowSpeed = (new NumberConfig.Builder("FlowLayers")).setMin(1).setDefaultValue(10).setMax(10).setVisible(() -> this.guiFillMode.getValue() == AnimationsModule.GuiFill.FLOW).setDescription("The number of overlapping flow layers").build();
      this.guiFlowFactor = (new NumberConfig.Builder("FlowFactor")).setMin(0.1F).setDefaultValue(0.6F).setMax(1.0F).setVisible(() -> this.guiFillMode.getValue() == AnimationsModule.GuiFill.FLOW).setDescription("The strength of the flow distortion").build();
      this.guiLiquidSpeed = (new NumberConfig.Builder("LiquidLayers")).setMin(1).setDefaultValue(5).setMax(10).setVisible(() -> this.guiFillMode.getValue() == AnimationsModule.GuiFill.LIQUID).setDescription("The number of overlapping liquid layers").build();
      this.guiLiquidFactor = (new NumberConfig.Builder("LiquidFactor")).setMin(1.0F).setDefaultValue(5.0F).setMax(10.0F).setVisible(() -> this.guiFillMode.getValue() == AnimationsModule.GuiFill.LIQUID).setDescription("The intensity of the liquid distortion").build();
      this.guiGroup = (new ToggleableConfigGroup.Builder("Shaders")).addAll(this.guiFillMode, this.guiFillAlpha, this.guiGradientFactor, this.guiGradientColor, this.guiFlowSpeed, this.guiFlowFactor, this.guiLiquidSpeed, this.guiLiquidFactor).setDefaultValue(false).setDescription("Fills the ClickGUI background with an animated shader").build();
      this.bloomWidth = (new NumberConfig.Builder("Width")).setMin(0.0F).setMax(5.0F).setDefaultValue(1.5F).setDescription("The base line width the glow passes grow outward from").build();
      this.bloomIntensity = (new NumberConfig.Builder("Intensity")).setMin(0.0F).setMax(5.0F).setDefaultValue(1.5F).setDescription("The brightness of the glow").build();
      this.bloomOpacity = (new NumberConfig.Builder("BlurOpacity")).setMin(0.0F).setMax(1.0F).setDefaultValue(0.4F).setDescription("Caps how opaque the glow can get, independent of Intensity").build();
      this.bloomQuality = (new NumberConfig.Builder("Quality")).setMin(1).setMax(5).setDefaultValue(2).setDescription("How many layered glow passes are drawn - higher is smoother but more expensive").build();
      this.bloomGroup = (new ToggleableConfigGroup.Builder("Bloom")).addAll(this.bloomWidth, this.bloomIntensity, this.bloomOpacity, this.bloomQuality).setDefaultValue(false).setDescription("Adds a radiant glow to Chams Wire, HoleESP, BlockHighlight, Speedmine and block placement lines").build();
      INSTANCE = this;
   }

   public boolean isSpeedmineEarlyShrink() {
      return (Boolean)this.speedmineGroup.getValue() && (Boolean)this.speedmineEarlyShrink.getValue();
   }

   public boolean isSpeedmineEarlyGrow() {
      return (Boolean)this.speedmineGroup.getValue() && (Boolean)this.speedmineEarlyGrow.getValue();
   }

   public boolean isGuiShaders() {
      return (Boolean)this.guiGroup.getValue();
   }

   public boolean isAutoCrystalSmoothTracking() {
      return (Boolean)this.autoCrystalSmoothTracking.getValue();
   }

   public double getAutoCrystalTrackingSpeed() {
      return (Double)this.autoCrystalTrackingSpeed.getValue();
   }

   public boolean isAutoCrystalFade() {
      return (Boolean)this.autoCrystalFade.getValue();
   }

   public boolean isPistonCrystalFade() {
      return (Boolean)this.pistonCrystalFade.getValue();
   }

   public PlacementMode getPlacementMode() {
      return this.placementMode.getValue();
   }

   public boolean isBloomEnabled() {
      return (Boolean)this.bloomGroup.getValue();
   }

   public float getBloomWidth() {
      return (Float)this.bloomWidth.getValue();
   }

   public float getBloomIntensity() {
      return (Float)this.bloomIntensity.getValue();
   }

   public float getBloomOpacity() {
      return (Float)this.bloomOpacity.getValue();
   }

   public int getBloomQuality() {
      return (Integer)this.bloomQuality.getValue();
   }

   @Generated
   public Config<Boolean> getSpeedmineEarlyShrink() {
      return this.speedmineEarlyShrink;
   }

   @Generated
   public Config<Boolean> getSpeedmineEarlyGrow() {
      return this.speedmineEarlyGrow;
   }

   @Generated
   public Config<Boolean> getSpeedmineGroup() {
      return this.speedmineGroup;
   }

   @Generated
   public Config<Boolean> getAutoCrystalSmoothTracking() {
      return this.autoCrystalSmoothTracking;
   }

   @Generated
   public Config<Boolean> getAutoCrystalFade() {
      return this.autoCrystalFade;
   }

   @Generated
   public Config<Void> getAutoCrystalConfig() {
      return this.autoCrystalConfig;
   }

   @Generated
   public Config<Boolean> getPistonCrystalFade() {
      return this.pistonCrystalFade;
   }

   @Generated
   public Config<Void> getPistonCrystalConfig() {
      return this.pistonCrystalConfig;
   }

   @Generated
   public Config<Void> getPlacementsConfig() {
      return this.placementsConfig;
   }

   @Generated
   public Config<GuiFill> getGuiFillMode() {
      return this.guiFillMode;
   }

   @Generated
   public Config<Float> getGuiFillAlpha() {
      return this.guiFillAlpha;
   }

   @Generated
   public Config<Float> getGuiGradientFactor() {
      return this.guiGradientFactor;
   }

   @Generated
   public Config<Color> getGuiGradientColor() {
      return this.guiGradientColor;
   }

   @Generated
   public Config<Integer> getGuiFlowSpeed() {
      return this.guiFlowSpeed;
   }

   @Generated
   public Config<Float> getGuiFlowFactor() {
      return this.guiFlowFactor;
   }

   @Generated
   public Config<Integer> getGuiLiquidSpeed() {
      return this.guiLiquidSpeed;
   }

   @Generated
   public Config<Float> getGuiLiquidFactor() {
      return this.guiLiquidFactor;
   }

   @Generated
   public Config<Boolean> getGuiGroup() {
      return this.guiGroup;
   }

   @Generated
   public Config<Boolean> getBloomGroup() {
      return this.bloomGroup;
   }

   public static enum PlacementMode {
      FADE,
      FLASH,
      EXPAND;

      // $FF: synthetic method
      private static PlacementMode[] $values() {
         return new PlacementMode[]{FADE, FLASH, EXPAND};
      }
   }

   public static enum GuiFill {
      DEFAULT,
      GRADIENT,
      FLOW,
      LIQUID,
      RAINBOW,
      NEBULA,
      TUNNEL,
      ORB,
      NETWORK,
      CRATERS,
      FRACTAL,
      STARFIELD;

      // $FF: synthetic method
      private static GuiFill[] $values() {
         return new GuiFill[]{DEFAULT, GRADIENT, FLOW, LIQUID, RAINBOW, NEBULA, TUNNEL, ORB, NETWORK, CRATERS, FRACTAL, STARFIELD};
      }
   }
}
