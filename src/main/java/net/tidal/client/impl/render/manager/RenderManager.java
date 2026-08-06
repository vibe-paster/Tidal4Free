package net.tidal.client.impl.render.manager;

import com.mojang.blaze3d.systems.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import lombok.Generated;
import net.minecraft.client.font.TextRenderer.TextLayerType;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.GenericFeature;
import net.tidal.client.api.font.FontManager;
import net.tidal.client.impl.event.render.RenderWorldEvent;
import net.tidal.client.impl.imixin.IDrawContext;
import net.tidal.client.impl.imixin.IWorldRenderer;
import net.tidal.client.impl.module.client.AnimationsModule;
import net.tidal.client.impl.module.client.FontModule;
import net.tidal.client.impl.render.Layers;
import net.tidal.client.impl.render.Mesh;
import net.tidal.client.impl.render.Programs;
import net.tidal.client.impl.render.shader.ShaderEffect;
import net.tidal.client.impl.render.shader.Uniform;
import net.tidal.eventbus.EventBus;
import net.tidal.eventbus.annotation.EventListener;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;

public class RenderManager extends GenericFeature {
   private final List<Mesh> meshQueue = new ArrayList(1024);
   private final List<BoxRender> quadQueue = new ObjectArrayList(512);
   private final List<BoxRender> lineQuadQueue = new ObjectArrayList(512);
   private final List<LineRender> lineQueue = new ObjectArrayList(1024);
   private final List<TextRender> textQueue = new ObjectArrayList(512);
   private double deltaTime;
   private final ShaderEffect guiFillEffect = new ShaderEffect("gui_fill");
   private static final long GUI_SHADER_START_MS = System.currentTimeMillis();
   private static final float[][] VANILLA_GLOW_OFFSETS = buildVanillaGlowOffsets();

   public RenderManager() {
      super("Custom Rendering");
      EventBus.INSTANCE.subscribe(this);
   }

   @EventListener(
      priority = Integer.MIN_VALUE
   )
   public void onRenderWorld(RenderWorldEvent.Post event) {
      this.flushQuadsBuffer();
      this.flushLinesQuadBuffer();
      this.flushLinesBuffer(event.getMatrixStack());
      this.flushTextBuffer();
      this.flushMeshes();
      this.quadQueue.clear();
      this.lineQuadQueue.clear();
      this.lineQueue.clear();
      this.meshQueue.clear();
      this.textQueue.clear();
   }

   public void renderBox(MatrixStack matrixStack, BlockPos blockPos, int color) {
      this.renderBox(matrixStack, new Box(blockPos), color);
   }

   public void renderBox(MatrixStack matrixStack, Box box, int color) {
      if (this.isVisible(box)) {
         this.queueQuad(matrixStack, box, color, false);
      }

   }

   public void renderBoundingBox(MatrixStack matrixStack, BlockPos pos, int color) {
      this.renderBoundingBox(matrixStack, new Box(pos), color);
   }

   public void renderBoundingBox(MatrixStack matrixStack, Box box, int color) {
      if (this.isVisible(box)) {
         this.queueLineQuad(matrixStack, box, color, false);
      }

   }

   public void renderLine(MatrixStack matrices, Vec3d start, Vec3d end, int color) {
      double minX = Math.min(start.x, end.x);
      double minY = Math.min(start.y, end.y);
      double minZ = Math.min(start.z, end.z);
      double maxX = Math.max(start.x, end.x);
      double maxY = Math.max(start.y, end.y);
      double maxZ = Math.max(start.z, end.z);
      Box bounds = new Box(minX, minY, minZ, maxX, maxY, maxZ);
      if (this.isVisible(bounds)) {
         this.queueLine(matrices, start, end, color, false);
      }

   }

   public void renderNametag(MatrixStack matrixStack, Vec3d pos, float scale, String text, int color) {
      if (this.isVisible(Box.from(pos))) {
         this.queueText(matrixStack, pos, text, scale, color, false);
      }

   }

   public void queueMesh(Mesh mesh) {
      this.meshQueue.add(mesh);
   }

   private void queueQuad(MatrixStack matrices, Box box, int color, boolean depth) {
      Matrix4f m = new Matrix4f(matrices.peek().getPositionMatrix());
      this.quadQueue.add(new BoxRender(m, color, depth, box));
   }

   private void queueLineQuad(MatrixStack matrices, Box box, int color, boolean depth) {
      Matrix4f m = new Matrix4f(matrices.peek().getPositionMatrix());
      this.lineQuadQueue.add(new BoxRender(m, color, depth, box));
   }

   private void queueLine(MatrixStack matrices, Vec3d start, Vec3d end, int color, boolean depth) {
      Matrix4f m = new Matrix4f(matrices.peek().getPositionMatrix());
      this.lineQueue.add(new LineRender(m, color, depth, start, end));
   }

   private void queueLinePoint(MatrixStack matrices, Vec3d point, int color, boolean depth) {
      Matrix4f m = new Matrix4f(matrices.peek().getPositionMatrix());
      this.lineQueue.add(new LineRender(m, color, depth, point, (Vec3d)null));
   }

   private void queueText(MatrixStack matrices, Vec3d start, String text, float scale, int color, boolean depth) {
      this.textQueue.add(new TextRender(matrices, color, depth, start, scale, text));
   }

   public void renderBox(Consumer<BufferBuilder> buffer) {
      this.startRender();
      RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
      BufferBuilder builder = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);
      buffer.accept(builder);
      BuiltBuffer built = builder.endNullable();
      if (built != null) {
         BufferRenderer.drawWithGlobalProgram(built);
      }

      this.endRender();
   }

   public void renderBoundingBox(Consumer<BufferBuilder> buffer) {
      this.startLineRender();
      RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
      BufferBuilder builder = Tessellator.getInstance().begin(DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
      buffer.accept(builder);
      BuiltBuffer built = builder.endNullable();
      if (built != null) {
         BufferRenderer.drawWithGlobalProgram(built);
      }

      this.endLineRender();
   }

   private void flushMeshes() {
      if (!this.meshQueue.isEmpty()) {
         for(Mesh mesh : this.meshQueue) {
            mesh.flushVertices(mc.getBufferBuilders().getEntityVertexConsumers());
         }

      }
   }

   private void flushQuadsBuffer() {
      if (!this.quadQueue.isEmpty()) {
         this.startRender();
         RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
         BufferBuilder buffer = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);
         Vec3d camera = mc.getEntityRenderDispatcher().camera.getPos();

         for(BoxRender batchedRender : this.quadQueue) {
            float minX = (float)(batchedRender.box.minX - camera.x);
            float minY = (float)(batchedRender.box.minY - camera.y);
            float minZ = (float)(batchedRender.box.minZ - camera.z);
            float maxX = (float)(batchedRender.box.maxX - camera.x);
            float maxY = (float)(batchedRender.box.maxY - camera.y);
            float maxZ = (float)(batchedRender.box.maxZ - camera.z);
            buffer.method_22918(batchedRender.matrix, minX, minY, minZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, maxX, minY, minZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, maxX, minY, maxZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, minX, minY, maxZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, minX, maxY, minZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, minX, maxY, maxZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, maxX, maxY, maxZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, maxX, maxY, minZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, minX, minY, minZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, minX, maxY, minZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, maxX, maxY, minZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, maxX, minY, minZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, maxX, minY, minZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, maxX, maxY, minZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, maxX, maxY, maxZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, maxX, minY, maxZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, minX, minY, maxZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, maxX, minY, maxZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, maxX, maxY, maxZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, minX, maxY, maxZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, minX, minY, minZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, minX, minY, maxZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, minX, maxY, maxZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, minX, maxY, minZ).color(batchedRender.color);
         }

         BufferRenderer.drawWithGlobalProgram(buffer.end());
         this.endRender();
      }
   }

   private void flushLinesQuadBuffer() {
      if (!this.lineQuadQueue.isEmpty()) {
         this.startLineRender();
         RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
         BufferBuilder buffer = Tessellator.getInstance().begin(DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
         Vec3d camera = mc.getEntityRenderDispatcher().camera.getPos();

         for(BoxRender batchedRender : this.lineQuadQueue) {
            float minX = (float)(batchedRender.box.minX - camera.x);
            float minY = (float)(batchedRender.box.minY - camera.y);
            float minZ = (float)(batchedRender.box.minZ - camera.z);
            float maxX = (float)(batchedRender.box.maxX - camera.x);
            float maxY = (float)(batchedRender.box.maxY - camera.y);
            float maxZ = (float)(batchedRender.box.maxZ - camera.z);
            buffer.method_22918(batchedRender.matrix, minX, minY, minZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, minX, minY, maxZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, minX, minY, maxZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, maxX, minY, maxZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, maxX, minY, maxZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, maxX, minY, minZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, maxX, minY, minZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, minX, minY, minZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, minX, maxY, minZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, minX, maxY, maxZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, minX, maxY, maxZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, maxX, maxY, maxZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, maxX, maxY, maxZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, maxX, maxY, minZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, maxX, maxY, minZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, minX, maxY, minZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, minX, minY, minZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, minX, maxY, minZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, maxX, minY, minZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, maxX, maxY, minZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, maxX, minY, maxZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, maxX, maxY, maxZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, minX, minY, maxZ).color(batchedRender.color);
            buffer.method_22918(batchedRender.matrix, minX, maxY, maxZ).color(batchedRender.color);
         }

         BufferRenderer.drawWithGlobalProgram(buffer.end());
         this.endLineRender();
      }
   }

   private void flushLinesBuffer(MatrixStack matrices) {
      if (!this.lineQueue.isEmpty()) {
         this.startLineRender();
         RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
         RenderSystem.backupProjectionMatrix();
         BufferBuilder buffer = Tessellator.getInstance().begin(DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
         Camera camera = mc.getEntityRenderDispatcher().camera;
         float cx = (float)camera.getPos().x;
         float cy = (float)camera.getPos().y;
         float cz = (float)camera.getPos().z;
         MatrixStack matrixStack = new MatrixStack();
         float h = (float)(Integer)mc.options.getFov().getValue();
         Matrix4f matrix4f = mc.gameRenderer.getBasicProjectionMatrix(h);
         matrix4f.mul(matrixStack.peek().getPositionMatrix());

         for(int i = 0; i < this.lineQueue.size(); ++i) {
            RenderSystem.setProjectionMatrix(matrix4f, ProjectionType.PERSPECTIVE);
            LineRender batchedRender = (LineRender)this.lineQueue.get(i);
            float x1 = (float)batchedRender.start.x - cx;
            float y1 = (float)batchedRender.start.y - cy;
            float z1 = (float)batchedRender.start.z - cz;
            float x2;
            float y2;
            float z2;
            if (batchedRender.end != null) {
               x2 = (float)batchedRender.end.x - cx;
               y2 = (float)batchedRender.end.y - cy;
               z2 = (float)batchedRender.end.z - cz;
            } else if (i > 0) {
               LineRender prevRender = (LineRender)this.lineQueue.get(i - 1);
               x2 = (float)prevRender.end.x - cx;
               y2 = (float)prevRender.end.y - cy;
               z2 = (float)prevRender.end.z - cz;
            } else {
               x2 = cx;
               y2 = cy;
               z2 = cz;
            }

            float k = x2 - x1;
            float l = y2 - y1;
            float m = z2 - z1;
            float n = MathHelper.sqrt(k * k + l * l + m * m);
            k /= n;
            l /= n;
            m /= n;
            Matrix3f normal = matrices.peek().getNormalMatrix();
            Matrix4f positionMatrix = matrices.peek().getPositionMatrix();
            Vector3f vector3f = normal.transform(k, l, m, new Vector3f()).normalize();
            Vector4f vector4f = positionMatrix.transform(new Vector4f(x1, y1, z1, 1.0F));
            buffer.method_22912(vector4f.x, vector4f.y, vector4f.z).normal(vector3f.x, vector3f.y, vector3f.z).color(batchedRender.color);
            if (batchedRender.end != null) {
               Vector4f vector4f2 = positionMatrix.transform(new Vector4f(x2, y2, z2, 1.0F));
               buffer.method_22912(vector4f2.x, vector4f2.y, vector4f2.z).normal(vector3f.x, vector3f.y, vector3f.z).color(batchedRender.color);
            }
         }

         BufferRenderer.drawWithGlobalProgram(buffer.end());
         RenderSystem.restoreProjectionMatrix();
         this.endLineRender();
      }
   }

   private void flushTextBuffer() {
      if (!this.textQueue.isEmpty()) {
         EntityRenderDispatcher entityRenderer = mc.getEntityRenderDispatcher();
         Camera camera = entityRenderer.camera;
         RenderSystem.disableDepthTest();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.enablePolygonOffset();
         RenderSystem.polygonOffset(1.0F, -3.25E7F);

         for(TextRender render : this.textQueue) {
            float distance = (float)Math.sqrt(camera.getPos().squaredDistanceTo(render.pos));
            float scaling = 0.0018F + render.scale * distance;
            if ((double)distance <= (double)8.0F) {
               scaling = 0.0245F;
            }

            Vec3d pos = render.pos.subtract(camera.getPos());
            MatrixStack matrixStack = render.matrixStack;
            matrixStack.push();
            matrixStack.translate(pos);
            matrixStack.multiply(entityRenderer.getRotation());
            matrixStack.scale(scaling, -scaling, scaling);
            float hwidth = this.getTextWidth(render.text) / 2.0F;
            this.drawText(matrixStack, render.text, (float)((int)(-hwidth)), 0.0F, render.color);
            matrixStack.pop();
         }

         RenderSystem.disablePolygonOffset();
         RenderSystem.polygonOffset(1.0F, 3.25E7F);
         RenderSystem.disableBlend();
         RenderSystem.enableDepthTest();
      }
   }

   public void drawRect(MatrixStack matrixStack, float x, float y, float width, float height, int color) {
      float x2 = x + width;
      float y2 = y + height;
      if (x < x2) {
         float i = x;
         x = x2;
         x2 = i;
      }

      if (y < y2) {
         float i = y;
         y = y2;
         y2 = i;
      }

      RenderSystem.enableBlend();
      RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
      BufferBuilder bufferBuilder = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);
      Matrix4f matrix4f = matrixStack.peek().getPositionMatrix();
      bufferBuilder.method_22918(matrix4f, x, y, 0.0F).color(color);
      bufferBuilder.method_22918(matrix4f, x, y2, 0.0F).color(color);
      bufferBuilder.method_22918(matrix4f, x2, y2, 0.0F).color(color);
      bufferBuilder.method_22918(matrix4f, x2, y, 0.0F).color(color);
      BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
      RenderSystem.disableBlend();
   }

   public void drawRect(DrawContext context, float x, float y, float width, float height, int color) {
      float x2 = x + width;
      float y2 = y + height;
      if (x < x2) {
         float i = x;
         x = x2;
         x2 = i;
      }

      if (y < y2) {
         float i = y;
         y = y2;
         y2 = i;
      }

      Matrix4f matrix4f = context.getMatrices().peek().getPositionMatrix();
      VertexConsumer vc = ((IDrawContext)context).getVertexConsumerProvider().getBuffer(RenderLayer.getGui());
      vc.vertex(matrix4f, x, y, 0.0F).color(color);
      vc.vertex(matrix4f, x, y2, 0.0F).color(color);
      vc.vertex(matrix4f, x2, y2, 0.0F).color(color);
      vc.vertex(matrix4f, x2, y, 0.0F).color(color);
   }

   public void drawShaderRect(DrawContext context, float x, float y, float width, float height, int color) {
      float x2 = x + width;
      float y2 = y + height;
      if (x < x2) {
         float i = x;
         x = x2;
         x2 = i;
      }

      if (y < y2) {
         float i = y;
         y = y2;
         y2 = i;
      }

      ShaderProgram program = mc.getShaderLoader().getOrCreateProgram(Programs.GUI_FILL_KEY);
      if (program != null) {
         this.applyGuiFillUniforms(program);
      }

      Matrix4f matrix4f = context.getMatrices().peek().getPositionMatrix();
      VertexConsumer vc = ((IDrawContext)context).getVertexConsumerProvider().getBuffer(Layers.GUI_FILL);
      vc.vertex(matrix4f, x, y, 0.0F).color(color);
      vc.vertex(matrix4f, x, y2, 0.0F).color(color);
      vc.vertex(matrix4f, x2, y2, 0.0F).color(color);
      vc.vertex(matrix4f, x2, y, 0.0F).color(color);
   }

   private void applyGuiFillUniforms(ShaderProgram program) {
      AnimationsModule animations = AnimationsModule.INSTANCE;
      this.guiFillEffect.addFltUniform("u_ShaderTime", (float)(System.currentTimeMillis() - GUI_SHADER_START_MS));
      this.guiFillEffect.addVec2Uniform("u_Resolution", (float)mc.getWindow().getFramebufferWidth(), (float)mc.getWindow().getFramebufferHeight());
      this.guiFillEffect.addIntUniform("u_FillMode", ((AnimationsModule.GuiFill)animations.getGuiFillMode().getValue()).ordinal());
      this.guiFillEffect.addFltUniform("u_FillAlpha", (Float)animations.getGuiFillAlpha().getValue());
      this.guiFillEffect.addFltUniform("u_GradientFactor", (Float)animations.getGuiGradientFactor().getValue() * 16.0F);
      Color gradientColor = (Color)animations.getGuiGradientColor().getValue();
      this.guiFillEffect.addVec4Uniform("u_GradientColor", (float)gradientColor.getRed() / 255.0F, (float)gradientColor.getGreen() / 255.0F, (float)gradientColor.getBlue() / 255.0F, (float)gradientColor.getAlpha() / 255.0F);
      this.guiFillEffect.addFltUniform("u_FlowSpeed", (float)(Integer)animations.getGuiFlowSpeed().getValue());
      this.guiFillEffect.addFltUniform("u_FlowFactor", (Float)animations.getGuiFlowFactor().getValue());
      this.guiFillEffect.addFltUniform("u_LiquidIntensity", (float)(Integer)animations.getGuiLiquidSpeed().getValue());
      this.guiFillEffect.addFltUniform("u_LiquidFactor", (Float)animations.getGuiLiquidFactor().getValue());

      for(Uniform<?> uniform : this.guiFillEffect.getUniforms().values()) {
         uniform.applyUniform(program);
      }

   }

   public void drawOutline(DrawContext context, float x, float y, float width, float height, float thickness, int color) {
      float t2 = thickness * 2.0F;
      this.drawRect(context, x - thickness, y - thickness, width + t2, thickness, color);
      this.drawRect(context, x - thickness, y, thickness, height, color);
      this.drawRect(context, x + width, y, thickness, height, color);
      this.drawRect(context, x - thickness, y + height, width + t2, thickness, color);
   }

   public void drawText(MatrixStack matrices, String text, float x, float y, int color) {
      if (!text.isEmpty()) {
         if (FontModule.INSTANCE.isEnabled() && !FontModule.INSTANCE.isUsingVanillaFont()) {
            FontManager.FONT_RENDERER.drawStringWithShadow(matrices, text, (double)x, (double)y, color);
         } else {
            mc.textRenderer.draw(text, x, y, color, true, matrices.peek().getPositionMatrix(), mc.getBufferBuilders().getEntityVertexConsumers(), TextLayerType.SEE_THROUGH, 0, 15728880);
            mc.getBufferBuilders().getEntityVertexConsumers().draw();
         }
      }
   }

   public float getTextWidth(String text) {
      if (text.isEmpty()) {
         return 0.0F;
      } else {
         return FontModule.INSTANCE.isEnabled() && !FontModule.INSTANCE.isUsingVanillaFont() ? (float)FontManager.FONT_RENDERER.getStringWidth(text) : (float)mc.textRenderer.getWidth(text);
      }
   }

   public void drawGlowText(MatrixStack matrices, String text, float x, float y, int color, float glowRadius, float glowIntensity) {
      if (!text.isEmpty()) {
         if (FontModule.INSTANCE.isEnabled()) {
            if (!FontModule.INSTANCE.isUsingVanillaFont()) {
               FontManager.FONT_RENDERER.drawGlowStringWithShadow(matrices, text, (double)x, (double)y, color, glowRadius, glowIntensity);
               return;
            }

            this.drawVanillaGlowHalo(matrices, text, x, y, color, glowRadius, glowIntensity);
         }

         this.drawText(matrices, text, x, y, color);
      }
   }

   private static float[][] buildVanillaGlowOffsets() {
      List<float[]> offsets = new ArrayList();
      int rings = 4;

      for(int i = 1; i <= rings; ++i) {
         float radius = (float)i / (float)rings;
         float weight = 0.32F * (float)Math.exp((double)(-(radius * radius) / 0.35F));
         int points = 4 + i * 2;

         for(int p = 0; p < points; ++p) {
            double angle = (Math.PI * 2D) * (double)p / (double)points;
            offsets.add(new float[]{(float)Math.cos(angle) * radius, (float)Math.sin(angle) * radius, weight});
         }
      }

      return (float[][])offsets.toArray(new float[0][]);
   }

   private void drawVanillaGlowHalo(MatrixStack matrices, String text, float x, float y, int color, float glowRadius, float glowIntensity) {
      if (!(glowRadius <= 0.0F) && !(glowIntensity <= 0.0F)) {
         float baseAlpha = (float)(color >>> 24 & 255) / 255.0F;
         int rgb = color & 16777215;
         VertexConsumerProvider.Immediate provider = mc.getBufferBuilders().getEntityVertexConsumers();
         Matrix4f matrix = matrices.peek().getPositionMatrix();

         for(float[] sample : VANILLA_GLOW_OFFSETS) {
            float dx = sample[0] * glowRadius;
            float dy = sample[1] * glowRadius;
            float alpha = baseAlpha * glowIntensity * sample[2];
            int glowColor = (int)(MathHelper.clamp(alpha, 0.0F, 1.0F) * 255.0F) << 24 | rgb;
            mc.textRenderer.draw(text, x + dx, y + dy, glowColor, false, matrix, provider, TextLayerType.SEE_THROUGH, 0, 15728880);
         }

         provider.draw();
      }
   }

   private void startRender() {
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(770, 771, 1, 0);
      RenderSystem.disableDepthTest();
   }

   private void endRender() {
      RenderSystem.disableBlend();
      RenderSystem.enableDepthTest();
   }

   private void startLineRender() {
      this.startRender();
      GL11.glEnable(2848);
      GL11.glHint(3154, 4354);
   }

   private void endLineRender() {
      GL11.glDisable(2848);
      this.endRender();
   }

   public boolean isVisible(Box box) {
      return ((IWorldRenderer)mc.worldRenderer).getFrustum().isVisible(box);
   }

   @Generated
   public List<Mesh> getMeshQueue() {
      return this.meshQueue;
   }

   @Generated
   public List<BoxRender> getQuadQueue() {
      return this.quadQueue;
   }

   @Generated
   public List<BoxRender> getLineQuadQueue() {
      return this.lineQuadQueue;
   }

   @Generated
   public List<LineRender> getLineQueue() {
      return this.lineQueue;
   }

   @Generated
   public List<TextRender> getTextQueue() {
      return this.textQueue;
   }

   @Generated
   public double getDeltaTime() {
      return this.deltaTime;
   }

   @Generated
   public ShaderEffect getGuiFillEffect() {
      return this.guiFillEffect;
   }

   @Generated
   public void setDeltaTime(double deltaTime) {
      this.deltaTime = deltaTime;
   }

   private class BatchedRender {
      public final Matrix4f matrix;
      public final int color;
      public final boolean depth;

      @Generated
      public BatchedRender(final Matrix4f matrix, final int color, final boolean depth) {
         this.matrix = matrix;
         this.color = color;
         this.depth = depth;
      }
   }

   private class BoxRender extends BatchedRender {
      public final Box box;

      public BoxRender(Matrix4f matrix, int color, boolean depth, Box box) {
         super(matrix, color, depth);
         this.box = box;
      }
   }

   private class LineRender extends BatchedRender {
      public final Vec3d start;
      public final Vec3d end;

      public LineRender(Matrix4f matrix, int color, boolean depth, @Nullable Vec3d start, Vec3d end) {
         super(matrix, color, depth);
         this.start = start;
         this.end = end;
      }
   }

   private class TextRender extends BatchedRender {
      private final MatrixStack matrixStack;
      private final Vec3d pos;
      private final float scale;
      private final String text;

      public TextRender(MatrixStack matrixStack, int color, boolean depth, Vec3d pos, float scale, String text) {
         super(new Matrix4f(matrixStack.peek().getPositionMatrix()), color, depth);
         this.matrixStack = matrixStack;
         this.pos = pos;
         this.scale = scale;
         this.text = text;
      }
   }
}
