package net.tidal.client.impl.event;

import lombok.Generated;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class MouseEvent extends Event {
   private final double cursorDeltaX;
   private final double cursorDeltaY;

   @Generated
   public MouseEvent(double cursorDeltaX, double cursorDeltaY) {
      this.cursorDeltaX = cursorDeltaX;
      this.cursorDeltaY = cursorDeltaY;
   }

   @Generated
   public double getCursorDeltaX() {
      return this.cursorDeltaX;
   }

   @Generated
   public double getCursorDeltaY() {
      return this.cursorDeltaY;
   }
}
