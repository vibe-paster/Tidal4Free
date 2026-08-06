package net.tidal.client.impl.event.particle;

import java.awt.Color;
import lombok.Generated;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class TotemParticleEvent extends Event {
   private Color color;

   @Generated
   public Color getColor() {
      return this.color;
   }

   @Generated
   public void setColor(Color color) {
      this.color = color;
   }
}
