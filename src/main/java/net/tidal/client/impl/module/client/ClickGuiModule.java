package net.tidal.client.impl.module.client;

import lombok.Generated;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.macro.ModuleKeybind;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.gui.clickgui.ClickGuiScreen;
import net.tidal.client.impl.event.LoadingEvent;
import net.tidal.client.impl.render.Easing;
import net.tidal.client.impl.render.Theme;
import net.tidal.client.impl.render.animation.Animation;
import net.tidal.eventbus.annotation.EventListener;

public class ClickGuiModule extends Toggleable {
   public static ClickGuiModule INSTANCE;
   Config<Float> scaleConfig = (new NumberConfig.Builder("Scale")).setMin(0.5F).setMax(1.5F).setDefaultValue(1.0F).setDescription("The global gui scale").build();
   Config<Boolean> blurConfig = (new BooleanConfig.Builder("Blur")).setDescription("Blurs the screen background").setDefaultValue(true).build();
   Config<Boolean> darkenConfig = (new BooleanConfig.Builder("Darken")).setDescription("Darkens the screen background").setDefaultValue(true).build();
   Config<Integer> scrollSpeedConfig = (new NumberConfig.Builder("ScrollSpeed")).setMin(5).setMax(100).setDefaultValue(30).setFormat("dpi").setDescription("The speed for mouse scrolling").build();
   Config<Boolean> categoryCount = (new BooleanConfig.Builder("ShowCount")).setDescription("Shows the number of modules in each category").setDefaultValue(true).build();
   Config<Boolean> highlightConfig = (new BooleanConfig.Builder("Highlight")).setDescription("Highlights the hovered module name using the glowing font").setDefaultValue(true).build();
   private final Theme theme;
   private final Animation fadeInAnimation;
   private float scale = 1.0F;

   public ClickGuiModule() {
      super("ClickGui", "The client mod menu", GuiCategory.CLIENT);
      this.setKeybind(new ModuleKeybind(344, this));
      this.fadeInAnimation = new Animation(false, 150.0F, Easing.LINEAR);
      this.theme = new Theme(this.fadeInAnimation);
      INSTANCE = this;
   }

   public void onEnable() {
      if (mc.isFinishedLoading()) {
         if (this.scale != (Float)this.scaleConfig.getValue()) {
            this.scale = (Float)this.scaleConfig.getValue();
         }

         ThemeModule primaryTheme = ThemeModule.INSTANCE;
         this.theme.setComponentColor(primaryTheme.getPrimaryColor());
         this.theme.setTitleColor(primaryTheme.getTitleColor());
         this.theme.setBackgroundColor(primaryTheme.getBackgroundColor());
         this.theme.setOutlineColor(primaryTheme.getOutlineColor());
         this.theme.setTextColor(primaryTheme.getTextColor());
         this.setFadeState(true);
         mc.setScreen(ClickGuiScreen.INSTANCE);
      }

   }

   public void onDisable() {
      this.setFadeState(false);
      if (!this.checkNull()) {
         mc.player.closeScreen();
      }
   }

   @EventListener
   public void onFinishedLoading(LoadingEvent.Finished event) {
      this.scale = (Float)this.scaleConfig.getValue();
   }

   public void setFadeState(boolean fadeState) {
      this.fadeInAnimation.setState(fadeState);
   }

   public Animation getFadeAnimation() {
      return this.fadeInAnimation;
   }

   public boolean shouldBlur() {
      return (Boolean)this.blurConfig.getValue();
   }

   public boolean shouldDarken() {
      return (Boolean)this.darkenConfig.getValue();
   }

   public int getScrollSpeed() {
      return (Integer)this.scrollSpeedConfig.getValue();
   }

   public boolean shouldShowCount() {
      return (Boolean)this.categoryCount.getValue();
   }

   public boolean shouldHighlight() {
      return (Boolean)this.highlightConfig.getValue();
   }

   @Generated
   public Theme getTheme() {
      return this.theme;
   }

   @Generated
   public float getScale() {
      return this.scale;
   }
}
