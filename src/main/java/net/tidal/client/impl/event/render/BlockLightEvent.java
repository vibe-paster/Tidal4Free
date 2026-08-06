package net.tidal.client.impl.event.render;

import lombok.Generated;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class BlockLightEvent extends Event {
   private int blockLight;

   @Generated
   public int getBlockLight() {
      return this.blockLight;
   }

   @Generated
   public void setBlockLight(int blockLight) {
      this.blockLight = blockLight;
   }
}
