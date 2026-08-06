package net.tidal.client.impl.render.manager;

import com.mojang.blaze3d.platform.GlStateManager.DstFactor;
import com.mojang.blaze3d.platform.GlStateManager.SrcFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.PostEffectPass;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.DefaultFramebufferSet;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.GenericFeature;
import net.tidal.client.impl.event.render.RenderShaderEvent;
import net.tidal.client.impl.event.render.RenderWorldEvent;
import net.tidal.client.impl.imixin.IGameRenderer;
import net.tidal.client.impl.imixin.IPostEffectProcessor;
import net.tidal.client.impl.module.client.AnimationsModule;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.shader.ShaderEffect;
import net.tidal.client.impl.render.shader.Uniform;
import net.tidal.eventbus.EventBus;
import net.tidal.eventbus.annotation.EventListener;
import org.joml.Matrix4f;

public class BloomManager extends GenericFeature {
   private static final Identifier EFFECT_ID = Identifier.of("tidal", "bloom");
   private static final float SOURCE_LINE_WIDTH = 1.5F;
   private Framebuffer capture;

   public BloomManager() {
      super("Bloom");
      EventBus.INSTANCE.subscribe(this);
   }

   private Framebuffer getCapture() {
      if (this.capture == null) {
         this.capture = new SimpleFramebuffer(mc.getWindow().getFramebufferWidth(), mc.getWindow().getFramebufferHeight(), true);
         this.capture.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
      }

      return this.capture;
   }

   @EventListener
   public void onRenderShader(RenderShaderEvent event) {
      if (AnimationsModule.INSTANCE.isBloomEnabled()) {
         this.getCapture().setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
         this.getCapture().clear();
         mc.getFramebuffer().beginWrite(false);
      }
   }

   @EventListener
   public void onResize(RenderWorldEvent.Resized event) {
      if (this.capture != null) {
         this.capture.resize(event.getWidth(), event.getHeight());
      }

   }

   public void glowBox(MatrixStack matrices, Box box, int color) {
      Matrix4f matrix = matrices.peek().getPositionMatrix();
      Vec3d camera = mc.gameRenderer.getCamera().getPos();
      float minX = (float)(box.minX - camera.x);
      float minY = (float)(box.minY - camera.y);
      float minZ = (float)(box.minZ - camera.z);
      float maxX = (float)(box.maxX - camera.x);
      float maxY = (float)(box.maxY - camera.y);
      float maxZ = (float)(box.maxZ - camera.z);
      this.glowLines(matrix, (consumer) -> {
         consumer.accept(minX, minY, minZ, minX, minY, maxZ);
         consumer.accept(minX, minY, maxZ, maxX, minY, maxZ);
         consumer.accept(maxX, minY, maxZ, maxX, minY, minZ);
         consumer.accept(maxX, minY, minZ, minX, minY, minZ);
         consumer.accept(minX, maxY, minZ, minX, maxY, maxZ);
         consumer.accept(minX, maxY, maxZ, maxX, maxY, maxZ);
         consumer.accept(maxX, maxY, maxZ, maxX, maxY, minZ);
         consumer.accept(maxX, maxY, minZ, minX, maxY, minZ);
         consumer.accept(minX, minY, minZ, minX, maxY, minZ);
         consumer.accept(maxX, minY, minZ, maxX, maxY, minZ);
         consumer.accept(maxX, minY, maxZ, maxX, maxY, maxZ);
         consumer.accept(minX, minY, maxZ, minX, maxY, maxZ);
      }, color);
   }

   public void glowLines(Matrix4f matrix, LineGeometry geometry, int color) {
      this.glowLines(matrix, geometry, (JointGeometry)null, color);
   }

   public void glowLines(Matrix4f matrix, LineGeometry geometry, JointGeometry joints, int color) {
      if (AnimationsModule.INSTANCE.isBloomEnabled()) {
         this.getCapture().beginWrite(false);
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableDepthTest();
         RenderSystem.disableCull();
         RenderSystem.lineWidth(1.5F);
         BufferBuilder builder = Tessellator.getInstance().begin(DrawMode.LINES, VertexFormats.LINES);
         geometry.emit((x1, y1, z1, x2, y2, z2) -> {
            float dx = x2 - x1;
            float dy = y2 - y1;
            float dz = z2 - z1;
            builder.method_22918(matrix, x1, y1, z1).color(-1).normal(dx, dy, dz);
            builder.method_22918(matrix, x2, y2, z2).color(-1).normal(dx, dy, dz);
         });
         BuiltBuffer built = builder.endNullable();
         if (built != null) {
            RenderSystem.setShader(ShaderProgramKeys.RENDERTYPE_LINES);
            float[] rgba = ColorUtil.getRGBValues(color);
            RenderSystem.setShaderColor(rgba[0], rgba[1], rgba[2], rgba[3]);
            BufferRenderer.drawWithGlobalProgram(built);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         }

         RenderSystem.lineWidth(1.0F);
         RenderSystem.enableCull();
         RenderSystem.enableDepthTest();
         mc.getFramebuffer().beginWrite(false);
      }
   }

   @EventListener(
      priority = Integer.MIN_VALUE
   )
   public void onRenderWorldPost(RenderWorldEvent.Post event) {
      if (AnimationsModule.INSTANCE.isBloomEnabled() && this.capture != null) {
         ShaderEffect effect = new ShaderEffect("bloom");
         effect.addFltUniform("u_ShaderTime", 0.0F);
         effect.addVec2Uniform("u_Resolution", (float)mc.getWindow().getFramebufferWidth(), (float)mc.getWindow().getFramebufferHeight());
         effect.addFltUniform("u_Width", AnimationsModule.INSTANCE.getBloomWidth() * 4.0F);
         effect.addIntUniform("u_GlowInside", 0);
         effect.addIntUniform("u_GlowQuality", AnimationsModule.INSTANCE.getBloomQuality());
         effect.addFltUniform("u_GlowMultiplier", AnimationsModule.INSTANCE.getBloomIntensity());
         effect.addIntUniform("u_FillMode", 0);
         effect.addFltUniform("u_FillAlpha", 1.0F);
         effect.addVec4Uniform("u_GradientColor", 1.0F, 1.0F, 1.0F, 1.0F);
         effect.addFltUniform("u_GradientFactor", 1.0F);
         effect.addFltUniform("u_FlowSpeed", 1.0F);
         effect.addFltUniform("u_FlowFactor", 1.0F);
         effect.addFltUniform("u_LiquidIntensity", 1.0F);
         effect.addFltUniform("u_LiquidFactor", 1.0F);
         effect.addFltUniform("u_OutlineAlpha", AnimationsModule.INSTANCE.getBloomOpacity());
         PostEffectProcessor shader = mc.getShaderLoader().loadPostEffect(EFFECT_ID, DefaultFramebufferSet.MAIN_ONLY);
         ShaderProgram program = ((PostEffectPass)((IPostEffectProcessor)shader).getPasses().getFirst()).getProgram();
         program.addSamplerTexture("DiffuseSampler", this.capture.getColorAttachment());

         for(Uniform<?> uniform : effect.getUniforms().values()) {
            uniform.applyUniform(program);
         }

         shader.render(this.capture, ((IGameRenderer)mc.gameRenderer).getPool());
         mc.getFramebuffer().beginWrite(false);
         RenderSystem.enableBlend();
         RenderSystem.disableCull();
         RenderSystem.blendFuncSeparate(SrcFactor.SRC_ALPHA, DstFactor.ONE, SrcFactor.ZERO, DstFactor.ONE);
         this.capture.drawInternal(mc.getWindow().getFramebufferWidth(), mc.getWindow().getFramebufferHeight());
         RenderSystem.enableDepthTest();
         RenderSystem.disableBlend();
         RenderSystem.enableCull();
      }
   }

   @FunctionalInterface
   public interface JointConsumer {
      void accept(float var1, float var2, float var3);
   }

   @FunctionalInterface
   public interface JointGeometry {
      void emit(JointConsumer var1);
   }

   @FunctionalInterface
   public interface LineGeometry {
      void emit(SegmentConsumer var1);
   }

   @FunctionalInterface
   public interface SegmentConsumer {
      void accept(float var1, float var2, float var3, float var4, float var5, float var6);
   }
}
