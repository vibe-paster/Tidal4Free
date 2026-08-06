package net.tidal.client.impl.module.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import net.minecraft.util.Identifier;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.ColorConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.LoadingEvent;
import net.tidal.client.impl.event.particle.TotemParticleEvent;
import net.tidal.client.impl.event.render.BlockLightEvent;
import net.tidal.client.impl.event.render.EntityLightEvent;
import net.tidal.client.impl.event.render.GlintTextureEvent;
import net.tidal.client.impl.event.render.LightDataEvent;
import net.tidal.client.impl.event.render.LuminanceEvent;
import net.tidal.client.impl.event.render.WorldTintEvent;
import net.tidal.eventbus.annotation.EventListener;

public class TintModule extends Toggleable {
   private final Identifier shineTexture;
   Config<Color> tintColor;
   Config<Boolean> lightConfig;
   Config<Boolean> foliageConfig;
   Config<Boolean> waterConfig;
   Config<Boolean> lavaConfig;
   Config<Boolean> glintConfig;
   Config<Boolean> totemsConfig;

   public TintModule() {
      super("Tint", new String[]{"Ambience"}, "Change the world color tint", GuiCategory.RENDER);
      this.tintColor = (new ColorConfig.Builder("Tint")).setDescription("The color of the world tint").setDefaultValue(Color.RED).build();
      this.lightConfig = (new BooleanConfig.Builder("Light")).setDescription("Change the color of world light").setDefaultValue(false).build();
      this.foliageConfig = (new BooleanConfig.Builder("Foliage")).setDescription("Change the color of foliage").setDefaultValue(false).build();
      this.waterConfig = (new BooleanConfig.Builder("Water")).setDescription("Change the color of water").setDefaultValue(false).build();
      this.lavaConfig = (new BooleanConfig.Builder("Lava")).setDescription("Change the color of lava").setDefaultValue(false).build();
      this.glintConfig = (new BooleanConfig.Builder("Glint")).setDescription("Change the color of enchantment glint").setDefaultValue(false).build();
      this.totemsConfig = (new BooleanConfig.Builder("TotemEffects")).setDescription("Change the color of totem particles").setDefaultValue(false).build();
      this.shineTexture = Identifier.of("tidal", "textures/shine.png");
   }

   public void onToggle() {
      this.reloadWorld();
   }

   @EventListener
   public void onFinishedLoading(LoadingEvent.Finished event) {
      for(Config<?> config : this.getConfigs()) {
         config.addObserver((v) -> this.reloadWorld());
      }

      this.lavaConfig.addObserver((v) -> Managers.RESOURCE_PACK.toggleResourcePack("lava", v));
   }

   @EventListener
   public void onLightTint(WorldTintEvent.Light event) {
      if ((Boolean)this.lightConfig.getValue()) {
         event.cancel();
         event.setColor(this.tintColor.getValue());
      }

   }

   @EventListener
   public void onFoliageTint(WorldTintEvent.Foliage event) {
      if ((Boolean)this.foliageConfig.getValue()) {
         event.cancel();
         event.setColor(this.tintColor.getValue());
      }

   }

   @EventListener
   public void onWaterTint(WorldTintEvent.Water event) {
      if ((Boolean)this.waterConfig.getValue()) {
         event.cancel();
         event.setColor(this.tintColor.getValue());
      }

   }

   @EventListener
   public void onLavaTint(WorldTintEvent.Lava event) {
      if ((Boolean)this.lavaConfig.getValue()) {
         event.cancel();
         event.setColor(this.tintColor.getValue());
      }

   }

   @EventListener
   public void onBlockLight(BlockLightEvent event) {
      if ((Boolean)this.lightConfig.getValue()) {
         event.cancel();
         event.setBlockLight(0);
      }

   }

   @EventListener
   public void onEntityLightBlock(EntityLightEvent.Block event) {
      if ((Boolean)this.lightConfig.getValue()) {
         event.cancel();
         event.setLight(0);
      }

   }

   @EventListener
   public void onEntityLightSky(EntityLightEvent.Skylight event) {
      if ((Boolean)this.lightConfig.getValue()) {
         event.cancel();
         event.setLight(15);
      }

   }

   @EventListener
   public void onLightData(LightDataEvent event) {
      if ((Boolean)this.lightConfig.getValue()) {
         event.cancel();
         event.setSl(15);
      }

   }

   @EventListener
   public void onLuminance(LuminanceEvent event) {
      if ((Boolean)this.lightConfig.getValue()) {
         event.cancel();
         event.setLuminance(0);
      }

   }

   @EventListener
   public void onTotemParticle(TotemParticleEvent event) {
      if ((Boolean)this.totemsConfig.getValue()) {
         event.cancel();
         event.setColor(this.tintColor.getValue());
      }

   }

   @EventListener
   public void onGlintTexturePre(GlintTextureEvent.Pre event) {
      if ((Boolean)this.glintConfig.getValue()) {
         mc.getTextureManager().getTexture(this.shineTexture).setFilter(true, false);
         RenderSystem.setShaderTexture(0, this.shineTexture);
         RenderSystem.setShaderColor((float)((Color)this.tintColor.getValue()).getRed() / 255.0F, (float)((Color)this.tintColor.getValue()).getGreen() / 255.0F, (float)((Color)this.tintColor.getValue()).getBlue() / 255.0F, 1.0F);
      }

   }

   @EventListener
   public void onGlintTexturePost(GlintTextureEvent.Post event) {
      if ((Boolean)this.glintConfig.getValue()) {
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      }

   }

   private void reloadWorld() {
      if (mc.worldRenderer != null && mc.player != null) {
         int x = (int)mc.player.method_23317();
         int y = (int)mc.player.method_23318();
         int z = (int)mc.player.method_23321();
         int d = (Integer)mc.options.getViewDistance().getValue() * 16;
         mc.worldRenderer.scheduleBlockRenders(x - d, y - d, z - d, x + d, y + d, z + d);
      }

   }
}
