package net.tidal.client.gui.clickgui;

import net.minecraft.client.gui.DrawContext;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.render.ColorUtil;

public class GuiNotification {
   private final String notification;
   private final float length;
   private final int duration;
   private Long start;

   public GuiNotification(String notification, int duration) {
      this.notification = notification;
      this.length = Managers.RENDER.getTextWidth(notification) / 2.0F;
      this.duration = duration;
      this.start = 0L;
   }

   public void render(DrawContext context) {
      float alpha = this.getAlpha();
      Managers.RENDER.drawText(context.getMatrices(), this.notification, (float)context.getScaledWindowWidth() / 2.0F - this.length, (float)(context.getScaledWindowHeight() - 40), ColorUtil.withTransparency(-1, alpha));
   }

   public boolean isExpired() {
      if (this.start == 0L) {
         this.start = System.currentTimeMillis();
      }

      long elapsed = System.currentTimeMillis() - this.start;
      return elapsed >= (long)(this.duration + 500);
   }

   public float getAlpha() {
      int fade = 250;
      long delta = System.currentTimeMillis() - this.start;
      float alpha;
      if (delta < (long)fade) {
         alpha = (float)delta / (float)fade;
      } else if (delta < (long)(fade + this.duration)) {
         alpha = 1.0F;
      } else if (delta < (long)(fade + this.duration + fade)) {
         long elapsed = delta - (long)(fade + this.duration);
         alpha = 1.0F - (float)elapsed / (float)fade;
      } else {
         alpha = 0.0F;
      }

      return Math.max(0.0F, Math.min(1.0F, alpha));
   }
}
