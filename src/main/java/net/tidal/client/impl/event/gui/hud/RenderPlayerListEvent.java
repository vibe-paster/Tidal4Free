package net.tidal.client.impl.event.gui.hud;

import java.util.List;
import lombok.Generated;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

public class RenderPlayerListEvent extends Event {
   private final DrawContext context;

   @Generated
   public RenderPlayerListEvent(DrawContext context) {
      this.context = context;
   }

   @Generated
   public DrawContext getContext() {
      return this.context;
   }

   public static class Pre extends RenderPlayerListEvent {
      private final int x1;
      private final int y1;
      private final int x2;
      private final int y2;

      public Pre(DrawContext context, int x1, int y1, int x2, int y2) {
         super(context);
         this.x1 = x1;
         this.y1 = y1;
         this.x2 = x2;
         this.y2 = y2;
      }

      @Generated
      public int getX1() {
         return this.x1;
      }

      @Generated
      public int getY1() {
         return this.y1;
      }

      @Generated
      public int getX2() {
         return this.x2;
      }

      @Generated
      public int getY2() {
         return this.y2;
      }
   }

   public static class Post extends RenderPlayerListEvent {
      public Post(DrawContext context) {
         super(context);
      }
   }

   @Cancelable
   public static class DrawText extends Event {
      private final Text text;
      private int color;

      @Generated
      public DrawText(Text text) {
         this.text = text;
      }

      @Generated
      public Text getText() {
         return this.text;
      }

      @Generated
      public int getColor() {
         return this.color;
      }

      @Generated
      public void setColor(int color) {
         this.color = color;
      }
   }

   @Cancelable
   public static class Collect extends Event {
      private List<PlayerListEntry> players;

      @Generated
      public List<PlayerListEntry> getPlayers() {
         return this.players;
      }

      @Generated
      public void setPlayers(List<PlayerListEntry> players) {
         this.players = players;
      }
   }
}
