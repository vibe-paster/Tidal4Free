package net.tidal.client.impl.event.gui.hud;

import lombok.Generated;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.text.OrderedText;
import net.tidal.client.util.text.TextUtil;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

public class RenderChatEvent extends Event {
   @Cancelable
   public static class Background extends RenderChatEvent {
      private final DrawContext context;
      private final int x;
      private final int y;
      private final int width;
      private final int color;

      @Generated
      public Background(DrawContext context, int x, int y, int width, int color) {
         this.context = context;
         this.x = x;
         this.y = y;
         this.width = width;
         this.color = color;
      }

      @Generated
      public DrawContext getContext() {
         return this.context;
      }

      @Generated
      public int getX() {
         return this.x;
      }

      @Generated
      public int getY() {
         return this.y;
      }

      @Generated
      public int getWidth() {
         return this.width;
      }

      @Generated
      public int getColor() {
         return this.color;
      }
   }

   @Cancelable
   public static class Text extends Event {
      private final ChatHudLine.Visible chatLine;
      private final DrawContext context;
      private final OrderedText text;
      private final int x;
      private final int y;
      private final int color;
      private final int u;
      private int width;

      public String getString() {
         return TextUtil.parseString(this.text);
      }

      @Generated
      public Text(ChatHudLine.Visible chatLine, DrawContext context, OrderedText text, int x, int y, int color, int u) {
         this.chatLine = chatLine;
         this.context = context;
         this.text = text;
         this.x = x;
         this.y = y;
         this.color = color;
         this.u = u;
      }

      @Generated
      public ChatHudLine.Visible getChatLine() {
         return this.chatLine;
      }

      @Generated
      public DrawContext getContext() {
         return this.context;
      }

      @Generated
      public OrderedText getText() {
         return this.text;
      }

      @Generated
      public int getX() {
         return this.x;
      }

      @Generated
      public int getY() {
         return this.y;
      }

      @Generated
      public int getColor() {
         return this.color;
      }

      @Generated
      public int getU() {
         return this.u;
      }

      @Generated
      public int getWidth() {
         return this.width;
      }

      @Generated
      public void setWidth(int width) {
         this.width = width;
      }
   }
}
