package net.tidal.client.impl.event.render.item;

import lombok.Generated;
import net.minecraft.client.render.VertexConsumerProvider;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class RenderHandEvent extends Event {
   private VertexConsumerProvider vertexConsumerProvider;

   @Generated
   public RenderHandEvent(VertexConsumerProvider vertexConsumerProvider) {
      this.vertexConsumerProvider = vertexConsumerProvider;
   }

   @Generated
   public VertexConsumerProvider getVertexConsumerProvider() {
      return this.vertexConsumerProvider;
   }

   @Generated
   public void setVertexConsumerProvider(VertexConsumerProvider vertexConsumerProvider) {
      this.vertexConsumerProvider = vertexConsumerProvider;
   }

   public static class Post extends Event {
   }
}
