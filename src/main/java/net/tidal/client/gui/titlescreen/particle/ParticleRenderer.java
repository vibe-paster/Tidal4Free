package net.tidal.client.gui.titlescreen.particle;

import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.tidal.client.impl.imixin.IDrawContext;

public class ParticleRenderer<T extends Particle> {
   private final RenderLayer layer;

   public ParticleRenderer(RenderLayer layer) {
      this.layer = layer;
   }

   public void render(DrawContext context, List<T> particles) {
      VertexConsumerProvider provider = ((IDrawContext)context).getVertexConsumerProvider();
      VertexConsumer consumer = provider.getBuffer(this.layer);

      for(T particle : particles) {
         if (!particle.isWindingUp()) {
            particle.render(consumer);
         }
      }

   }
}
