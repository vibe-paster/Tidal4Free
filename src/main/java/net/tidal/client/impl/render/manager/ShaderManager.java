package net.tidal.client.impl.render.manager;

import com.mojang.blaze3d.platform.GlStateManager.DstFactor;
import com.mojang.blaze3d.platform.GlStateManager.SrcFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import lombok.Generated;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.PostEffectPass;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.DefaultFramebufferSet;
import net.minecraft.client.render.OutlineVertexConsumerProvider;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumers;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.RenderLayer.MultiPhaseParameters;
import net.minecraft.client.render.RenderLayer.OutlineMode;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.Identifier;
import net.tidal.client.api.GenericFeature;
import net.tidal.client.impl.imixin.IGameRenderer;
import net.tidal.client.impl.imixin.IMultiPhase;
import net.tidal.client.impl.imixin.IMultiPhaseParameters;
import net.tidal.client.impl.imixin.IPostEffectProcessor;
import net.tidal.client.impl.imixin.ITextureBase;
import net.tidal.client.impl.module.render.ShadersModule;
import net.tidal.client.impl.render.shader.ShaderEffect;
import net.tidal.client.impl.render.shader.Uniform;

public class ShaderManager extends GenericFeature {
   private final OutlineVertexConsumerProvider vertexConsumerProvider;
   private final Framebuffer framebuffer;
   private final RenderPhase.Target target;
   private final Map<Identifier, RenderLayer> layerCache = new HashMap();
   private final ShadersModule shadersModule;

   public ShaderManager(ShadersModule shadersModule) {
      super("Shaders");
      this.shadersModule = shadersModule;
      this.vertexConsumerProvider = new OutlineVertexConsumerProvider(VertexConsumerProvider.immediate(new BufferAllocator(256)));
      this.framebuffer = new SimpleFramebuffer(mc.getWindow().getFramebufferWidth(), mc.getWindow().getFramebufferHeight(), true);
      this.framebuffer.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
      this.target = new RenderPhase.Target("shader_target", () -> {
         if (!shadersModule.getDepth()) {
            this.framebuffer.copyDepthFrom(mc.getFramebuffer());
         }

         this.framebuffer.beginWrite(false);
      }, () -> mc.getFramebuffer().beginWrite(false));
   }

   public void begin() {
      this.framebuffer.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
      this.framebuffer.clear();
      mc.getFramebuffer().beginWrite(false);
   }

   public void render(ShaderEffect shaderEffect) {
      Identifier id = Identifier.of("tidal", shaderEffect.getName());
      PostEffectProcessor shader = mc.getShaderLoader().loadPostEffect(id, DefaultFramebufferSet.MAIN_ONLY);
      ShaderProgram program = ((PostEffectPass)((IPostEffectProcessor)shader).getPasses().getFirst()).getProgram();
      program.addSamplerTexture("DiffuseSampler", this.framebuffer.getColorAttachment());

      for(Uniform<?> uniform : shaderEffect.getUniforms().values()) {
         uniform.applyUniform(program);
      }

      shader.render(this.framebuffer, ((IGameRenderer)mc.gameRenderer).getPool());
      mc.getFramebuffer().beginWrite(false);
      RenderSystem.enableBlend();
      RenderSystem.disableCull();
      RenderSystem.blendFuncSeparate(SrcFactor.SRC_ALPHA, DstFactor.ONE_MINUS_SRC_ALPHA, SrcFactor.ZERO, DstFactor.ONE);
      this.framebuffer.drawInternal(mc.getWindow().getFramebufferWidth(), mc.getWindow().getFramebufferHeight());
      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
      RenderSystem.enableCull();
   }

   public void draw() {
      this.vertexConsumerProvider.draw();
   }

   public void clearCache() {
      this.layerCache.clear();
   }

   public void resize(int width, int height) {
      if (this.framebuffer != null) {
         this.framebuffer.resize(width, height);
      }

   }

   public VertexConsumerProvider createVertexConsumer(VertexConsumerProvider parent, Color color) {
      return (layer) -> {
         VertexConsumer parentBuffer = parent.getBuffer(layer);
         if (layer instanceof RenderLayer.MultiPhase && ((IMultiPhaseParameters)((IMultiPhase)layer).hookGetPhases()).getOutlineMode() != OutlineMode.NONE) {
            this.vertexConsumerProvider.setColor(color.getRed(), color.getGreen(), color.getBlue(), 255);
            RenderPhase.TextureBase texture = ((IMultiPhaseParameters)((IMultiPhase)layer).hookGetPhases()).getTexture();
            RenderLayer outlineLayer = this.getOutlineLayer(texture);
            if (outlineLayer == null) {
               return parentBuffer;
            } else {
               VertexConsumer outlineBuffer = this.vertexConsumerProvider.getBuffer(outlineLayer);
               return outlineBuffer != null && outlineBuffer != parentBuffer ? VertexConsumers.union(outlineBuffer, parentBuffer) : parentBuffer;
            }
         } else {
            return parentBuffer;
         }
      };
   }

   private RenderLayer getOutlineLayer(RenderPhase.TextureBase texture) {
      Optional<Identifier> id = ((ITextureBase)texture).hookGetId();
      return (RenderLayer)id.map((identifier) -> (RenderLayer)this.layerCache.computeIfAbsent(identifier, (layer) -> {
            String var10000 = ((Identifier)id.get()).getPath();
            return RenderLayer.of("tidal_overlay_" + var10000, VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS, 1536, MultiPhaseParameters.builder().program(RenderPhase.OUTLINE_PROGRAM).texture(texture).cull(RenderPhase.DISABLE_CULLING).depthTest(this.shadersModule.getDepth() ? RenderPhase.ALWAYS_DEPTH_TEST : RenderPhase.LEQUAL_DEPTH_TEST).target(this.target).build(OutlineMode.IS_OUTLINE));
         })).orElse((Object)null);
   }

   @Generated
   public OutlineVertexConsumerProvider getVertexConsumerProvider() {
      return this.vertexConsumerProvider;
   }

   @Generated
   public Framebuffer getFramebuffer() {
      return this.framebuffer;
   }

   @Generated
   public RenderPhase.Target getTarget() {
      return this.target;
   }

   @Generated
   public Map<Identifier, RenderLayer> getLayerCache() {
      return this.layerCache;
   }

   @Generated
   public ShadersModule getShadersModule() {
      return this.shadersModule;
   }
}
