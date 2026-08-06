package net.tidal.client.impl.event.gui.hud;

import lombok.Generated;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.text.Text;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class ChatMessageEvent extends Event {
   private Text text;

   @Generated
   public ChatMessageEvent(Text text) {
      this.text = text;
   }

   @Generated
   public Text getText() {
      return this.text;
   }

   @Generated
   public void setText(Text text) {
      this.text = text;
   }

   public static class Visible extends Event {
      private final ChatHudLine.Visible chatLine;

      @Generated
      public Visible(ChatHudLine.Visible chatLine) {
         this.chatLine = chatLine;
      }

      @Generated
      public ChatHudLine.Visible getChatLine() {
         return this.chatLine;
      }
   }
}
