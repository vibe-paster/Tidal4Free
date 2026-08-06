package net.tidal.client.gui.titlescreen.particle;

import lombok.Generated;
import net.minecraft.client.render.VertexConsumer;

public abstract class Particle {
   protected final int screenWidth;
   protected final int screenHeight;
   protected float x;
   protected float y;
   protected boolean frozen;
   protected float windupTime;
   protected float elapsedTime;

   protected boolean isWindingUp(float delta) {
      this.elapsedTime += delta;
      return this.elapsedTime < this.windupTime;
   }

   protected boolean isWindingUp() {
      return this.elapsedTime < this.windupTime;
   }

   protected void resetWindup() {
      this.elapsedTime = 0.0F;
      this.windupTime = (float)(Math.random() * (double)5.0F);
   }

   public abstract void update(float var1);

   public abstract void render(VertexConsumer var1);

   public abstract boolean isOutOfBounds();

   public abstract void reset();

   @Generated
   public Particle(int screenWidth, int screenHeight, float x, float y, boolean frozen, float windupTime, float elapsedTime) {
      this.screenWidth = screenWidth;
      this.screenHeight = screenHeight;
      this.x = x;
      this.y = y;
      this.frozen = frozen;
      this.windupTime = windupTime;
      this.elapsedTime = elapsedTime;
   }

   @Generated
   public int getScreenWidth() {
      return this.screenWidth;
   }

   @Generated
   public int getScreenHeight() {
      return this.screenHeight;
   }

   @Generated
   public float getX() {
      return this.x;
   }

   @Generated
   public float getY() {
      return this.y;
   }

   @Generated
   public boolean isFrozen() {
      return this.frozen;
   }

   @Generated
   public float getWindupTime() {
      return this.windupTime;
   }

   @Generated
   public float getElapsedTime() {
      return this.elapsedTime;
   }

   @Generated
   public void setX(float x) {
      this.x = x;
   }

   @Generated
   public void setY(float y) {
      this.y = y;
   }

   @Generated
   public void setFrozen(boolean frozen) {
      this.frozen = frozen;
   }

   @Generated
   public void setWindupTime(float windupTime) {
      this.windupTime = windupTime;
   }

   @Generated
   public void setElapsedTime(float elapsedTime) {
      this.elapsedTime = elapsedTime;
   }
}
