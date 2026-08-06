package net.tidal.client.impl.event.render;

import lombok.Generated;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class GlyphShadowEvent extends Event {
   private float shadowOffset;

   @Generated
   public float getShadowOffset() {
      return this.shadowOffset;
   }

   @Generated
   public void setShadowOffset(float shadowOffset) {
      this.shadowOffset = shadowOffset;
   }
}
