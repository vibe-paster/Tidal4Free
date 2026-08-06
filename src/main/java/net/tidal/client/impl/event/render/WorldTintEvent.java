package net.tidal.client.impl.event.render;

import java.awt.Color;
import lombok.Generated;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;
import org.joml.Vector3f;

public class WorldTintEvent extends Event {
   private Color color;

   public Vector3f getColorVec3() {
      return this.color == null ? new Vector3f(1.0F, 1.0F, 1.0F) : new Vector3f((float)this.color.getRed() / 255.0F, (float)this.color.getGreen() / 255.0F, (float)this.color.getBlue() / 255.0F);
   }

   @Generated
   public Color getColor() {
      return this.color;
   }

   @Generated
   public void setColor(Color color) {
      this.color = color;
   }

   @Cancelable
   public static class Light extends WorldTintEvent {
   }

   @Cancelable
   public static class Lava extends WorldTintEvent {
   }

   @Cancelable
   public static class Water extends WorldTintEvent {
   }

   @Cancelable
   public static class Foliage extends WorldTintEvent {
   }
}
