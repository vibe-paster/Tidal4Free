package net.tidal.client.impl.module.render;

import java.awt.Color;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.ColorConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.ConfigGroup;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.combat.hole.HoleBlockType;
import net.tidal.client.impl.combat.hole.HoleData;
import net.tidal.client.impl.event.render.RenderWorldEvent;
import net.tidal.client.impl.module.impl.RenderModule;
import net.tidal.client.impl.render.BoxRender;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Easing;
import net.tidal.client.impl.render.animation.Animation;
import net.tidal.eventbus.annotation.EventListener;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

public class HoleESPModule extends RenderModule {
   public static HoleESPModule INSTANCE;
   Config<Float> rangeConfig = (new NumberConfig.Builder("Range")).setMin(1.0F).setMax(20.0F).setDefaultValue(10.0F).setFormat("m").setDescription("The range to scan for holes").build();
   Config<Boolean> showObsidian = (new BooleanConfig.Builder("ShowObsidian")).setDescription("Renders obsidian holes").setDefaultValue(true).build();
   Config<Boolean> showMixed = (new BooleanConfig.Builder("ShowMixed")).setDescription("Renders mixed holes").setDefaultValue(true).build();
   Config<Boolean> doublesConfig = (new BooleanConfig.Builder("2x1")).setDescription("Scans for double holes").setDefaultValue(false).build();
   Config<Boolean> quadsConfig = (new BooleanConfig.Builder("2x2")).setDescription("Scans for quad holes").setDefaultValue(false).build();
   Config<Void> typesConfig;
   Config<BoxRender> modeConfig;
   Config<Boolean> gradientConfig;
   Config<Float> lineWidth;
   Config<Boolean> bloomConfig;
   Config<Boolean> hideOwnConfig;
   Config<Boolean> edgeFadeConfig;
   Config<Float> fadeRangeConfig;
   Config<Float> boxHeight;
   Config<Color> bedrockColor;
   Config<Color> obsidianColor;
   Config<Color> mixedColor;
   private final ConcurrentMap<HoleData, Animation> fadeAnimations;

   public HoleESPModule() {
      super("HoleESP", "Highlights safe holes around you", GuiCategory.RENDER);
      this.typesConfig = (new ConfigGroup.Builder("Types")).addAll(this.doublesConfig, this.quadsConfig).build();
      this.modeConfig = (new EnumConfig.Builder<BoxRender>("Mode")).setValues(BoxRender.values()).setDescription("Box rendering mode").setDefaultValue(BoxRender.FILL).build();
      this.gradientConfig = (new BooleanConfig.Builder("Gradient")).setDescription("Fades each box from its hole color to transparent across its own height, instead of a flat color").setDefaultValue(false).build();
      this.lineWidth = (new NumberConfig.Builder("LineWidth")).setMin(1.0F).setMax(10.0F).setDefaultValue(2.0F).setVisible(() -> this.modeConfig.getValue() == BoxRender.OUTLINE || this.modeConfig.getValue() == BoxRender.FILL).setDescription("The outline thickness").build();
      this.bloomConfig = (new BooleanConfig.Builder("Bloom")).setDescription("Adds a radiant glow (see Animations > Bloom) around each hole outline").setDefaultValue(true).build();
      this.hideOwnConfig = (new BooleanConfig.Builder("HideOwn")).setDescription("Hides the hole you're currently standing in").setDefaultValue(true).build();
      this.edgeFadeConfig = (new BooleanConfig.Builder("Fade")).setDescription("Fades holes out smoothly as they approach Range's edge, instead of popping off abruptly - also shows your own hole at reduced opacity instead of fully hidden, if HideOwn is on").setDefaultValue(true).build();
      this.fadeRangeConfig = (new NumberConfig.Builder("FadeRange")).setMin(0.0F).setMax(20.0F).setDefaultValue(7.0F).setVisible(() -> this.edgeFadeConfig.getValue()).setDescription("Holes closer than this render at full opacity - beyond it they fade out linearly until Range").build();
      this.boxHeight = (new NumberConfig.Builder("Height")).setMin(-1.0F).setMax(1.0F).setDefaultValue(1.0F).setDescription("The box render height - with Gradient on, negative values flip which end (floor vs. away from it) is solid vs. transparent").build();
      this.bedrockColor = (new ColorConfig.Builder("BedrockColor")).setDescription("The color for bedrock holes").setDefaultValue(Color.GREEN).build();
      this.obsidianColor = (new ColorConfig.Builder("ObsidianColor")).setDescription("The color for bedrock obsidian").setVisible(() -> this.showObsidian.getValue()).setDefaultValue(Color.RED).build();
      this.mixedColor = (new ColorConfig.Builder("MixedColor")).setDescription("The color for mixed holes").setVisible(() -> this.showMixed.getValue()).setDefaultValue(Color.YELLOW).build();
      this.fadeAnimations = new ConcurrentHashMap();
      INSTANCE = this;
   }

   @EventListener
   public void onRenderWorld(RenderWorldEvent.Post event) {
      Collection<HoleData> latestHoleData = (Collection)Managers.HOLE.getResults();

      for(HoleData hole : latestHoleData) {
         if ((hole.getBlockType() != HoleBlockType.OBSIDIAN || (Boolean)this.showObsidian.getValue()) && (hole.getBlockType() != HoleBlockType.MIXED || (Boolean)this.showMixed.getValue())) {
            this.fadeAnimations.computeIfAbsent(hole, (h) -> new Animation(false, 300.0F));
         }
      }

      this.fadeAnimations.entrySet().removeIf((entryx) -> {
         HoleData holeData = (HoleData)entryx.getKey();
         Animation anim = (Animation)entryx.getValue();
         boolean isOwn = mc.player.method_5829().intersects(holeData.getBoundingBox((double)0.5F));
         double dist = holeData.squaredDistanceTo((Entity)mc.player);
         if (!(dist > (double)((Float)this.rangeConfig.getValue() * (Float)this.rangeConfig.getValue())) && (!isOwn || !(Boolean)this.hideOwnConfig.getValue() || (Boolean)this.edgeFadeConfig.getValue())) {
            anim.setState(latestHoleData.contains(holeData));
         } else {
            anim.setState(false);
         }

         if ((holeData.getBlockType() != HoleBlockType.OBSIDIAN || (Boolean)this.showObsidian.getValue()) && (holeData.getBlockType() != HoleBlockType.MIXED || (Boolean)this.showMixed.getValue())) {
            return anim.getFactor() <= 0.01 && !latestHoleData.contains(holeData);
         } else {
            return true;
         }
      });

      for(Map.Entry<HoleData, Animation> entry : this.fadeAnimations.entrySet()) {
         HoleData holeData = (HoleData)entry.getKey();
         Animation anim = (Animation)entry.getValue();
         float transitionFactor = (float)Easing.SMOOTH_STEP.ease(anim.getFactor());
         float edgeFactor = this.getEdgeFadeFactor(holeData);
         this.renderHole(event.getMatrixStack(), holeData.getBoundingBox((double)(Float)this.boxHeight.getValue()), this.getHoleColor(holeData), transitionFactor * edgeFactor);
      }

   }

   private float getEdgeFadeFactor(HoleData holeData) {
      if (!(Boolean)this.edgeFadeConfig.getValue()) {
         return 1.0F;
      } else if ((Boolean)this.hideOwnConfig.getValue() && mc.player.method_5829().intersects(holeData.getBoundingBox((double)0.5F))) {
         return 0.3F;
      } else {
         float fadeRange = (Float)this.fadeRangeConfig.getValue();
         float range = (Float)this.rangeConfig.getValue();
         if (range <= fadeRange) {
            return 1.0F;
         } else {
            double dist = Math.sqrt(holeData.squaredDistanceTo((Entity)mc.player));
            float t = (float)((dist - (double)fadeRange) / (double)(range - fadeRange));
            return 1.0F - MathHelper.clamp(t, 0.0F, 1.0F);
         }
      }
   }

   private void renderHole(MatrixStack matrices, Box box, int color, float transparency) {
      if ((Boolean)this.bloomConfig.getValue()) {
         Managers.BLOOM.glowBox(matrices, box, ColorUtil.withTransparency(new Color(color, false), transparency));
      }

      Color base = new Color(color, false);
      int solid = ColorUtil.withTransparency(base, transparency);
      int fadedSolid = ColorUtil.withTransparency(base, 0.3F * transparency);
      int solidOutline = solid;
      int fadeOutline = solid;
      int solidFill = fadedSolid;
      int fadeFill = fadedSolid;
      if ((Boolean)this.gradientConfig.getValue()) {
         boolean upward = (Float)this.boxHeight.getValue() >= 0.0F;
         solidOutline = upward ? solid : 0;
         fadeOutline = upward ? 0 : solid;
         solidFill = upward ? fadedSolid : 0;
         fadeFill = upward ? 0 : fadedSolid;
      }

      GL11.glLineWidth((Float)this.lineWidth.getValue());
      this.renderGradientOutline(matrices, box, solidOutline, fadeOutline);
      GL11.glLineWidth(1.0F);
      if (this.modeConfig.getValue() == BoxRender.FILL) {
         this.renderGradientFill(matrices, box, solidFill, fadeFill);
      }

   }

   private void renderGradientFill(MatrixStack matrices, Box box, int bottomColor, int topColor) {
      Matrix4f matrix = matrices.peek().getPositionMatrix();
      Vec3d camera = mc.gameRenderer.getCamera().getPos();
      float minX = (float)(box.minX - camera.x);
      float minY = (float)(box.minY - camera.y);
      float minZ = (float)(box.minZ - camera.z);
      float maxX = (float)(box.maxX - camera.x);
      float maxY = (float)(box.maxY - camera.y);
      float maxZ = (float)(box.maxZ - camera.z);
      Managers.RENDER.renderBox((buffer) -> {
         buffer.method_22918(matrix, minX, minY, minZ).color(bottomColor);
         buffer.method_22918(matrix, maxX, minY, minZ).color(bottomColor);
         buffer.method_22918(matrix, maxX, minY, maxZ).color(bottomColor);
         buffer.method_22918(matrix, minX, minY, maxZ).color(bottomColor);
         buffer.method_22918(matrix, minX, maxY, minZ).color(topColor);
         buffer.method_22918(matrix, minX, maxY, maxZ).color(topColor);
         buffer.method_22918(matrix, maxX, maxY, maxZ).color(topColor);
         buffer.method_22918(matrix, maxX, maxY, minZ).color(topColor);
         buffer.method_22918(matrix, minX, minY, minZ).color(bottomColor);
         buffer.method_22918(matrix, minX, maxY, minZ).color(topColor);
         buffer.method_22918(matrix, maxX, maxY, minZ).color(topColor);
         buffer.method_22918(matrix, maxX, minY, minZ).color(bottomColor);
         buffer.method_22918(matrix, maxX, minY, minZ).color(bottomColor);
         buffer.method_22918(matrix, maxX, maxY, minZ).color(topColor);
         buffer.method_22918(matrix, maxX, maxY, maxZ).color(topColor);
         buffer.method_22918(matrix, maxX, minY, maxZ).color(bottomColor);
         buffer.method_22918(matrix, minX, minY, maxZ).color(bottomColor);
         buffer.method_22918(matrix, maxX, minY, maxZ).color(bottomColor);
         buffer.method_22918(matrix, maxX, maxY, maxZ).color(topColor);
         buffer.method_22918(matrix, minX, maxY, maxZ).color(topColor);
         buffer.method_22918(matrix, minX, minY, minZ).color(bottomColor);
         buffer.method_22918(matrix, minX, minY, maxZ).color(bottomColor);
         buffer.method_22918(matrix, minX, maxY, maxZ).color(topColor);
         buffer.method_22918(matrix, minX, maxY, minZ).color(topColor);
      });
   }

   private void renderGradientOutline(MatrixStack matrices, Box box, int bottomColor, int topColor) {
      Matrix4f matrix = matrices.peek().getPositionMatrix();
      Vec3d camera = mc.gameRenderer.getCamera().getPos();
      float minX = (float)(box.minX - camera.x);
      float minY = (float)(box.minY - camera.y);
      float minZ = (float)(box.minZ - camera.z);
      float maxX = (float)(box.maxX - camera.x);
      float maxY = (float)(box.maxY - camera.y);
      float maxZ = (float)(box.maxZ - camera.z);
      Managers.RENDER.renderBoundingBox((buffer) -> {
         buffer.method_22918(matrix, minX, minY, minZ).color(bottomColor);
         buffer.method_22918(matrix, minX, minY, maxZ).color(bottomColor);
         buffer.method_22918(matrix, minX, minY, maxZ).color(bottomColor);
         buffer.method_22918(matrix, maxX, minY, maxZ).color(bottomColor);
         buffer.method_22918(matrix, maxX, minY, maxZ).color(bottomColor);
         buffer.method_22918(matrix, maxX, minY, minZ).color(bottomColor);
         buffer.method_22918(matrix, maxX, minY, minZ).color(bottomColor);
         buffer.method_22918(matrix, minX, minY, minZ).color(bottomColor);
         buffer.method_22918(matrix, minX, maxY, minZ).color(topColor);
         buffer.method_22918(matrix, minX, maxY, maxZ).color(topColor);
         buffer.method_22918(matrix, minX, maxY, maxZ).color(topColor);
         buffer.method_22918(matrix, maxX, maxY, maxZ).color(topColor);
         buffer.method_22918(matrix, maxX, maxY, maxZ).color(topColor);
         buffer.method_22918(matrix, maxX, maxY, minZ).color(topColor);
         buffer.method_22918(matrix, maxX, maxY, minZ).color(topColor);
         buffer.method_22918(matrix, minX, maxY, minZ).color(topColor);
         buffer.method_22918(matrix, minX, minY, minZ).color(bottomColor);
         buffer.method_22918(matrix, minX, maxY, minZ).color(topColor);
         buffer.method_22918(matrix, maxX, minY, minZ).color(bottomColor);
         buffer.method_22918(matrix, maxX, maxY, minZ).color(topColor);
         buffer.method_22918(matrix, maxX, minY, maxZ).color(bottomColor);
         buffer.method_22918(matrix, maxX, maxY, maxZ).color(topColor);
         buffer.method_22918(matrix, minX, minY, maxZ).color(bottomColor);
         buffer.method_22918(matrix, minX, maxY, maxZ).color(topColor);
      });
   }

   private int getHoleColor(HoleData data) {
      int var10000;
      switch (data.getBlockType()) {
         case OBSIDIAN -> var10000 = ((Color)this.obsidianColor.getValue()).getRGB();
         case BEDROCK -> var10000 = ((Color)this.bedrockColor.getValue()).getRGB();
         case MIXED -> var10000 = ((Color)this.mixedColor.getValue()).getRGB();
         default -> throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   public boolean shouldGetDoubles() {
      return this.isEnabled() && (Boolean)this.doublesConfig.getValue();
   }

   public boolean shouldGetQuads() {
      return this.isEnabled() && (Boolean)this.quadsConfig.getValue();
   }

   public float getRange() {
      return (Float)this.rangeConfig.getValue();
   }
}
