package net.tidal.client.impl.event.render;

import lombok.Generated;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

public class EntityLightEvent extends Event {
   private int light;

   @Generated
   public int getLight() {
      return this.light;
   }

   @Generated
   public void setLight(int light) {
      this.light = light;
   }

   @Cancelable
   public static class Block extends EntityLightEvent {
   }

   @Cancelable
   public static class Skylight extends EntityLightEvent {
   }
}
