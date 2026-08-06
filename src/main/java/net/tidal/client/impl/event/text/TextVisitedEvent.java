package net.tidal.client.impl.event.text;

import lombok.Generated;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class TextVisitedEvent extends Event {
   private String text;

   @Generated
   public TextVisitedEvent(String text) {
      this.text = text;
   }

   @Generated
   public String getText() {
      return this.text;
   }

   @Generated
   public void setText(String text) {
      this.text = text;
   }
}
