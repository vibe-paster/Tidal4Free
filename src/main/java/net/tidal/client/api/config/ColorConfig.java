package net.tidal.client.api.config;

import com.google.gson.JsonObject;
import java.awt.Color;
import lombok.Generated;
import net.tidal.client.impl.event.LoadingEvent;
import net.tidal.client.impl.module.client.ThemeModule;
import net.tidal.eventbus.EventBus;
import net.tidal.eventbus.annotation.EventListener;

public class ColorConfig extends Config<Color> {
   private boolean transparency;
   private boolean global;

   public ColorConfig(String name, String description) {
      super(name, description);
   }

   public JsonObject toJson() {
      JsonObject jsonObject = super.toJson();
      String var10000 = Integer.toHexString(this.getRGB());
      String value = var10000 + "-" + this.global;
      jsonObject.addProperty("value", value);
      return jsonObject;
   }

   @EventListener
   public void onFinishedLoading(LoadingEvent.Finished event) {
      if (this.global) {
         ThemeModule.INSTANCE.updateGlobalColor(ThemeModule.INSTANCE.getPrimaryColor(), this);
      }

   }

   public void setGlobal(boolean global) {
      if (!global || this != ThemeModule.INSTANCE.getPrimaryConfig()) {
         this.global = global;
         if (global) {
            ThemeModule.INSTANCE.addGlobal(this);
         } else {
            ThemeModule.INSTANCE.removeGlobal(this);
         }

      }
   }

   public int getRed() {
      return ((Color)this.getValue()).getRed();
   }

   public int getGreen() {
      return ((Color)this.getValue()).getGreen();
   }

   public int getBlue() {
      return ((Color)this.getValue()).getBlue();
   }

   public int getAlpha() {
      return ((Color)this.getValue()).getAlpha();
   }

   public int getRGB() {
      return ((Color)this.getValue()).getRGB();
   }

   public float[] getHsb() {
      float[] hsbVals = Color.RGBtoHSB(this.getRed(), this.getGreen(), this.getBlue(), (float[])null);
      return new float[]{hsbVals[0], hsbVals[1], hsbVals[2], this.transparency ? (float)this.getAlpha() / 255.0F : 1.0F};
   }

   @Generated
   public boolean isTransparency() {
      return this.transparency;
   }

   @Generated
   public boolean isGlobal() {
      return this.global;
   }

   @Generated
   public void setTransparency(boolean transparency) {
      this.transparency = transparency;
   }

   public static class Builder extends ConfigBuilder<Color> {
      private boolean transparency;
      private boolean global;

      public Builder(String name) {
         super(name);
      }

      public Builder setGlobalColor() {
         this.setDefaultValue(Color.WHITE);
         this.global = true;
         return this;
      }

      public Builder setRgb(int rgb) {
         this.setDefaultValue(new Color(rgb, (rgb & -16777216) != -16777216));
         return this;
      }

      public Builder setTransparency(boolean transparency) {
         this.transparency = transparency;
         return this;
      }

      public Config<Color> build() {
         ColorConfig built = (ColorConfig)super.build();
         built.setTransparency(this.transparency);
         if (this.global) {
            built.setGlobal(true);
            EventBus.INSTANCE.subscribe(built);
         }

         return built;
      }
   }
}
