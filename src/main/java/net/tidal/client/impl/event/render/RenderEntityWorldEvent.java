package net.tidal.client.impl.event.render;

import lombok.Generated;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.entity.Entity;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class RenderEntityWorldEvent extends Event {
   private final Entity entity;
   private VertexConsumerProvider vertexConsumerProvider;

   public RenderEntityWorldEvent(Entity entity, VertexConsumerProvider vertexConsumerProvider) {
      this.entity = entity;
      this.vertexConsumerProvider = vertexConsumerProvider;
   }

   @Generated
   public Entity getEntity() {
      return this.entity;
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
      private final float tickDelta;

      @Generated
      public Post(float tickDelta) {
         this.tickDelta = tickDelta;
      }

      @Generated
      public float getTickDelta() {
         return this.tickDelta;
      }
   }
}
