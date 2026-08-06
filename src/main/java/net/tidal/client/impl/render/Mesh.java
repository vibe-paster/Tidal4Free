package net.tidal.client.impl.render;

import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

public class Mesh {
   private final RenderLayer layer;
   private final MatrixStack matrices;
   private List<Vertex> vertices;

   public Mesh(RenderLayer renderLayer) {
      this(renderLayer, (MatrixStack)null);
   }

   public Mesh(RenderLayer renderLayer, MatrixStack matrices) {
      this(renderLayer, matrices, new ArrayList());
   }

   public Mesh(RenderLayer renderLayer, MatrixStack matrices, List<Vertex> vertices) {
      this.layer = renderLayer;
      this.matrices = matrices;
      this.vertices = vertices;
   }

   public void flushVertices(VertexConsumerProvider.Immediate provider) {
      Matrix4f matrix = this.matrices.peek().getPositionMatrix();
      VertexConsumer consumer = provider.getBuffer(this.layer);

      for(Vertex vertex : this.vertices) {
         consumer.vertex(matrix, vertex.getX(), vertex.getY(), vertex.getZ()).color(vertex.getColor());
      }

   }

   public BuiltBuffer getBuiltBuffer() {
      Matrix4f matrix = this.matrices.peek().getPositionMatrix();
      BufferBuilder builder = Tessellator.getInstance().begin(this.layer.getDrawMode(), this.layer.getVertexFormat());

      for(Vertex vertex : this.vertices) {
         builder.method_22918(matrix, vertex.getX(), vertex.getY(), vertex.getZ()).color(vertex.getColor());
      }

      return builder.end();
   }

   public void vertex(double x, double y, double z, int color) {
      this.vertices.add(new Vertex((float)x, (float)y, (float)z, color));
   }

   public void vertex(float x, float y, float z, int color) {
      this.vertices.add(new Vertex(x, y, z, color));
   }

   @Generated
   public RenderLayer getLayer() {
      return this.layer;
   }

   @Generated
   public MatrixStack getMatrices() {
      return this.matrices;
   }

   @Generated
   public List<Vertex> getVertices() {
      return this.vertices;
   }

   @Generated
   public void setVertices(List<Vertex> vertices) {
      this.vertices = vertices;
   }
}
