package net.tidal.client.impl.event.gui.hud;

import lombok.Generated;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class RenderTabEvent extends Event {
   private boolean pressed;

   @Generated
   public boolean isPressed() {
      return this.pressed;
   }

   @Generated
   public void setPressed(boolean pressed) {
      this.pressed = pressed;
   }
}
