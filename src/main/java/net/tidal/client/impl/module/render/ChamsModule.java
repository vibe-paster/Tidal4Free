package net.tidal.client.impl.module.render;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import lombok.Generated;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.ColorConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.ConfigGroup;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.config.ToggleableConfigGroup;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.combat.TotemPopEvent;
import net.tidal.client.impl.event.entity.EntityDeathEvent;
import net.tidal.client.impl.event.render.RenderEntityWorldEvent;
import net.tidal.client.impl.event.render.RenderWorldEvent;
import net.tidal.client.impl.imixin.ILimbAnimator;
import net.tidal.client.impl.imixin.ILivingEntity;
import net.tidal.client.impl.module.client.SocialsModule;
import net.tidal.client.impl.module.impl.RenderModule;
import net.tidal.client.impl.render.ChamsMode;
import net.tidal.client.impl.render.ChamsRenderer;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.animation.Animation;
import net.tidal.eventbus.annotation.EventListener;
import org.joml.Matrix4f;

public class ChamsModule extends RenderModule {
   private static ChamsModule INSTANCE;
   public Config<Float> range = (new NumberConfig.Builder("Range")).setMin(0.0F).setDefaultValue(30.0F).setMax(250.0F).setDescription("If entity is within this range we apply chams").build();
   public Config<Boolean> fade = (new BooleanConfig.Builder("Fade")).setDescription("Fades the chams overlay out as an entity nears the edge of Range").setDefaultValue(false).build();
   public Config<Float> fadeRadius = (new NumberConfig.Builder("FadeRadius")).setMin(0.0F).setMax(100.0F).setDefaultValue(50.0F).setFormat("%").setVisible(() -> this.fade.getValue()).setDescription("The percentage of Range, counting inward from the edge, over which the fade happens").build();
   public Config<Void> fadeConfig;
   public Config<Float> lineWidth;
   public Config<Boolean> lineBloom;
   public Config<Boolean> vividFill;
   public Config<Void> styleConfig;
   public Config<Boolean> shineConfig;
   public Config<Boolean> extraLayer;
   public Config<ChamsMode> playersMode;
   public Config<ChamsMode> hostilesMode;
   public Config<ChamsMode> passivesMode;
   public Config<ChamsMode> crystalsMode;
   public Config<ChamsMode> selfMode;
   public Config<Void> targetConfig;
   public Config<ChamsRenderer> popMode;
   public Config<Boolean> popOnDeath;
   public Config<Float> popDuration;
   public Config<PopAnimationMode> popAnimationMode;
   public Config<Float> popFloatSpeed;
   public Config<Float> popScaleSpeed;
   public Config<Float> popSpinSpeed;
   public Config<Boolean> popAnimate;
   public Config<Boolean> popBoost;
   public Config<Boolean> popRainbow;
   public Config<Color> popGhostColor;
   public Config<Float> popRainbowSpeed;
   public Config<Boolean> popGlow;
   public Config<Boolean> popLightBeam;
   public Config<Float> popBeamWidth;
   public Config<Float> popBeamMaxHeight;
   public Config<Float> popBeamOffset;
   public Config<Boolean> popConfig;
   public Config<Boolean> throughWalls;
   public Config<Float> scale;
   public Config<Float> speed;
   public Config<Float> strength;
   public Config<Color> fillColor;
   public Config<Color> lineColor;
   public Config<Color> shineColor;
   public Config<Void> colorConfig;
   private final Map<PopEntity, Animation> pops;

   public ChamsModule() {
      super("Chams", "Renders entity models through walls", GuiCategory.RENDER);
      this.fadeConfig = (new ConfigGroup.Builder("Fade")).addAll(this.fade, this.fadeRadius).build();
      this.lineWidth = (new NumberConfig.Builder("LineWidth")).setMin(0.5F).setMax(10.0F).setDefaultValue(2.0F).setVisible(this::isLineEnabled).setDescription("The thickness of the Line outline").build();
      this.lineBloom = (new BooleanConfig.Builder("Bloom")).setDescription("Adds a radiant glow (see Animations > Bloom) around the Line outline").setVisible(this::isLineEnabled).setDefaultValue(true).build();
      this.vividFill = (new BooleanConfig.Builder("VividFill")).setDescription("Blends the Fill overlay as a brighter, more saturated color instead of standard alpha blending, so it reads less washed-out at low opacity - ported from Sn0w's Chams 'Shiny' option").setVisible(this::isFillEnabled).setDefaultValue(false).build();
      this.styleConfig = (new ConfigGroup.Builder("Style")).addAll(this.lineWidth, this.lineBloom, this.vividFill).build();
      this.shineConfig = (new BooleanConfig.Builder("Shine")).setDescription("Renders an animated glint over any entity Chams is currently applying to, regardless of its Fill/Line/Plain mode").setDefaultValue(false).build();
      this.extraLayer = (new BooleanConfig.Builder("ExtraLayer")).setDefaultValue(true).build();
      this.playersMode = (new EnumConfig.Builder<ChamsMode>("Players")).setValues(ChamsMode.values()).setDefaultValue(ChamsMode.BOTH).setDescription("Chams mode for other players").build();
      this.hostilesMode = (new EnumConfig.Builder<ChamsMode>("Hostiles")).setValues(ChamsMode.values()).setDefaultValue(ChamsMode.OFF).setDescription("Chams mode for hostile mobs").build();
      this.passivesMode = (new EnumConfig.Builder<ChamsMode>("Passives")).setValues(ChamsMode.values()).setDefaultValue(ChamsMode.OFF).setDescription("Chams mode for passive mobs").build();
      this.crystalsMode = (new EnumConfig.Builder<ChamsMode>("Crystals")).setValues(ChamsMode.values()).setDefaultValue(ChamsMode.OFF).setDescription("Chams mode for end crystals").build();
      this.selfMode = (new EnumConfig.Builder<ChamsMode>("Self")).setValues(ChamsMode.values()).setDefaultValue(ChamsMode.OFF).setDescription("Chams mode for your own player - only visible in third person or Freecam").build();
      this.targetConfig = (new ConfigGroup.Builder("Target")).addAll(this.playersMode, this.hostilesMode, this.passivesMode, this.crystalsMode, this.selfMode).build();
      this.popMode = (new EnumConfig.Builder<ChamsRenderer>("Mode")).setValues(new ChamsRenderer[]{ChamsRenderer.CHAMS, ChamsRenderer.LINE, ChamsRenderer.BOTH}).setDefaultValue(ChamsRenderer.BOTH).setDescription("How to render the pop ghost").build();
      this.popOnDeath = (new BooleanConfig.Builder("OnDeath")).setDescription("Also spawns the ghost on a normal death, not just a totem pop").setDefaultValue(false).build();
      this.popDuration = (new NumberConfig.Builder("Duration")).setMin(0.5F).setMax(5.0F).setDefaultValue(1.5F).setFormat("s").setDescription("How long the ghost lasts").build();
      this.popAnimationMode = (new EnumConfig.Builder<PopAnimationMode>("Animation")).setValues(ChamsModule.PopAnimationMode.values()).setDefaultValue(ChamsModule.PopAnimationMode.FLOAT).setDescription("How the ghost animates over its lifetime").build();
      this.popFloatSpeed = (new NumberConfig.Builder("FloatSpeed")).setMin(0.1F).setMax(2.0F).setDefaultValue(0.5F).setVisible(() -> this.popAnimationMode.getValue() == ChamsModule.PopAnimationMode.FLOAT).setDescription("How fast the ghost floats upward").build();
      this.popScaleSpeed = (new NumberConfig.Builder("ScaleSpeed")).setMin(0.1F).setMax(1.0F).setDefaultValue(0.2F).setVisible(() -> this.popAnimationMode.getValue() == ChamsModule.PopAnimationMode.SCALE_UP).setDescription("How fast the ghost scales up").build();
      this.popSpinSpeed = (new NumberConfig.Builder("SpinSpeed")).setMin(0.1F).setMax(10.0F).setDefaultValue(2.0F).setVisible(() -> this.popAnimationMode.getValue() == ChamsModule.PopAnimationMode.SPIN).setDescription("How fast the ghost spins").build();
      this.popAnimate = (new BooleanConfig.Builder("Animate")).setDescription("Exaggerates the ghost's frozen limb pose instead of holding a static T-pose").setDefaultValue(true).build();
      this.popBoost = (new BooleanConfig.Builder("Boost")).setDescription("Gives the ghost a randomized arm-swing flourish instead of its exact frozen pose").setVisible(() -> this.popAnimate.getValue()).setDefaultValue(false).build();
      this.popRainbow = (new BooleanConfig.Builder("Rainbow")).setDescription("Makes the ghost color cycle instead of using GhostColor").setDefaultValue(false).build();
      this.popGhostColor = (new ColorConfig.Builder("GhostColor")).setGlobalColor().setTransparency(true).setVisible(() -> !(Boolean)this.popRainbow.getValue()).setDescription("Color of the ghost effect").build();
      this.popRainbowSpeed = (new NumberConfig.Builder("RainbowSpeed")).setMin(0.1F).setMax(5.0F).setDefaultValue(1.0F).setVisible(() -> this.popRainbow.getValue()).setDescription("How fast the rainbow cycles").build();
      this.popGlow = (new BooleanConfig.Builder("Glow")).setDescription("Adds a bloom outline around the ghost").setDefaultValue(false).build();
      this.popLightBeam = (new BooleanConfig.Builder("LightBeam")).setDescription("Shows a beam of light from the sky down to the pop position").setDefaultValue(true).build();
      this.popBeamWidth = (new NumberConfig.Builder("BeamWidth")).setMin(0.1F).setMax(2.0F).setDefaultValue(0.5F).setVisible(() -> this.popLightBeam.getValue()).setDescription("Width of the light beam").build();
      this.popBeamMaxHeight = (new NumberConfig.Builder("BeamMaxHeight")).setMin(15.0F).setMax(256.0F).setDefaultValue(15.0F).setVisible(() -> this.popLightBeam.getValue()).setDescription("Height of the light beam above the pop position").build();
      this.popBeamOffset = (new NumberConfig.Builder("BeamOffset")).setMin(-20.0F).setMax(5.0F).setDefaultValue(-15.0F).setVisible(() -> this.popLightBeam.getValue()).setDescription("Vertical offset of the beam from the pop position").build();
      this.popConfig = (new ToggleableConfigGroup.Builder("Pop")).addAll(this.popMode, this.popOnDeath, this.popDuration, this.popAnimationMode, this.popFloatSpeed, this.popScaleSpeed, this.popSpinSpeed, this.popAnimate, this.popBoost, this.popRainbow, this.popGhostColor, this.popRainbowSpeed, this.popGlow, this.popLightBeam, this.popBeamWidth, this.popBeamMaxHeight, this.popBeamOffset).setDefaultValue(false).setDescription("Renders a fading ghost copy of a player's model wherever they popped a totem").build();
      this.throughWalls = (new BooleanConfig.Builder("ThroughWalls")).setDescription("Renders chams even behind walls instead of respecting normal occlusion").setDefaultValue(true).build();
      this.scale = (new NumberConfig.Builder("Scale")).setMin(0.1F).setMax(2.0F).setDefaultValue(1.0F).setVisible(() -> this.shineConfig.getValue()).build();
      this.speed = (new NumberConfig.Builder("Speed")).setMin(0.0F).setMax(1.0F).setDefaultValue(0.5F).setVisible(() -> this.shineConfig.getValue()).build();
      this.strength = (new NumberConfig.Builder("Strength")).setMin(0.0F).setMax(1.0F).setDefaultValue(1.0F).setVisible(() -> this.shineConfig.getValue()).setDescription("Glint layer intensity, matching vanilla's own glint strength option").build();
      this.fillColor = (new ColorConfig.Builder("FillColor")).setGlobalColor().setTransparency(true).setVisible(this::isFillEnabled).build();
      this.lineColor = (new ColorConfig.Builder("LineColor")).setGlobalColor().setTransparency(true).setVisible(this::isLineEnabled).build();
      this.shineColor = (new ColorConfig.Builder("ShineColor")).setGlobalColor().setTransparency(true).setVisible(() -> this.isShining()).build();
      this.colorConfig = (new ConfigGroup.Builder("Color")).addAll(this.fillColor, this.lineColor, this.shineColor).build();
      this.pops = new ConcurrentHashMap();
      INSTANCE = this;
   }

   @EventListener
   public void onPop(TotemPopEvent event) {
      if ((Boolean)this.popConfig.getValue() && event.getEntity() != mc.player) {
         this.spawnPop((PlayerEntity)event.getEntity());
      }
   }

   @EventListener
   public void onDeath(EntityDeathEvent event) {
      if ((Boolean)this.popConfig.getValue() && (Boolean)this.popOnDeath.getValue() && event.getEntity() != mc.player) {
         Entity var3 = event.getEntity();
         if (var3 instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity)var3;
            this.spawnPop(player);
            return;
         }
      }

   }

   private void spawnPop(PlayerEntity player) {
      PopEntity entity = new PopEntity(player);
      if (!(Boolean)this.popAnimate.getValue()) {
         ((ILimbAnimator)entity.field_42108).setPos(0.0F);
         entity.field_42108.setSpeed(0.0F);
      } else if ((Boolean)this.popBoost.getValue()) {
         ((ILimbAnimator)entity.field_42108).setPos(0.0F);
         entity.field_42108.setSpeed((float)(Math.random() * 0.6 + 0.2));
      } else {
         ((ILimbAnimator)entity.field_42108).setPos(entity.field_42108.getPos() * 2.0F);
      }

      this.pops.put(entity, new Animation(true, (Float)this.popDuration.getValue() * 1000.0F));
   }

   @EventListener
   public void onRenderWorld(RenderEntityWorldEvent.Post event) {
      for(Map.Entry<PopEntity, Animation> entry : this.pops.entrySet()) {
         PopEntity entity = (PopEntity)entry.getKey();
         Animation animation = (Animation)entry.getValue();
         animation.setState(false);
         PopRenderState state = this.computePopRenderState(animation);
         ChamsRenderer.render(this.popMode.getValue(), entity, event.getTickDelta(), state.color(), state.color(), state.alpha(), state.extraOffset(), state.extraScale(), state.extraYawDegrees());
      }

      this.pops.entrySet().removeIf((entryx) -> ((Animation)entryx.getValue()).getFactor() < 0.01);
   }

   @EventListener
   public void onRenderWorldEffects(RenderWorldEvent.Post event) {
      if ((Boolean)this.popConfig.getValue() && !this.pops.isEmpty()) {
         for(Map.Entry<PopEntity, Animation> entry : this.pops.entrySet()) {
            PopEntity entity = (PopEntity)entry.getKey();
            PopRenderState state = this.computePopRenderState((Animation)entry.getValue());
            if ((Boolean)this.popGlow.getValue()) {
               Managers.BLOOM.glowBox(event.getMatrixStack(), entity.method_5829().offset(state.extraOffset()), state.color());
            }

            if ((Boolean)this.popLightBeam.getValue()) {
               this.renderPopLightBeam(event.getMatrixStack(), entity.method_19538().add(state.extraOffset()), state.alpha(), state.color());
            }
         }

      }
   }

   private PopRenderState computePopRenderState(Animation animation) {
      float alpha = (float)animation.getFactor();
      float progress = 1.0F - alpha;
      int baseColor = (Boolean)this.popRainbow.getValue() ? Color.getHSBColor(ColorUtil.getRainbowHue((Float)this.popRainbowSpeed.getValue() * 10.0F, 0), 1.0F, 1.0F).getRGB() : ((Color)this.popGhostColor.getValue()).getRGB();
      int color = ColorUtil.withTransparency(baseColor, alpha);
      Vec3d extraOffset = Vec3d.ZERO;
      float extraScale = 1.0F;
      float extraYawDegrees = 0.0F;
      switch (((PopAnimationMode)this.popAnimationMode.getValue()).ordinal()) {
         case 0:
            extraOffset = new Vec3d((double)0.0F, (double)(progress * (Float)this.popFloatSpeed.getValue() * (Float)this.popDuration.getValue()), (double)0.0F);
            break;
         case 1:
            extraScale = 1.0F + progress * (Float)this.popScaleSpeed.getValue();
            break;
         case 2:
            extraYawDegrees = progress * (Float)this.popSpinSpeed.getValue() * (Float)this.popDuration.getValue() * 360.0F;
         case 3:
      }

      return new PopRenderState(alpha, color, extraOffset, extraScale, extraYawDegrees);
   }

   private void renderPopLightBeam(MatrixStack matrices, Vec3d pos, float alpha, int color) {
      Vec3d camera = mc.gameRenderer.getCamera().getPos();
      float baseX = (float)(pos.x - camera.x);
      float baseY = (float)(pos.y - camera.y + (double)(Float)this.popBeamOffset.getValue());
      float baseZ = (float)(pos.z - camera.z);
      float width = (Float)this.popBeamWidth.getValue() / 2.0F;
      float height = (Float)this.popBeamMaxHeight.getValue();
      int segments = 8;
      int topColor = ColorUtil.withTransparency(color, 0.0F);
      int bottomColor = ColorUtil.withTransparency(color, alpha);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableDepthTest();
      RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
      Matrix4f matrix = matrices.peek().getPositionMatrix();
      BufferBuilder builder = Tessellator.getInstance().begin(DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);

      for(int i = 0; i < segments; ++i) {
         double angle = (double)i * Math.PI * (double)2.0F / (double)segments;
         double nextAngle = (double)(i + 1) * Math.PI * (double)2.0F / (double)segments;
         float x1 = (float)(Math.cos(angle) * (double)width);
         float z1 = (float)(Math.sin(angle) * (double)width);
         float x2 = (float)(Math.cos(nextAngle) * (double)width);
         float z2 = (float)(Math.sin(nextAngle) * (double)width);
         builder.method_22918(matrix, baseX, baseY + height, baseZ).color(topColor);
         builder.method_22918(matrix, baseX + x1, baseY + height, baseZ + z1).color(topColor);
         builder.method_22918(matrix, baseX + x2, baseY + height, baseZ + z2).color(topColor);
         builder.method_22918(matrix, baseX + x1, baseY + height, baseZ + z1).color(topColor);
         builder.method_22918(matrix, baseX, baseY, baseZ).color(bottomColor);
         builder.method_22918(matrix, baseX + x2, baseY + height, baseZ + z2).color(topColor);
      }

      BuiltBuffer built = builder.endNullable();
      if (built != null) {
         BufferRenderer.drawWithGlobalProgram(built);
      }

      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
   }

   public ChamsMode getMode(Entity entity) {
      if (entity != mc.player) {
         if (entity instanceof EndCrystalEntity) {
            return this.crystalsMode.getValue();
         } else if (entity instanceof PlayerEntity) {
            return this.playersMode.getValue();
         } else if (entity instanceof AnimalEntity) {
            return this.passivesMode.getValue();
         } else {
            return entity instanceof Monster ? (ChamsMode)this.hostilesMode.getValue() : ChamsMode.OFF;
         }
      } else {
         boolean visible = FreecamModule.INSTANCE != null && FreecamModule.INSTANCE.isEnabled() || !mc.options.getPerspective().isFirstPerson();
         return visible ? (ChamsMode)this.selfMode.getValue() : ChamsMode.OFF;
      }
   }

   public ChamsRenderer getRenderer(Entity entity) {
      return this.getMode(entity).toRenderer();
   }

   private boolean anyModeIncludes(ChamsRenderer style) {
      return Stream.of(this.playersMode, this.hostilesMode, this.passivesMode, this.crystalsMode, this.selfMode).map(Config::getValue).map(ChamsMode::toRenderer).anyMatch((r) -> r == style || r == ChamsRenderer.BOTH);
   }

   public boolean isFillEnabled() {
      return this.anyModeIncludes(ChamsRenderer.CHAMS);
   }

   public boolean isLineEnabled() {
      return this.anyModeIncludes(ChamsRenderer.LINE);
   }

   public boolean isShining() {
      return (Boolean)this.shineConfig.getValue();
   }

   public boolean isThroughWalls() {
      return (Boolean)this.throughWalls.getValue();
   }

   public boolean isValid(Entity entity) {
      return Managers.RENDER.isVisible(entity.method_5829()) && !((double)MathHelper.square((Float)this.range.getValue()) < entity.squaredDistanceTo(this.getCameraPos())) ? this.getMode(entity).isEnabled() : false;
   }

   public static ChamsModule getInstance() {
      return INSTANCE;
   }

   public float getFadeFactor(Entity entity) {
      if (!(Boolean)this.fade.getValue()) {
         return 1.0F;
      } else {
         float fadeStart = 1.0F - (Float)this.fadeRadius.getValue() / 100.0F;
         float distanceFactor = (float)(Math.sqrt(entity.squaredDistanceTo(this.getCameraPos())) / (double)(Float)this.range.getValue());
         return 1.0F - MathHelper.clamp((distanceFactor - fadeStart) / (1.0F - fadeStart), 0.0F, 1.0F);
      }
   }

   private Color applyFade(Entity entity, Color color) {
      if (!(Boolean)this.fade.getValue()) {
         return color;
      } else {
         float alpha = (float)color.getAlpha() / 255.0F * this.getFadeFactor(entity);
         return new Color(ColorUtil.withTransparency(color, alpha), true);
      }
   }

   public Color getFillColor(Entity entity) {
      return this.applyFade(entity, SocialsModule.INSTANCE.getEntityColor(entity, this.fillColor.getValue()));
   }

   public Color getLineColor(Entity entity) {
      return this.applyFade(entity, SocialsModule.INSTANCE.getEntityColor(entity, this.lineColor.getValue()));
   }

   public Color getShineColor(Entity entity) {
      Color color = this.applyFade(entity, SocialsModule.INSTANCE.getEntityColor(entity, this.shineColor.getValue()));
      return new Color(ColorUtil.withTransparency(color, (float)color.getAlpha() / 255.0F * (Float)this.strength.getValue()), true);
   }

   public float getLineWidth() {
      return (Float)this.lineWidth.getValue();
   }

   public boolean isLineBloomEnabled() {
      return (Boolean)this.lineBloom.getValue();
   }

   public boolean isVividFillEnabled() {
      return (Boolean)this.vividFill.getValue();
   }

   public float getSpeed() {
      return (Float)this.speed.getValue();
   }

   public float getScale() {
      return (Float)this.scale.getValue();
   }

   public float getStrength() {
      return (Float)this.strength.getValue();
   }

   @Generated
   public Config<Float> getRange() {
      return this.range;
   }

   @Generated
   public Config<Boolean> getFade() {
      return this.fade;
   }

   @Generated
   public Config<Float> getFadeRadius() {
      return this.fadeRadius;
   }

   @Generated
   public Config<Void> getFadeConfig() {
      return this.fadeConfig;
   }

   @Generated
   public Config<Boolean> getLineBloom() {
      return this.lineBloom;
   }

   @Generated
   public Config<Boolean> getVividFill() {
      return this.vividFill;
   }

   @Generated
   public Config<Void> getStyleConfig() {
      return this.styleConfig;
   }

   @Generated
   public Config<Boolean> getShineConfig() {
      return this.shineConfig;
   }

   @Generated
   public Config<Boolean> getExtraLayer() {
      return this.extraLayer;
   }

   @Generated
   public Config<ChamsMode> getPlayersMode() {
      return this.playersMode;
   }

   @Generated
   public Config<ChamsMode> getHostilesMode() {
      return this.hostilesMode;
   }

   @Generated
   public Config<ChamsMode> getPassivesMode() {
      return this.passivesMode;
   }

   @Generated
   public Config<ChamsMode> getCrystalsMode() {
      return this.crystalsMode;
   }

   @Generated
   public Config<ChamsMode> getSelfMode() {
      return this.selfMode;
   }

   @Generated
   public Config<Void> getTargetConfig() {
      return this.targetConfig;
   }

   @Generated
   public Config<ChamsRenderer> getPopMode() {
      return this.popMode;
   }

   @Generated
   public Config<Boolean> getPopOnDeath() {
      return this.popOnDeath;
   }

   @Generated
   public Config<Float> getPopDuration() {
      return this.popDuration;
   }

   @Generated
   public Config<PopAnimationMode> getPopAnimationMode() {
      return this.popAnimationMode;
   }

   @Generated
   public Config<Float> getPopFloatSpeed() {
      return this.popFloatSpeed;
   }

   @Generated
   public Config<Float> getPopScaleSpeed() {
      return this.popScaleSpeed;
   }

   @Generated
   public Config<Float> getPopSpinSpeed() {
      return this.popSpinSpeed;
   }

   @Generated
   public Config<Boolean> getPopAnimate() {
      return this.popAnimate;
   }

   @Generated
   public Config<Boolean> getPopBoost() {
      return this.popBoost;
   }

   @Generated
   public Config<Boolean> getPopRainbow() {
      return this.popRainbow;
   }

   @Generated
   public Config<Color> getPopGhostColor() {
      return this.popGhostColor;
   }

   @Generated
   public Config<Float> getPopRainbowSpeed() {
      return this.popRainbowSpeed;
   }

   @Generated
   public Config<Boolean> getPopGlow() {
      return this.popGlow;
   }

   @Generated
   public Config<Boolean> getPopLightBeam() {
      return this.popLightBeam;
   }

   @Generated
   public Config<Float> getPopBeamWidth() {
      return this.popBeamWidth;
   }

   @Generated
   public Config<Float> getPopBeamMaxHeight() {
      return this.popBeamMaxHeight;
   }

   @Generated
   public Config<Float> getPopBeamOffset() {
      return this.popBeamOffset;
   }

   @Generated
   public Config<Boolean> getPopConfig() {
      return this.popConfig;
   }

   @Generated
   public Config<Boolean> getThroughWalls() {
      return this.throughWalls;
   }

   @Generated
   public Config<Color> getFillColor() {
      return this.fillColor;
   }

   @Generated
   public Config<Color> getLineColor() {
      return this.lineColor;
   }

   @Generated
   public Config<Color> getShineColor() {
      return this.shineColor;
   }

   @Generated
   public Config<Void> getColorConfig() {
      return this.colorConfig;
   }

   @Generated
   public Map<PopEntity, Animation> getPops() {
      return this.pops;
   }

   private static record PopRenderState(float alpha, int color, Vec3d extraOffset, float extraScale, float extraYawDegrees) {
   }

   private static enum PopAnimationMode {
      FLOAT,
      SCALE_UP,
      SPIN,
      FADE;

      // $FF: synthetic method
      private static PopAnimationMode[] $values() {
         return new PopAnimationMode[]{FLOAT, SCALE_UP, SPIN, FADE};
      }
   }

   public static class PopEntity extends OtherClientPlayerEntity {
      public PopEntity(PlayerEntity player) {
         super(ChamsModule.mc.world, new GameProfile(UUID.fromString("bee73d65-2fcd-4fbd-a259-468e65274338"), player.method_5477().getString()));
         this.method_5719(player);
         this.field_5982 = this.method_36454();
         this.field_6004 = this.method_36455();
         this.field_6241 = player.method_5791();
         this.field_6259 = this.field_6241;
         this.field_6283 = player.field_6283;
         this.field_6220 = this.field_6283;
         this.method_6127().setFrom(player.method_6127());
         this.method_18380(player.method_18376());
         this.field_42108.setSpeed(player.field_42108.getSpeed());
         ((ILimbAnimator)this.field_42108).setPos(player.field_42108.getPos());
         ((ILivingEntity)this).setLeaningPitch(player.method_6024(1.0F));
         ((ILivingEntity)this).setLastLeaningPitch(player.method_6024(1.0F));
      }
   }
}
