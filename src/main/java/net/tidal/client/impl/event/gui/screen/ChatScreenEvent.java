package net.tidal.client.impl.event.gui.screen;

import lombok.Generated;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

public class ChatScreenEvent extends Event {
   @Cancelable
   public static class SendMessage extends ChatScreenEvent {
      private final String chatText;

      @Generated
      public SendMessage(String chatText) {
         this.chatText = chatText;
      }

      @Generated
      public String getChatText() {
         return this.chatText;
      }
   }
}
