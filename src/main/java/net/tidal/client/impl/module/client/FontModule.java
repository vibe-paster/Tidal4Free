package net.tidal.client.impl.module.client;

import lombok.Generated;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.config.ToggleableConfigGroup;
import net.tidal.client.api.font.FontManager;
import net.tidal.client.api.font.FontRenderer;
import net.tidal.client.api.font.FontStyle;
import net.tidal.client.api.font.Fonts;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.LoadingEvent;
import net.tidal.eventbus.annotation.EventListener;

public class FontModule extends Toggleable {
   public static FontModule INSTANCE;
   Config<Fonts> fontsConfig;
   Config<FontStyle> style;
   Config<Boolean> antiAlias;
   Config<Boolean> fractionalMetrics;
   Config<Boolean> overrideChat;
   Config<Integer> shift;
   Config<Integer> translate;
   Config<Float> shadowOffset;
   Config<Float> glowRadius;
   Config<Float> glowIntensity;
   Config<Boolean> glow;

   public FontModule() {
      super("Font", "Client custom fonts", GuiCategory.CLIENT);
      this.fontsConfig = (new EnumConfig.Builder<Fonts>("Font")).setValues(Fonts.values()).setDescription("The font for the client").setDefaultValue(Fonts.VERDANA).build();
      this.style = (new EnumConfig.Builder<FontStyle>("Style")).setValues(FontStyle.values()).setDefaultValue(FontStyle.PLAIN).setDescription("The font style, ported from Mio's own Fonts module").build();
      this.antiAlias = (new BooleanConfig.Builder("AntiAlias")).setDescription("Applies AA texturing on font").setDefaultValue(true).build();
      this.fractionalMetrics = (new BooleanConfig.Builder("FractionalMetrics")).setDescription("Applies fractional metrics on font").setDefaultValue(false).build();
      this.overrideChat = (new BooleanConfig.Builder("OverrideChat")).setDescription("Overrides the font in chat").setDefaultValue(false).build();
      this.shift = (new NumberConfig.Builder("Shift")).setMin(-10).setMax(10).setDefaultValue(0).setDescription("Vertical pixel nudge applied to all custom-font text, ported from Mio's own Fonts module").build();
      this.translate = (new NumberConfig.Builder("Translate")).setMin(-10).setMax(10).setDefaultValue(0).setDescription("Horizontal pixel nudge applied to all custom-font text, ported from Mio's own Fonts module").build();
      this.shadowOffset = (new NumberConfig.Builder("Shadow")).setMin(0.0F).setMax(2.0F).setDefaultValue(0.5F).setDescription("Offset distance of the text shadow - 0.5 matches the previous fixed behavior").build();
      this.glowRadius = (new NumberConfig.Builder("Radius")).setMin(0.5F).setMax(4.0F).setDefaultValue(2.0F).setFormat("px").setDescription("The glow spread radius").build();
      this.glowIntensity = (new NumberConfig.Builder("Intensity")).setMin(0.1F).setMax(2.0F).setDefaultValue(1.0F).setDescription("The glow brightness").build();
      this.glow = (new ToggleableConfigGroup.Builder("Glow")).addAll(this.glowRadius, this.glowIntensity).setDefaultValue(false).setDescription("Renders client text with a soft internal glow/bloom").build();
      INSTANCE = this;
      this.fontsConfig.addObserver((v) -> this.setFont(v.getName()));
      this.style.addObserver((v) -> this.setFont(((Fonts)this.fontsConfig.getValue()).getName()));
      this.antiAlias.addObserver((v) -> FontManager.close());
      this.fractionalMetrics.addObserver((v) -> FontManager.close());
   }

   @EventListener
   public void onFinishedLoading(LoadingEvent.Finished event) {
      this.setFont(((Fonts)this.fontsConfig.getValue()).getName());
   }

   public void setFont(String fontName) {
      if (this.fontsConfig.getValue() != Fonts.VANILLA && mc.getWindow() != null) {
         FontRenderer previous = FontManager.FONT_RENDERER;
         FontManager.setFont(new FontRenderer(fontName, ((Fonts)this.fontsConfig.getValue()).getSize(), this.style.getValue()));
         if (previous != null) {
            previous.close();
         }

      }
   }

   public boolean isUsingVanillaFont() {
      return this.fontsConfig.getValue() == Fonts.VANILLA;
   }

   @Generated
   public Config<Fonts> getFontsConfig() {
      return this.fontsConfig;
   }

   @Generated
   public Config<FontStyle> getStyle() {
      return this.style;
   }

   @Generated
   public Config<Boolean> getAntiAlias() {
      return this.antiAlias;
   }

   @Generated
   public Config<Boolean> getFractionalMetrics() {
      return this.fractionalMetrics;
   }

   @Generated
   public Config<Boolean> getOverrideChat() {
      return this.overrideChat;
   }

   @Generated
   public Config<Integer> getShift() {
      return this.shift;
   }

   @Generated
   public Config<Integer> getTranslate() {
      return this.translate;
   }

   @Generated
   public Config<Float> getShadowOffset() {
      return this.shadowOffset;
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
}
