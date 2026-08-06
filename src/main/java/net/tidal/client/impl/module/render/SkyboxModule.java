package net.tidal.client.impl.module.render;

import java.awt.Color;
import net.minecraft.client.render.BackgroundRenderer.FogType;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.MathHelper;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.ColorConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.render.SkyboxEvent;
import net.tidal.eventbus.annotation.EventListener;

public class SkyboxModule extends Toggleable {
   Config<FogMode> cancelFog;
   Config<Integer> fogDistance;
   Config<Boolean> cancelSky;
   Config<Color> skyColor;
   Config<Color> cloudColor;

   public SkyboxModule() {
      super("Skybox", "Changes the world skybox", GuiCategory.RENDER);
      this.cancelFog = (new EnumConfig.Builder<FogMode>("Fog")).setValues(SkyboxModule.FogMode.values()).setDescription("Prevents fog from rendering in the world").setDefaultValue(SkyboxModule.FogMode.CLEAR).build();
      this.fogDistance = (new NumberConfig.Builder("FogDistance")).setMin(1).setMax(256).setDefaultValue(120).setVisible(() -> this.cancelFog.getValue() == SkyboxModule.FogMode.COLOR).setDescription("The distance from the player that the fog will start").build();
      this.cancelSky = (new BooleanConfig.Builder("Sky")).setDescription("Change how the sky is rendered in the world").setDefaultValue(false).build();
      this.skyColor = (new ColorConfig.Builder("SkyColor")).setDescription("The color of the sky").setDefaultValue(Color.WHITE).build();
      this.cloudColor = (new ColorConfig.Builder("CloudColor")).setDescription("The color of the clouds").setDefaultValue(Color.WHITE).build();
   }

   @EventListener
   public void onFogRender(SkyboxEvent.Fog event) {
      if (!this.checkNull() && event.getType() == FogType.FOG_TERRAIN) {
         if (this.cancelFog.getValue() != SkyboxModule.FogMode.CLEAR && !mc.player.method_5869() && !mc.player.method_5777(FluidTags.LAVA)) {
            if (this.cancelFog.getValue() == SkyboxModule.FogMode.COLOR) {
               event.cancel();
               float f = MathHelper.clamp(256.0F - (float)(Integer)this.fogDistance.getValue(), 10.0F, 256.0F);
               event.setFogStart(event.getViewDist() - f);
               event.setFogEnd(event.getViewDist());
            }
         } else {
            event.cancel();
            event.setFogStart(event.getViewDist() * 4.0F);
            event.setFogEnd(event.getViewDist() * 4.25F);
         }

      }
   }

   @EventListener
   public void onFogColor(SkyboxEvent.FogColor event) {
      if (this.cancelFog.getValue() == SkyboxModule.FogMode.COLOR) {
         event.cancel();
         event.setColor(this.skyColor.getValue());
      }

   }

   @EventListener
   public void onSkyColor(SkyboxEvent.SkyColor event) {
      if ((Boolean)this.cancelSky.getValue()) {
         event.cancel();
         event.setColor(this.skyColor.getValue());
      }

   }

   @EventListener
   public void onCloudColor(SkyboxEvent.CloudColor event) {
      event.cancel();
      event.setColor(this.cloudColor.getValue());
   }

   private static enum FogMode {
      CLEAR,
      COLOR,
      OFF;

      // $FF: synthetic method
      private static FogMode[] $values() {
         return new FogMode[]{CLEAR, COLOR, OFF};
      }
   }
}
