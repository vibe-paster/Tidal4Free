package net.tidal.client.impl.module.client;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.Generated;
import net.tidal.client.api.config.ColorConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.module.Concurrent;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Theme;

public class ThemeModule extends Concurrent {
   public static ThemeModule INSTANCE;
   public static final int COLOR = -2;
   Config<Color> primaryColor = (new ColorConfig.Builder("PrimaryColor")).setRgb(-10526754).setDescription("The primary Clickgui color").build();
   Config<Color> titleColor = (new ColorConfig.Builder("TitleColor")).setRgb(-2141233186).setTransparency(true).setDescription("The Clickgui title color").build();
   Config<Color> backgroundColor = (new ColorConfig.Builder("BackgroundColor")).setRgb(-1291845632).setTransparency(true).setDescription("The Clickgui background color").build();
   Config<Color> outlineColor = (new ColorConfig.Builder("OutlineColor")).setRgb(-2141233186).setTransparency(true).setDescription("The Clickgui outline color").build();
   Config<Color> textColor = (new ColorConfig.Builder("TextColor")).setRgb(-1).setDescription("The Clickgui text color").build();
   Config<Color> activeModuleColor = (new ColorConfig.Builder("ActiveModuleColor")).setRgb(-2141233186).setTransparency(true).setDescription("The color of an enabled module's toggle in the Clickgui").build();
   Config<PrefixLanguage> language;
   private final List<ColorConfig> globals;

   public ThemeModule() {
      super("Theme", "Customize client colors", GuiCategory.CLIENT);
      this.language = (new EnumConfig.Builder<PrefixLanguage>("Language")).setValues(ThemeModule.PrefixLanguage.values()).setDefaultValue(ThemeModule.PrefixLanguage.ENGLISH).setDescription("The language used for the client's chat prefix, e.g. [Tidal]").build();
      this.globals = new ArrayList();
      INSTANCE = this;
      Theme primaryTheme = ClickGuiModule.INSTANCE.getTheme();
      this.primaryColor.addObserver((value) -> {
         primaryTheme.setComponentColor(value);

         for(ColorConfig config : this.globals) {
            this.updateGlobalColor(value, config);
         }

      });
      Config var10000 = this.titleColor;
      Objects.requireNonNull(primaryTheme);
      var10000.addObserver(primaryTheme::setTitleColor);
      var10000 = this.backgroundColor;
      Objects.requireNonNull(primaryTheme);
      var10000.addObserver(primaryTheme::setBackgroundColor);
      var10000 = this.outlineColor;
      Objects.requireNonNull(primaryTheme);
      var10000.addObserver(primaryTheme::setOutlineColor);
      var10000 = this.textColor;
      Objects.requireNonNull(primaryTheme);
      var10000.addObserver(primaryTheme::setTextColor);
      var10000 = this.activeModuleColor;
      Objects.requireNonNull(primaryTheme);
      var10000.addObserver(primaryTheme::setActiveModuleColor);
      this.addGlobal((ColorConfig)this.titleColor);
      this.addGlobal((ColorConfig)this.outlineColor);
      this.addGlobal((ColorConfig)this.activeModuleColor);
   }

   public Config<Color> getPrimaryConfig() {
      return this.primaryColor;
   }

   public Color getPrimaryColor() {
      return this.primaryColor.getValue();
   }

   public Color getTitleColor() {
      return this.titleColor.getValue();
   }

   public Color getBackgroundColor() {
      return this.backgroundColor.getValue();
   }

   public Color getOutlineColor() {
      return this.outlineColor.getValue();
   }

   public Color getTextColor() {
      return this.textColor.getValue();
   }

   public Color getActiveModuleColor() {
      return this.activeModuleColor.getValue();
   }

   public String getBrandName() {
      return ((PrefixLanguage)this.language.getValue()).getDisplay();
   }

   public Config<Color> getSetting() {
      return this.primaryColor;
   }

   public void updateGlobalColor(Color value, ColorConfig global) {
      global.setValue(new Color(ColorUtil.withTransparency(value, (float)global.getAlpha() / 255.0F), true));
   }

   public void addGlobal(ColorConfig config) {
      if (config != this.primaryColor) {
         this.updateGlobalColor(this.primaryColor.getValue(), config);
         this.globals.add(config);
      }
   }

   public void removeGlobal(ColorConfig config) {
      this.globals.remove(config);
   }

   private static enum PrefixLanguage {
      CHINESE("超级北京客户端"),
      ENGLISH("Tidal");

      private final String display;

      @Generated
      public String getDisplay() {
         return this.display;
      }

      @Generated
      private PrefixLanguage(final String display) {
         this.display = display;
      }

      // $FF: synthetic method
      private static PrefixLanguage[] $values() {
         return new PrefixLanguage[]{CHINESE, ENGLISH};
      }
   }
}
