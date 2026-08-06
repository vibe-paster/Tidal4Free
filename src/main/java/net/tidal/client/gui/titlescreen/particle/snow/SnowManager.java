package net.tidal.client.gui.titlescreen.particle.snow;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.util.Window;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec2f;
import net.tidal.client.gui.titlescreen.particle.ParticleManager;
import net.tidal.client.gui.titlescreen.particle.ParticleRenderer;
import net.tidal.client.impl.render.Layers;

public class SnowManager extends ParticleManager<SnowParticle> {
   private final Identifier TIDAL = Identifier.of("tidal", "textures/tidal.png");
   private final Map<Long, ArrayList<Vec2f>> points = new HashMap();
   private static final float RAD = 0.75F;
   private static final float RAD_SQ = 0.5625F;
   private static final float SIZE = 4.0F;

   public SnowManager(int count) {
      super(count, new ParticleRenderer(Layers.SNOW));
      if (mc.getWindow() != null) {
         this.loadImage();
      }
   }

   public void loadImageAsync() {
      this.runAsync(() -> {
         this.loadImage();
         return null;
      });
   }

   public void loadImage() {
      Window window = mc.getWindow();
      float targetWidth = (float)window.getScaledWidth();
      float targetHeight = (float)window.getScaledHeight();

      try {
         NativeImage image = NativeImage.read(mc.getResourceManager().getResourceOrThrow(this.TIDAL).getInputStream());
         this.sampleImage(image, targetWidth, targetHeight, 2.5F, 0.67F);
      } catch (IOException e) {
         e.printStackTrace();
      }

   }

   protected SnowParticle createParticle(int screenWidth, int screenHeight) {
      return new SnowParticle(screenWidth, screenHeight);
   }

   public void reset() {
      super.reset();
      this.loadImageAsync();
   }

   public void update() {
      long now = System.currentTimeMillis();
      float delta = Math.min((float)(now - this.lastUpdate) / 1000.0F, 1.0F);
      this.lastUpdate = now;
      int count = 0;

      for(SnowParticle particle : this.particles) {
         if (!particle.isFrozen()) {
            if (particle.isCollisionCheck() && this.freezeParticle(particle)) {
               ++count;
            } else {
               particle.update(delta);
               if (particle.isOutOfBounds()) {
                  particle.reset();
               }
            }
         }
      }

      this.addParticles(count);
   }

   public void render(DrawContext context) {
      if (!this.particles.isEmpty()) {
         Window window = mc.getWindow();
         int width = window.getScaledWidth();
         int height = window.getScaledHeight();
         if (((SnowParticle)this.particles.getFirst()).getScreenWidth() == width && ((SnowParticle)this.particles.getFirst()).getScreenHeight() == height) {
            this.renderer.render(context, this.particles);
         } else {
            this.reset();
         }
      }
   }

   private boolean freezeParticle(SnowParticle particle) {
      float px = particle.getX();
      float py = particle.getY();
      int gx = (int)(px / 4.0F);
      int gy = (int)(py / 4.0F);
      long key = this.cellKey(gx, gy);
      ArrayList<Vec2f> cell = (ArrayList)this.points.get(key);
      if (cell != null && !cell.isEmpty()) {
         for(int i = 0; i < cell.size(); ++i) {
            Vec2f point = (Vec2f)cell.get(i);
            float dx = px - point.x;
            float dy = py - point.y;
            if (dx * dx + dy * dy < 0.5625F) {
               particle.setFrozen(true);
               int last = cell.size() - 1;
               cell.set(i, (Vec2f)cell.get(last));
               cell.remove(last);
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private void sampleImage(NativeImage image, float targetWidth, float targetHeight, float density, float iScale) {
      this.points.clear();
      int w = image.getWidth();
      int h = image.getHeight();
      float scale = Math.min(targetWidth / (float)w, targetHeight / (float)h) * iScale;
      float baseX = (targetWidth - (float)w * scale) / 2.0F;
      float baseY = (targetHeight - (float)h * scale) / 2.0F;

      for(float x = 0.0F; x < (float)w; x += density) {
         for(float y = 0.0F; y < (float)h; y += density) {
            int alpha = image.getColorArgb((int)x, (int)y) >>> 24;
            if (alpha >= 50) {
               float sx = baseX + x * scale;
               float sy = baseY + y * scale;
               int gx = (int)(sx / 4.0F);
               int gy = (int)(sy / 4.0F);
               long key = this.cellKey(gx, gy);
               ((ArrayList)this.points.computeIfAbsent(key, (k) -> new ArrayList())).add(new Vec2f(sx, sy));
            }
         }
      }

   }

   private long cellKey(int x, int y) {
      return (long)x << 32 | (long)y & 4294967295L;
   }
}
