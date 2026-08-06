package net.tidal.client.impl.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.model.Model;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.impl.imixin.IMultiPhase;
import net.tidal.client.impl.imixin.IMultiPhaseParameters;
import net.tidal.client.impl.module.render.ChamsModule;
import org.lwjgl.opengl.GL11;

public enum ChamsRenderer {
   NONE,
   CHAMS,
   LINE,
   BOTH;

   private static final MatrixStack matrices = new MatrixStack();
   public static boolean rendering = false;
   private static Vec3d position;
   private static float factor;

   public static void render(ChamsRenderer chams, Entity entity, float tickDelta, int fillColor, int lineColor) {
      render(chams, entity, tickDelta, fillColor, lineColor, 1.0F);
   }

   public static void render(ChamsRenderer chams, Entity entity, float tickDelta, int fillColor, int lineColor, float factor) {
      render(chams, entity, tickDelta, fillColor, lineColor, factor, Vec3d.ZERO, 1.0F, 0.0F);
   }

   public static void render(ChamsRenderer chams, Entity entity, float tickDelta, int fillColor, int lineColor, float factor, Vec3d extraOffset, float extraScale, float extraYawDegrees) {
      if (chams != NONE) {
         position = Interpolation.getRenderPosition(entity, tickDelta).add(extraOffset);
         ChamsRenderer.factor = factor;
         matrices.push();
         rendering = true;
         Vec3d camera = MinecraftClient.getInstance().gameRenderer.getCamera().getPos();
         matrices.translate(position.method_10216() - camera.method_10216(), position.method_10214() - camera.method_10214(), position.method_10215() - camera.method_10215());
         if (extraYawDegrees != 0.0F) {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(extraYawDegrees));
         }

         if (extraScale != 1.0F) {
            matrices.scale(extraScale, extraScale, extraScale);
         }

         EntityRenderer<Entity, EntityRenderState> renderer = MinecraftClient.getInstance().getEntityRenderDispatcher().getRenderer(entity);
         EntityRenderState renderState = renderer.getAndUpdateRenderState(entity, tickDelta);
         if (renderer instanceof LivingEntityRenderer) {
            LivingEntityRenderer<?, ?, ?> livingEntityRenderer = (LivingEntityRenderer)renderer;
            Model model = livingEntityRenderer.method_4038();
            if (model instanceof PlayerEntityModel) {
               PlayerEntityModel playerEntityModel = (PlayerEntityModel)model;
               boolean extraLayer = (Boolean)ChamsModule.getInstance().extraLayer.getValue();
               playerEntityModel.leftPants.visible = extraLayer;
               playerEntityModel.rightPants.visible = extraLayer;
               playerEntityModel.leftSleeve.visible = extraLayer;
               playerEntityModel.rightSleeve.visible = extraLayer;
               playerEntityModel.jacket.visible = extraLayer;
               playerEntityModel.field_3394.visible = extraLayer;
            }
         }

         if (chams == CHAMS || chams == BOTH) {
            renderPass(renderer, renderState, fillColor, 6914, ChamsModule.getInstance().isVividFillEnabled());
         }

         if (chams == LINE || chams == BOTH) {
            renderLinePass(renderer, renderState, lineColor);
         }

         rendering = false;
         matrices.pop();
      }
   }

   private static void renderPass(EntityRenderer<Entity, EntityRenderState> renderer, EntityRenderState renderState, int color, int polygonMode, boolean vivid) {
      BufferBuilder buffer = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);
      VertexConsumerProvider provider = (layer) -> {
         if (layer instanceof IMultiPhase phase) {
            if (((IMultiPhaseParameters)phase.hookGetPhases()).getTarget() == RenderPhase.ITEM_ENTITY_TARGET) {
               return ChamsRenderer.EmptyVertexConsumer.INSTANCE;
            }
         }

         return buffer;
      };
      RenderSystem.polygonMode(1032, polygonMode);
      if (polygonMode == 6913) {
         GL11.glEnable(2848);
         GL11.glHint(3154, 4354);
         GL11.glLineWidth(ChamsModule.getInstance().getLineWidth());
      }

      renderer.render(renderState, matrices, provider, 15);
      BuiltBuffer built = buffer.endNullable();
      if (built != null) {
         RenderSystem.depthFunc(ChamsModule.getInstance().isThroughWalls() ? 519 : 515);
         RenderSystem.enableBlend();
         if (vivid) {
            GL11.glBlendFunc(770, 32772);
         } else {
            RenderSystem.defaultBlendFunc();
         }

         int drawColor = ColorUtil.withTransparency(color, factor);
         float[] rgba = ColorUtil.getRGBValues(drawColor);
         RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
         RenderSystem.setShaderColor(rgba[0], rgba[1], rgba[2], rgba[3]);
         BufferRenderer.drawWithGlobalProgram(built);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         RenderSystem.defaultBlendFunc();
         RenderSystem.depthFunc(515);
      }

      RenderSystem.polygonMode(1032, 6914);
      if (polygonMode == 6913) {
         GL11.glLineWidth(1.0F);
         GL11.glDisable(2848);
      }

   }

   private static void renderLinePass(EntityRenderer<Entity, EntityRenderState> renderer, EntityRenderState renderState, int color) {
      BufferBuilder buffer = Tessellator.getInstance().begin(DrawMode.LINES, VertexFormats.LINES);
      LineExtractingVertexConsumer lineConsumer = new LineExtractingVertexConsumer(buffer);
      VertexConsumerProvider provider = (layer) -> {
         if (layer instanceof IMultiPhase phase) {
            if (((IMultiPhaseParameters)phase.hookGetPhases()).getTarget() == RenderPhase.ITEM_ENTITY_TARGET) {
               return ChamsRenderer.EmptyVertexConsumer.INSTANCE;
            }
         }

         return lineConsumer;
      };
      renderer.render(renderState, matrices, provider, 15);
      BuiltBuffer built = buffer.endNullable();
      if (built != null) {
         RenderSystem.depthFunc(ChamsModule.getInstance().isThroughWalls() ? 519 : 515);
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.lineWidth(ChamsModule.getInstance().getLineWidth());
         int drawColor = ColorUtil.withTransparency(color, factor);
         float[] rgba = ColorUtil.getRGBValues(drawColor);
         RenderSystem.setShader(ShaderProgramKeys.RENDERTYPE_LINES);
         RenderSystem.setShaderColor(rgba[0], rgba[1], rgba[2], rgba[3]);
         BufferRenderer.drawWithGlobalProgram(built);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         RenderSystem.lineWidth(1.0F);
         RenderSystem.defaultBlendFunc();
         RenderSystem.depthFunc(515);
      }

   }

   // $FF: synthetic method
   private static ChamsRenderer[] $values() {
      return new ChamsRenderer[]{NONE, CHAMS, LINE, BOTH};
   }

   private static class LineExtractingVertexConsumer implements VertexConsumer {
      private final BufferBuilder target;
      private final float[][] quad = new float[4][3];
      private int count;

      private LineExtractingVertexConsumer(BufferBuilder target) {
         this.target = target;
      }

      public VertexConsumer method_22912(float x, float y, float z) {
         int slot = this.count % 4;
         this.quad[slot][0] = x;
         this.quad[slot][1] = y;
         this.quad[slot][2] = z;
         ++this.count;
         if (this.count % 4 == 0) {
            for(int i = 0; i < 4; ++i) {
               this.emitEdge(this.quad[i], this.quad[(i + 1) % 4]);
            }
         }

         return this;
      }

      private void emitEdge(float[] a, float[] b) {
         float dx = b[0] - a[0];
         float dy = b[1] - a[1];
         float dz = b[2] - a[2];
         this.target.method_22912(a[0], a[1], a[2]).color(255, 255, 255, 255).normal(dx, dy, dz);
         this.target.method_22912(b[0], b[1], b[2]).color(255, 255, 255, 255).normal(dx, dy, dz);
      }

      public VertexConsumer method_1336(int red, int green, int blue, int alpha) {
         return this;
      }

      public VertexConsumer method_22913(float u, float v) {
         return this;
      }

      public VertexConsumer method_60796(int u, int v) {
         return this;
      }

      public VertexConsumer method_22921(int u, int v) {
         return this;
      }

      public VertexConsumer method_22914(float x, float y, float z) {
         return this;
      }
   }

   private static class EmptyVertexConsumer implements VertexConsumer {
      private static final EmptyVertexConsumer INSTANCE = new EmptyVertexConsumer();

      public VertexConsumer method_22912(float x, float y, float z) {
         return this;
      }

      public VertexConsumer method_1336(int red, int green, int blue, int alpha) {
         return this;
      }

      public VertexConsumer method_22913(float u, float v) {
         return this;
      }

      public VertexConsumer method_60796(int u, int v) {
         return this;
      }

      public VertexConsumer method_22921(int u, int v) {
         return this;
      }

      public VertexConsumer method_22914(float x, float y, float z) {
         return this;
      }
   }
}
