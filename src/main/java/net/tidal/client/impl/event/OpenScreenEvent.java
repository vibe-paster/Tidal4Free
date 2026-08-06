package net.tidal.client.impl.event;

import lombok.Generated;
import net.minecraft.client.gui.screen.Screen;
import net.tidal.eventbus.Event;

public class OpenScreenEvent extends Event {
   private final Screen screen;

   @Generated
   public OpenScreenEvent(Screen screen) {
      this.screen = screen;
   }

   @Generated
   public Screen getScreen() {
      return this.screen;
   }
}
