package net.tidal.client.impl.render;

import lombok.Generated;

public class Vertex {
   private final float x;
   private final float y;
   private final float z;
   private final int color;

   @Generated
   public float getX() {
      return this.x;
   }

   @Generated
   public float getY() {
      return this.y;
   }

   @Generated
   public float getZ() {
      return this.z;
   }

   @Generated
   public int getColor() {
      return this.color;
   }

   @Generated
   public Vertex(float x, float y, float z, int color) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.color = color;
   }
}
