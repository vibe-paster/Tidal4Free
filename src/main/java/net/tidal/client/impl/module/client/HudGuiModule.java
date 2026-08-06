package net.tidal.client.impl.module.client;

import java.awt.Color;
import lombok.Generated;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.util.math.MathHelper;
import net.tidal.client.api.config.ColorConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.config.ToggleableConfigGroup;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.ListeningToggleable;
import net.tidal.client.gui.hud.HudGuiScreen;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.gui.hud.HudOverlayEvent;
import net.tidal.client.impl.module.impl.hud.HudModule;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.eventbus.annotation.EventListener;

public class HudGuiModule extends ListeningToggleable {
   public static HudGuiModule INSTANCE;
   Config<Float> scaleConfig = (new NumberConfig.Builder("Scale")).setMin(0.5F).setMax(1.5F).setDefaultValue(1.0F).setDescription("The hud element scale").build();
   Config<ColorEffect> effectConfig;
   Config<Float> rainbowSpeed;
   Config<Float> pulseDepth;
   Config<Float> factorConfig;
   Config<Integer> gradientColorCount;
   Config<Color> gradientColor1;
   Config<Color> gradientColor2;
   Config<Color> gradientColor3;
   Config<Color> gradientColor4;
   Config<Color> gradientColor5;
   Config<Float> gradientSaturation;
   Config<Float> gradientOpacity;
   Config<Float> glowRadius;
   Config<Float> glowIntensity;
   Config<Boolean> glow;

   public HudGuiModule() {
      super("HUD", "Heads up display", GuiCategory.CLIENT);
      this.effectConfig = (new EnumConfig.Builder<ColorEffect>("Effects")).setValues(HudGuiModule.ColorEffect.values()).setDefaultValue(HudGuiModule.ColorEffect.NONE).setDescription("Applies effects to colors in hud.").build();
      this.rainbowSpeed = (new NumberConfig.Builder("Speed")).setMin(0.0F).setMax(2.0F).setDefaultValue(1.0F).setVisible(() -> this.effectConfig.getValue() != HudGuiModule.ColorEffect.NONE).build();
      this.pulseDepth = (new NumberConfig.Builder("Depth")).setMin(0.0F).setMax(2.0F).setDefaultValue(1.0F).setVisible(() -> this.effectConfig.getValue() != HudGuiModule.ColorEffect.NONE).build();
      this.factorConfig = (new NumberConfig.Builder("Factor")).setMin(0.0F).setMax(5.0F).setDefaultValue(1.0F).setVisible(() -> this.effectConfig.getValue() != HudGuiModule.ColorEffect.NONE).build();
      this.gradientColorCount = (new NumberConfig.Builder("Colors")).setMin(2).setMax(5).setDefaultValue(3).setVisible(() -> this.effectConfig.getValue() == HudGuiModule.ColorEffect.GRADIENT).setDescription("How many of the colors below to cycle between").build();
      this.gradientColor1 = (new ColorConfig.Builder("Color1")).setVisible(() -> this.effectConfig.getValue() == HudGuiModule.ColorEffect.GRADIENT).setDefaultValue(Color.RED).build();
      this.gradientColor2 = (new ColorConfig.Builder("Color2")).setVisible(() -> this.effectConfig.getValue() == HudGuiModule.ColorEffect.GRADIENT && (Integer)this.gradientColorCount.getValue() >= 2).setDefaultValue(Color.YELLOW).build();
      this.gradientColor3 = (new ColorConfig.Builder("Color3")).setVisible(() -> this.effectConfig.getValue() == HudGuiModule.ColorEffect.GRADIENT && (Integer)this.gradientColorCount.getValue() >= 3).setDefaultValue(Color.GREEN).build();
      this.gradientColor4 = (new ColorConfig.Builder("Color4")).setVisible(() -> this.effectConfig.getValue() == HudGuiModule.ColorEffect.GRADIENT && (Integer)this.gradientColorCount.getValue() >= 4).setDefaultValue(Color.CYAN).build();
      this.gradientColor5 = (new ColorConfig.Builder("Color5")).setVisible(() -> this.effectConfig.getValue() == HudGuiModule.ColorEffect.GRADIENT && (Integer)this.gradientColorCount.getValue() >= 5).setDefaultValue(Color.MAGENTA).build();
      this.gradientSaturation = (new NumberConfig.Builder("Saturation")).setMin(0.0F).setMax(2.0F).setDefaultValue(1.0F).setVisible(() -> this.effectConfig.getValue() == HudGuiModule.ColorEffect.GRADIENT).setDescription("Saturation multiplier applied to the cycled color").build();
      this.gradientOpacity = (new NumberConfig.Builder("Opacity")).setMin(0.0F).setMax(1.0F).setDefaultValue(1.0F).setVisible(() -> this.effectConfig.getValue() == HudGuiModule.ColorEffect.GRADIENT).setDescription("Opacity applied to the cycled color").build();
      this.glowRadius = (new NumberConfig.Builder("Radius")).setMin(0.5F).setMax(4.0F).setDefaultValue(2.0F).setFormat("px").setDescription("The glow spread radius").build();
      this.glowIntensity = (new NumberConfig.Builder("Intensity")).setMin(0.1F).setMax(2.0F).setDefaultValue(1.0F).setDescription("The glow brightness").build();
      this.glow = (new ToggleableConfigGroup.Builder("Glow")).addAll(this.glowRadius, this.glowIntensity).setDefaultValue(false).setDescription("Renders hud text with a soft internal glow/bloom").build();
      INSTANCE = this;
   }

   public void onEnable() {
      if (this.checkNull()) {
         this.disable();
      } else {
         ClickGuiModule.INSTANCE.disable();
         ClickGuiModule.INSTANCE.setFadeState(true);
         mc.setScreen(HudGuiScreen.INSTANCE);
      }
   }

   public void onDisable() {
      if (!this.checkNull()) {
         ClickGuiModule.INSTANCE.setFadeState(false);
         mc.player.closeScreen();
      }
   }

   @EventListener
   public void onHudOverlay(HudOverlayEvent.Post event) {
      if (mc.currentScreen == null || mc.currentScreen instanceof ChatScreen) {
         if (!mc.options.hudHidden && !mc.getDebugHud().shouldShowDebugHud()) {
            HudGuiScreen.INSTANCE.runAnchorTick(true);
            DrawContext context = event.getContext();
            context.enableScissor(0, 0, context.getScaledWindowWidth(), context.getScaledWindowHeight());

            for(HudModule hudModule : Managers.MODULES.getHudModules()) {
               if (hudModule.isEnabled()) {
                  hudModule.drawHudComponent(context, event.getTickDelta());
               }
            }

            context.disableScissor();
         }
      }
   }

   public int getColor(int y) {
      y = (int)((float)y * (Float)this.factorConfig.getValue());
      int primary = ((Color)ThemeModule.INSTANCE.primaryColor.getValue()).getRGB();
      int var10000;
      switch (((ColorEffect)this.effectConfig.getValue()).ordinal()) {
         case 0 -> var10000 = primary;
         case 1 -> var10000 = Color.HSBtoRGB(ColorUtil.getRainbowHue((Float)this.rainbowSpeed.getValue(), y), 1.0F, 1.0F);
         case 2 -> var10000 = ColorUtil.getPulse((Float)this.rainbowSpeed.getValue(), (Float)this.pulseDepth.getValue(), y * 10, primary);
         case 3 -> var10000 = this.getGradientColor(y);
         default -> throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   private int getGradientColor(int offset) {
      Color[] colors = new Color[]{this.gradientColor1.getValue(), this.gradientColor2.getValue(), this.gradientColor3.getValue(), this.gradientColor4.getValue(), this.gradientColor5.getValue()};
      int count = (Integer)this.gradientColorCount.getValue();
      float phase = ColorUtil.getRainbowHue((Float)this.rainbowSpeed.getValue(), offset) * (float)count;
      int index = (int)phase % count;
      int nextIndex = (index + 1) % count;
      float blend = phase - (float)((int)phase);
      int blended = ColorUtil.interpolateColor(1.0F - blend, colors[index].getRGB(), colors[nextIndex].getRGB());
      int[] rgb = ColorUtil.getRGBColorValues(blended);
      float[] hsb = Color.RGBtoHSB(rgb[0], rgb[1], rgb[2], (float[])null);
      float saturation = MathHelper.clamp(hsb[1] * (Float)this.gradientSaturation.getValue(), 0.0F, 1.0F);
      int saturated = Color.HSBtoRGB(hsb[0], saturation, hsb[2]);
      return ColorUtil.withTransparency(saturated, (Float)this.gradientOpacity.getValue());
   }

   @Generated
   public Config<Float> getGlowRadius() {
      return this.glowRadius;
   }

   @Generated
   public Config<Float> getGlowIntensity() {
      return this.glowIntensity;
   }

   @Generated
   public Config<Boolean> getGlow() {
      return this.glow;
   }

   public static enum ColorEffect {
      NONE,
      RAINBOW,
      PULSE,
      GRADIENT;

      // $FF: synthetic method
      private static ColorEffect[] $values() {
         return new ColorEffect[]{NONE, RAINBOW, PULSE, GRADIENT};
      }
   }
}
