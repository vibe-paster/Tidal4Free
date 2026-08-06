package net.tidal.client.impl.module.render;

import java.awt.Color;
import java.util.Objects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.entity.projectile.thrown.ExperienceBottleEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.util.math.MathHelper;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.ColorConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.ConfigGroup;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.event.LoadingEvent;
import net.tidal.client.impl.event.render.RenderEntityWorldEvent;
import net.tidal.client.impl.event.render.RenderShaderEvent;
import net.tidal.client.impl.event.render.RenderWorldEvent;
import net.tidal.client.impl.event.render.item.RenderHandEvent;
import net.tidal.client.impl.module.client.SocialsModule;
import net.tidal.client.impl.module.impl.RenderModule;
import net.tidal.client.impl.render.manager.ShaderManager;
import net.tidal.client.impl.render.shader.ShaderEffect;
import net.tidal.eventbus.annotation.EventListener;

public class ShadersModule extends RenderModule {
   public static ShadersModule INSTANCE;
   public Config<Float> rangeConfig = (new NumberConfig.Builder("Range")).setMin(0.0F).setDefaultValue(30.0F).setMax(250.0F).setDescription("If entity is within this range we apply shaders").build();
   Config<Boolean> depthConfig = (new BooleanConfig.Builder("ThroughWalls")).setDescription("Renders shaders through walls").setDefaultValue(true).build();
   Config<Boolean> handsConfig = (new BooleanConfig.Builder("Hands")).setDescription("Render shaders over hands").setDefaultValue(true).build();
   Config<Boolean> playersConfig = (new BooleanConfig.Builder("Players")).setDescription("Render shaders over other players").setDefaultValue(true).build();
   Config<Boolean> selfConfig = (new BooleanConfig.Builder("Self")).setDescription("Render shaders over the player").setDefaultValue(true).build();
   Config<Boolean> crystalsConfig = (new BooleanConfig.Builder("Crystals")).setDescription("Render shaders over crystals").setDefaultValue(true).build();
   Config<Boolean> itemsConfig = (new BooleanConfig.Builder("Items")).setDescription("Render shaders over items").setDefaultValue(true).build();
   Config<Boolean> xpConfig = (new BooleanConfig.Builder("XP")).setDescription("Render shaders over xp bottles").setDefaultValue(true).build();
   Config<Boolean> pearlsConfig = (new BooleanConfig.Builder("Pearls")).setDescription("Render shaders over pearls").setDefaultValue(true).build();
   Config<Boolean> passiveConfig = (new BooleanConfig.Builder("Passive")).setDescription("Render shaders over hands").setDefaultValue(true).build();
   Config<Boolean> hostilesConfig = (new BooleanConfig.Builder("Hostiles")).setDescription("Render shaders over hands").setDefaultValue(true).build();
   Config<Boolean> minecartsConfig = (new BooleanConfig.Builder("Minecarts")).setDescription("Render shaders over minecarts").setDefaultValue(false).build();
   Config<Boolean> deadConfig = (new BooleanConfig.Builder("Dead")).setDescription("Keeps rendering the shader for the brief moment an entity is dead but hasn't despawned yet").setDefaultValue(true).build();
   public Config<Void> renderConfig;
   Config<Float> crystalsRange;
   Config<Float> itemsRange;
   public Config<Void> rangeGroupConfig;
   Config<Color> color;
   Config<Shaders> outlineMode;
   Config<Float> outlineWidth;
   Config<Float> outlineOpacity;
   Config<Boolean> glowInside;
   Config<Float> glowConfig;
   Config<Integer> qualityConfig;
   Config<Void> outlineConfig;
   Config<Fill> fillMode;
   Config<Float> fillOpacity;
   Config<Float> gradientFactor;
   Config<Color> gradientColor;
   Config<Integer> flowSpeed;
   Config<Float> flowFactor;
   Config<Integer> liquidSpeed;
   Config<Float> liquidFactor;
   Config<Void> fillConfig;
   private ShaderManager shaderManager;

   public ShadersModule() {
      super("Shaders", "Renders shaders over entities", GuiCategory.RENDER);
      this.renderConfig = (new ConfigGroup.Builder("Target")).addAll(this.handsConfig, this.playersConfig, this.selfConfig, this.crystalsConfig, this.itemsConfig, this.xpConfig, this.pearlsConfig, this.passiveConfig, this.hostilesConfig, this.minecartsConfig, this.deadConfig).build();
      this.crystalsRange = (new NumberConfig.Builder("CrystalRange")).setMin(0.0F).setDefaultValue(30.0F).setMax(250.0F).setDescription("Range override for crystals, independent of the general Range above").build();
      this.itemsRange = (new NumberConfig.Builder("ItemRange")).setMin(0.0F).setDefaultValue(30.0F).setMax(250.0F).setDescription("Range override for items, independent of the general Range above").build();
      this.rangeGroupConfig = (new ConfigGroup.Builder("Range")).addAll(this.rangeConfig, this.crystalsRange, this.itemsRange).build();
      this.color = (new ColorConfig.Builder("Color")).setGlobalColor().setTransparency(true).setDescription("The shader's base color - friend/enemy colors from Socials still override this per-entity").build();
      this.outlineMode = (new EnumConfig.Builder<Shaders>("OutlineMode")).setValues(ShadersModule.Shaders.values()).setDescription("Outlines the entity").setDefaultValue(ShadersModule.Shaders.DEFAULT).build();
      this.outlineWidth = (new NumberConfig.Builder("OutlineWidth")).setMin(0.0F).setMax(5.0F).setDefaultValue(1.0F).setDescription("The width of the outline").build();
      this.outlineOpacity = (new NumberConfig.Builder("OutlineOpacity")).setMin(0.01F).setDefaultValue(1.0F).setMax(1.0F).setDescription("Opacity for the outline").build();
      this.glowInside = (new BooleanConfig.Builder("GlowInwards")).setDescription("Glow inside the fill").setVisible(() -> this.outlineMode.getValue() == ShadersModule.Shaders.BLOOM).setDefaultValue(false).build();
      this.glowConfig = (new NumberConfig.Builder("GlowFactor")).setMin(0.0F).setMax(5.0F).setDefaultValue(1.0F).setVisible(() -> this.outlineMode.getValue() == ShadersModule.Shaders.BLOOM).build();
      this.qualityConfig = (new NumberConfig.Builder("GlowQuality")).setMin(1).setMax(5).setDefaultValue(2).setVisible(() -> this.outlineMode.getValue() == ShadersModule.Shaders.BLOOM).build();
      this.outlineConfig = (new ConfigGroup.Builder("Outline")).addAll(this.outlineMode, this.outlineWidth, this.outlineOpacity, this.glowInside, this.glowConfig, this.qualityConfig).build();
      this.fillMode = (new EnumConfig.Builder<Fill>("FillMode")).setValues(ShadersModule.Fill.values()).setDescription("Fills the entity").setDefaultValue(ShadersModule.Fill.DEFAULT).build();
      this.fillOpacity = (new NumberConfig.Builder("FillOpacity")).setMin(0.0F).setDefaultValue(0.5F).setMax(1.0F).setDescription("Opacity for the shader fill").build();
      this.gradientFactor = (new NumberConfig.Builder("GradientFactor")).setMin(0.1F).setDefaultValue(5.0F).setMax(10.0F).setVisible(() -> this.fillMode.getValue() == ShadersModule.Fill.GRADIENT).setDescription("The separation between gradient layers").build();
      this.gradientColor = (new ColorConfig.Builder("GradientColor")).setTransparency(true).setDescription("The color for the gradient").setVisible(() -> this.fillMode.getValue() == ShadersModule.Fill.GRADIENT).setDefaultValue(Color.WHITE).build();
      this.flowSpeed = (new NumberConfig.Builder("FlowLayers")).setMin(1).setDefaultValue(10).setMax(10).setVisible(() -> this.fillMode.getValue() == ShadersModule.Fill.FLOW).setDescription("The separation between gradient layers").build();
      this.flowFactor = (new NumberConfig.Builder("FlowFactor")).setMin(0.1F).setDefaultValue(0.6F).setMax(1.0F).setVisible(() -> this.fillMode.getValue() == ShadersModule.Fill.FLOW).setDescription("The separation between gradient layers").build();
      this.liquidSpeed = (new NumberConfig.Builder("LiquidLayers")).setMin(1).setDefaultValue(5).setMax(10).setVisible(() -> this.fillMode.getValue() == ShadersModule.Fill.LIQUID).setDescription("The separation between gradient layers").build();
      this.liquidFactor = (new NumberConfig.Builder("LiquidFactor")).setMin(1.0F).setDefaultValue(5.0F).setMax(10.0F).setVisible(() -> this.fillMode.getValue() == ShadersModule.Fill.LIQUID).setDescription("The separation between gradient layers").build();
      this.fillConfig = (new ConfigGroup.Builder("Fill")).addAll(this.fillMode, this.fillOpacity, this.gradientFactor, this.gradientColor, this.flowSpeed, this.flowFactor, this.liquidSpeed, this.liquidFactor).build();
      INSTANCE = this;
      this.depthConfig.addObserver((v) -> {
         if (this.shaderManager != null) {
            this.shaderManager.clearCache();
         }

      });
   }

   public void onEnable() {
      if (this.shaderManager == null && mc.getWindow() != null) {
         this.shaderManager = new ShaderManager(INSTANCE);
      }

   }

   @EventListener
   public void onFinishedLoading(LoadingEvent.Finished event) {
      this.shaderManager = new ShaderManager(INSTANCE);
   }

   @EventListener
   public void onRenderShader(RenderShaderEvent event) {
      if (!this.checkNull() && this.shaderManager != null) {
         this.shaderManager.begin();
      }

   }

   @EventListener
   public void onResize(RenderWorldEvent.Resized event) {
      if (this.shaderManager != null) {
         this.shaderManager.resize(event.getWidth(), event.getHeight());
      }

   }

   @EventListener
   public void onRenderShader(RenderShaderEvent.Post event) {
      if (!this.checkNull() && this.shaderManager != null) {
         this.shaderManager.render(((Shaders)this.outlineMode.getValue()).updateEffect(INSTANCE));
      }

   }

   @EventListener
   public void onRenderEntity(RenderEntityWorldEvent event) {
      if (this.shouldRenderShader(event.getEntity()) && this.shaderManager != null) {
         Color color = SocialsModule.INSTANCE.getEntityColor(event.getEntity(), this.color.getValue());
         event.cancel();
         event.setVertexConsumerProvider(this.shaderManager.createVertexConsumer(event.getVertexConsumerProvider(), color));
      }
   }

   @EventListener
   public void onRenderEntityPost(RenderEntityWorldEvent.Post event) {
      if (this.shaderManager != null) {
         this.shaderManager.draw();
      }

   }

   @EventListener
   public void onRenderHand(RenderHandEvent event) {
      if ((Boolean)this.handsConfig.getValue() && this.shaderManager != null) {
         event.cancel();
         event.setVertexConsumerProvider(this.shaderManager.createVertexConsumer(event.getVertexConsumerProvider(), this.color.getValue()));
      }

   }

   @EventListener
   public void onRenderHandPost(RenderHandEvent.Post event) {
      if ((Boolean)this.handsConfig.getValue() && this.shaderManager != null) {
         this.shaderManager.draw();
      }

   }

   private boolean shouldRenderShader(Entity entity) {
      if (!entity.isAlive() && !(Boolean)this.deadConfig.getValue()) {
         return false;
      } else {
         Objects.requireNonNull(entity);
         byte var4 = 0;
         float var10000;
         //$FF: var4->value
         //0->net/minecraft/entity/decoration/EndCrystalEntity
         //1->net/minecraft/entity/ItemEntity
         switch (entity.typeSwitch<invokedynamic>(entity, var4)) {
            case 0:
               EndCrystalEntity endCrystalEntity = (EndCrystalEntity)entity;
               var10000 = (Float)this.crystalsRange.getValue();
               break;
            case 1:
               ItemEntity itemEntity = (ItemEntity)entity;
               var10000 = (Float)this.itemsRange.getValue();
               break;
            default:
               var10000 = (Float)this.rangeConfig.getValue();
         }

         float range = var10000;
         if ((double)MathHelper.square(range) < entity.squaredDistanceTo(this.getCameraPos())) {
            return false;
         } else {
            Objects.requireNonNull(entity);
            Entity var3 = entity;
            var4 = 0;

            while(true) {
               boolean var15;
               //$FF: var4->value
               //0->net/minecraft/entity/player/PlayerEntity
               //1->net/minecraft/entity/mob/Monster
               //2->net/minecraft/entity/passive/AnimalEntity
               //3->net/minecraft/entity/ItemEntity
               //4->net/minecraft/entity/projectile/thrown/ExperienceBottleEntity
               //5->net/minecraft/entity/projectile/thrown/EnderPearlEntity
               //6->net/minecraft/entity/vehicle/AbstractMinecartEntity
               switch (var3.typeSwitch<invokedynamic>(var3, var4)) {
                  case 0:
                     PlayerEntity player = (PlayerEntity)var3;
                     if (!player != mc.player ? (Boolean)this.playersConfig.getValue() : (Boolean)this.selfConfig.getValue()) {
                        var4 = 1;
                        break;
                     }

                     var15 = true;
                     return var15;
                  case 1:
                     Monster monster = (Monster)var3;
                     if (!(Boolean)this.hostilesConfig.getValue()) {
                        var4 = 2;
                        break;
                     }

                     var15 = true;
                     return var15;
                  case 2:
                     AnimalEntity animalEntity = (AnimalEntity)var3;
                     if (!(Boolean)this.passiveConfig.getValue()) {
                        var4 = 3;
                        break;
                     }

                     var15 = true;
                     return var15;
                  case 3:
                     ItemEntity itemEntity = (ItemEntity)var3;
                     if (!(Boolean)this.itemsConfig.getValue()) {
                        var4 = 4;
                        break;
                     }

                     var15 = true;
                     return var15;
                  case 4:
                     ExperienceBottleEntity xpEntity = (ExperienceBottleEntity)var3;
                     if (!(Boolean)this.xpConfig.getValue()) {
                        var4 = 5;
                        break;
                     }

                     var15 = true;
                     return var15;
                  case 5:
                     EnderPearlEntity pearlEntity = (EnderPearlEntity)var3;
                     if (!(Boolean)this.pearlsConfig.getValue()) {
                        var4 = 6;
                        break;
                     }

                     var15 = true;
                     return var15;
                  case 6:
                     AbstractMinecartEntity minecartEntity = (AbstractMinecartEntity)var3;
                     if (!(Boolean)this.minecartsConfig.getValue()) {
                        var4 = 7;
                        break;
                     }

                     var15 = true;
                     return var15;
                  default:
                     var15 = entity instanceof EndCrystalEntity && (Boolean)this.crystalsConfig.getValue();
                     return var15;
               }
            }
         }
      }
   }

   public boolean getDepth() {
      return (Boolean)this.depthConfig.getValue();
   }

   public static enum Fill {
      DEFAULT,
      GRADIENT,
      FLOW,
      LIQUID,
      RAINBOW,
      CRATERS,
      NONE;

      // $FF: synthetic method
      private static Fill[] $values() {
         return new Fill[]{DEFAULT, GRADIENT, FLOW, LIQUID, RAINBOW, CRATERS, NONE};
      }
   }

   public static enum Shaders permits null {
      DEFAULT("outline"),
      BLOOM("bloom") {
         protected ShaderEffect updateEffect(ShadersModule shadersModule) {
            this.effect.addIntUniform("u_GlowInside", (Boolean)shadersModule.glowInside.getValue() ? 1 : 0);
            this.effect.addIntUniform("u_GlowQuality", (Integer)shadersModule.qualityConfig.getValue());
            this.effect.addFltUniform("u_GlowMultiplier", (Float)shadersModule.glowConfig.getValue());
            return super.updateEffect(shadersModule);
         }
      };

      protected final ShaderEffect effect;
      private static final long startTime = System.currentTimeMillis();

      private Shaders(String shaderName) {
         this.effect = new ShaderEffect(shaderName);
      }

      protected ShaderEffect updateEffect(ShadersModule shadersModule) {
         this.effect.addFltUniform("u_ShaderTime", (float)(System.currentTimeMillis() - startTime));
         this.effect.addVec2Uniform("u_Resolution", (float)ShadersModule.mc.getWindow().getFramebufferWidth(), (float)ShadersModule.mc.getWindow().getFramebufferHeight());
         this.effect.addFltUniform("u_Width", (Float)shadersModule.outlineWidth.getValue());
         this.effect.addIntUniform("u_FillMode", ((Fill)shadersModule.fillMode.getValue()).ordinal());
         this.effect.addFltUniform("u_FillAlpha", (Float)shadersModule.fillOpacity.getValue());
         this.effect.addFltUniform("u_GradientFactor", (Float)shadersModule.gradientFactor.getValue() * 16.0F);
         Color gradientColor = shadersModule.gradientColor.getValue();
         this.effect.addVec4Uniform("u_GradientColor", (float)gradientColor.getRed() / 255.0F, (float)gradientColor.getGreen() / 255.0F, (float)gradientColor.getBlue() / 255.0F, (float)gradientColor.getAlpha() / 255.0F);
         this.effect.addFltUniform("u_FlowSpeed", (float)(Integer)shadersModule.flowSpeed.getValue());
         this.effect.addFltUniform("u_FlowFactor", (Float)shadersModule.flowFactor.getValue());
         this.effect.addFltUniform("u_LiquidIntensity", (float)(Integer)shadersModule.liquidSpeed.getValue());
         this.effect.addFltUniform("u_LiquidFactor", (Float)shadersModule.liquidFactor.getValue());
         this.effect.addFltUniform("u_OutlineAlpha", (Float)shadersModule.outlineOpacity.getValue());
         return this.effect;
      }

      // $FF: synthetic method
      private static Shaders[] $values() {
         return new Shaders[]{DEFAULT, BLOOM};
      }
   }
}
