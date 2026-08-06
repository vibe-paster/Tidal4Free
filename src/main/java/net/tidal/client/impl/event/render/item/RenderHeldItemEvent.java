package net.tidal.client.impl.event.render.item;

import lombok.Generated;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Hand;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

public class RenderHeldItemEvent extends Event {
   @Cancelable
   public static class Pre extends RenderHeldItemEvent {
   }

   @Cancelable
   public static class EquipProgress extends RenderHeldItemEvent {
      private final Hand hand;
      private float height;

      @Generated
      public EquipProgress(Hand hand, float height) {
         this.hand = hand;
         this.height = height;
      }

      @Generated
      public void setHeight(float height) {
         this.height = height;
      }

      @Generated
      public Hand getHand() {
         return this.hand;
      }

      @Generated
      public float getHeight() {
         return this.height;
      }
   }

   @Cancelable
   public static class HandSwing extends RenderHeldItemEvent {
      private final Hand hand;
      private float swingProgress;

      @Generated
      public HandSwing(Hand hand, float swingProgress) {
         this.hand = hand;
         this.swingProgress = swingProgress;
      }

      @Generated
      public void setSwingProgress(float swingProgress) {
         this.swingProgress = swingProgress;
      }

      @Generated
      public Hand getHand() {
         return this.hand;
      }

      @Generated
      public float getSwingProgress() {
         return this.swingProgress;
      }
   }

   public static class Scaling extends RenderHeldItemEvent {
      private final MatrixStack matrixStack;

      @Generated
      public Scaling(MatrixStack matrixStack) {
         this.matrixStack = matrixStack;
      }

      @Generated
      public MatrixStack getMatrixStack() {
         return this.matrixStack;
      }
   }

   public static class Translation extends RenderHeldItemEvent {
      private final MatrixStack matrixStack;

      @Generated
      public Translation(MatrixStack matrixStack) {
         this.matrixStack = matrixStack;
      }

      @Generated
      public MatrixStack getMatrixStack() {
         return this.matrixStack;
      }
   }

   public static class Size extends RenderHeldItemEvent {
      private final MatrixStack matrixStack;

      @Generated
      public Size(MatrixStack matrixStack) {
         this.matrixStack = matrixStack;
      }

      @Generated
      public MatrixStack getMatrixStack() {
         return this.matrixStack;
      }
   }

   @Cancelable
   public static class Eating extends RenderHeldItemEvent {
      private float factorY;
      private int duration;

      @Generated
      public float getFactorY() {
         return this.factorY;
      }

      @Generated
      public int getDuration() {
         return this.duration;
      }

      @Generated
      public void setFactorY(float factorY) {
         this.factorY = factorY;
      }

      @Generated
      public void setDuration(int duration) {
         this.duration = duration;
      }
   }
}
