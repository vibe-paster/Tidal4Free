package net.tidal.client.impl.event.render;

import java.awt.Color;
import lombok.Generated;
import net.minecraft.client.render.BackgroundRenderer;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;
import org.joml.Vector4f;

public class SkyboxEvent extends Event {
   private Color color;

   public Vector4f getColorVec4() {
      return this.color == null ? new Vector4f(1.0F, 1.0F, 1.0F, 1.0F) : new Vector4f((float)this.color.getRed() / 255.0F, (float)this.color.getGreen() / 255.0F, (float)this.color.getBlue() / 255.0F, (float)this.color.getAlpha() / 255.0F);
   }

   @Generated
   public Color getColor() {
      return this.color;
   }

   @Generated
   public void setColor(Color color) {
      this.color = color;
   }

   @Cancelable
   public static class Fog extends Event {
      private final BackgroundRenderer.FogType type;
      private float viewDist;
      private float fogStart;
      private float fogEnd;

      @Generated
      public Fog(BackgroundRenderer.FogType type, float viewDist, float fogStart, float fogEnd) {
         this.type = type;
         this.viewDist = viewDist;
         this.fogStart = fogStart;
         this.fogEnd = fogEnd;
      }

      @Generated
      public BackgroundRenderer.FogType getType() {
         return this.type;
      }

      @Generated
      public float getViewDist() {
         return this.viewDist;
      }

      @Generated
      public float getFogStart() {
         return this.fogStart;
      }

      @Generated
      public float getFogEnd() {
         return this.fogEnd;
      }

      @Generated
      public void setViewDist(float viewDist) {
         this.viewDist = viewDist;
      }

      @Generated
      public void setFogStart(float fogStart) {
         this.fogStart = fogStart;
      }

      @Generated
      public void setFogEnd(float fogEnd) {
         this.fogEnd = fogEnd;
      }
   }

   @Cancelable
   public static class FogColor extends SkyboxEvent {
   }

   @Cancelable
   public static class SkyColor extends SkyboxEvent {
   }

   @Cancelable
   public static class CloudColor extends SkyboxEvent {
   }
}
