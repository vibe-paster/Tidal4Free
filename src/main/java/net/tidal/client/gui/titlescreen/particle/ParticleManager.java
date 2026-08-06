package net.tidal.client.gui.titlescreen.particle;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.Window;
import net.tidal.client.api.async.AsyncFeature;

public abstract class ParticleManager<T extends Particle> extends AsyncFeature<Void> {
   protected List<T> particles = new ArrayList();
   protected final ParticleRenderer<T> renderer;
   protected final int count;
   protected Long lastUpdate;

   public ParticleManager(int count, ParticleRenderer<T> renderer) {
      super("Particles");
      this.count = count;
      this.renderer = renderer;
      this.lastUpdate = System.currentTimeMillis();
   }

   protected abstract T createParticle(int var1, int var2);

   public void addParticles(int amount) {
      if (mc != null && mc.getWindow() != null) {
         Window window = mc.getWindow();
         int width = window.getScaledWidth();
         int height = window.getScaledHeight();

         for(int i = 0; i < amount; ++i) {
            this.particles.add(this.createParticle(width, height));
         }

      }
   }

   public void reset() {
      this.particles.clear();
      List<T> newList = new ArrayList();
      if (mc != null && mc.getWindow() != null) {
         Window window = mc.getWindow();
         int width = window.getScaledWidth();
         int height = window.getScaledHeight();

         for(int i = 0; i < this.count; ++i) {
            T particle = this.createParticle(width, height);
            newList.add(particle);
         }

         this.particles = newList;
      }
   }

   public void update() {
      this.runAsync(() -> {
         if (this.particles.isEmpty()) {
            this.reset();
            return null;
         } else {
            long currentTime = System.currentTimeMillis();
            float delta = Math.min((float)(currentTime - this.lastUpdate) / 1000.0F, 1.0F);
            this.lastUpdate = currentTime;
            int size = this.particles.size();
            if (size == 0) {
               return null;
            } else {
               for(T particle : this.particles) {
                  particle.update(delta);
                  if (particle.isOutOfBounds()) {
                     particle.reset();
                  }
               }

               return null;
            }
         }
      });
   }

   public void render(DrawContext context) {
      if (!this.particles.isEmpty()) {
         Window window = mc.getWindow();
         int width = window.getScaledWidth();
         int height = window.getScaledHeight();
         if (((Particle)this.particles.getFirst()).screenWidth == width && ((Particle)this.particles.getFirst()).screenHeight == height) {
            this.renderer.render(context, this.particles);
         } else {
            this.reset();
         }
      }
   }
}
