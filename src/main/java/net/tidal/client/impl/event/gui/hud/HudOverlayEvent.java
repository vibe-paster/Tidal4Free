package net.tidal.client.impl.event.gui.hud;

import lombok.Generated;
import net.minecraft.client.gui.DrawContext;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

public class HudOverlayEvent extends Event {
   public static class Post extends HudOverlayEvent {
      private final DrawContext context;
      private final float tickDelta;

      @Generated
      public Post(DrawContext context, float tickDelta) {
         this.context = context;
         this.tickDelta = tickDelta;
      }

      @Generated
      public DrawContext getContext() {
         return this.context;
      }

      @Generated
      public float getTickDelta() {
         return this.tickDelta;
      }
   }

   @Cancelable
   public static class Potions extends HudOverlayEvent {
   }

   @Cancelable
   public static class ItemName extends HudOverlayEvent {
   }

   @Cancelable
   public static class Crosshair extends HudOverlayEvent {
      private final DrawContext context;

      @Generated
      public Crosshair(DrawContext context) {
         this.context = context;
      }

      @Generated
      public DrawContext getContext() {
         return this.context;
      }
   }
}
