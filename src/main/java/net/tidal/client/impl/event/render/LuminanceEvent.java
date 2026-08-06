package net.tidal.client.impl.event.render;

import lombok.Generated;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class LuminanceEvent extends Event {
   private int luminance;

   @Generated
   public int getLuminance() {
      return this.luminance;
   }

   @Generated
   public void setLuminance(int luminance) {
      this.luminance = luminance;
   }
}
