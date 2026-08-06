package net.tidal.client.gui.titlescreen.particle.snow;

import java.util.Random;
import lombok.Generated;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.util.Identifier;
import net.tidal.client.gui.titlescreen.particle.Particle;

public class SnowParticle extends Particle {
   private static final Random RANDOM = new Random();
   private final Identifier SNOWFLAKE = Identifier.of("tidal", "textures/snowflake.png");
   private boolean collisionCheck;
   private final float speed;
   private final float swayAmplitude;
   private final float swayFrequency;
   private final float size;
   private float time;

   public SnowParticle(int screenWidth, int screenHeight) {
      super(screenWidth, screenHeight, RANDOM.nextFloat() * (float)screenWidth, RANDOM.nextFloat() * (float)screenHeight, false, 0.0F, 0.0F);
      float r = RANDOM.nextFloat();
      r = Math.min(r * r, 0.85F);
      this.size = 1.5F + r * 2.5F;
      float baseSpeed = (350.0F + RANDOM.nextFloat() * 70.0F) / (this.size / 2.0F);
      float randomness = Math.max(0.3F, 1.0F - (this.size - 1.5F) / 3.0F);
      this.speed = baseSpeed * (1.0F + (RANDOM.nextFloat() * 2.0F - 1.0F) * 0.3F * randomness);
      this.swayAmplitude = 0.3F + RANDOM.nextFloat() * 0.7F;
      this.swayFrequency = 1.0F + RANDOM.nextFloat() * 2.0F;
      this.time = RANDOM.nextFloat() * (float)Math.PI * 2.0F;
      this.resetWindup();
   }

   public void update(float delta) {
      if (this.isWindingUp(delta)) {
         if (!this.isOutOfBounds()) {
            this.reset();
         }

      } else {
         this.time += delta;
         this.y += this.speed * delta;
         this.x += (float)((double)(this.speed * 0.33F * delta) + Math.sin((double)(this.time * this.swayFrequency)) * (double)this.swayAmplitude);
      }
   }

   public void render(VertexConsumer consumer) {
      consumer.vertex(this.x, this.y, 0.0F).texture(0.0F, 0.0F).color(255, 255, 255, 255);
      consumer.vertex(this.x, this.y + this.size, 0.0F).texture(0.0F, 1.0F).color(255, 255, 255, 255);
      consumer.vertex(this.x + this.size, this.y + this.size, 0.0F).texture(1.0F, 1.0F).color(255, 255, 255, 255);
      consumer.vertex(this.x + this.size, this.y, 0.0F).texture(1.0F, 0.0F).color(255, 255, 255, 255);
   }

   public boolean isOutOfBounds() {
      return this.y > (float)this.screenHeight || this.x < -this.size || this.x > (float)this.screenWidth;
   }

   public void reset() {
      this.collisionCheck = true;
      float spawnSide = RANDOM.nextFloat();
      float rnd = RANDOM.nextFloat();
      if (spawnSide < 0.5F) {
         this.y = -this.size;
         this.x = rnd * (float)this.screenWidth;
         if (rnd > 0.75F || rnd < 0.05F) {
            this.collisionCheck = false;
         }
      } else if (spawnSide < 0.75F) {
         this.x = -this.size;
         this.y = rnd * (float)this.screenHeight;
         this.collisionCheck = false;
      } else {
         this.x = (float)this.screenWidth + this.size;
         this.y = rnd * (float)this.screenHeight;
         this.collisionCheck = false;
      }

   }

   @Generated
   public Identifier getSNOWFLAKE() {
      return this.SNOWFLAKE;
   }

   @Generated
   public boolean isCollisionCheck() {
      return this.collisionCheck;
   }

   @Generated
   public float getSpeed() {
      return this.speed;
   }

   @Generated
   public float getSwayAmplitude() {
      return this.swayAmplitude;
   }

   @Generated
   public float getSwayFrequency() {
      return this.swayFrequency;
   }

   @Generated
   public float getSize() {
      return this.size;
   }

   @Generated
   public float getTime() {
      return this.time;
   }
}
