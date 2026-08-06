package net.tidal.client.impl.event.render;

import lombok.Generated;
import net.minecraft.client.util.math.MatrixStack;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

public class RenderWorldEvent extends Event {
   private final MatrixStack matrixStack;
   private final float tickDelta;

   @Generated
   public RenderWorldEvent(MatrixStack matrixStack, float tickDelta) {
      this.matrixStack = matrixStack;
      this.tickDelta = tickDelta;
   }

   @Generated
   public MatrixStack getMatrixStack() {
      return this.matrixStack;
   }

   @Generated
   public float getTickDelta() {
      return this.tickDelta;
   }

   @Cancelable
   public static class Post extends RenderWorldEvent {
      public Post(MatrixStack matrixStack, float tickDelta) {
         super(matrixStack, tickDelta);
      }
   }

   public static class Resized extends Event {
      private final int width;
      private final int height;

      @Generated
      public Resized(int width, int height) {
         this.width = width;
         this.height = height;
      }

      @Generated
      public int getWidth() {
         return this.width;
      }

      @Generated
      public int getHeight() {
         return this.height;
      }
   }
}
