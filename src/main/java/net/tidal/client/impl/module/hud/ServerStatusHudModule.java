package net.tidal.client.impl.module.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import net.tidal.client.api.math.NanoTimer;
import net.tidal.client.api.math.Timer;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.impl.module.impl.hud.HudModule;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.animation.Animation;
import net.tidal.eventbus.annotation.EventListener;

public class ServerStatusHudModule extends HudModule {
   private final Timer serverStatus = new NanoTimer();
   private final Animation statusAnimation = new Animation(300.0F);

   public ServerStatusHudModule() {
      super("ServerStatus", "Displays the status of the server", 400.0F, 100.0F);
   }

   public void drawHudComponent(DrawContext context, float tickDelta) {
      this.statusAnimation.setState(this.serverStatus.hasPassed(1100));
      int color = ColorUtil.interpolateColor(MathHelper.clamp(((float)this.serverStatus.getElapsedTime() - 1000.0F) / 5000.0F, 0.0F, 1.0F), -65536, -16711936);
      if (this.statusAnimation.getFactor() >= (double)0.01F) {
         this.drawText(context.getMatrices(), this.getStatusText(), this.getX() + 2.0F, this.getY() + 2.0F, ColorUtil.withTransparency(color, (float)this.statusAnimation.getFactor()));
      }

   }

   public void drawGuiComponent(DrawContext context, float tickDelta) {
      this.drawText(context.getMatrices(), this.getStatusText(), this.getX() + 2.0F, this.getY() + 2.0F, -16711936);
   }

   @EventListener
   public void onPacketInbound(PacketEvent.Inbound event) {
      this.serverStatus.reset();
   }

   public float getWidth() {
      return (float)this.getTextWidth(this.getStatusText());
   }

   public float getHeight() {
      return 12.0F;
   }

   private String getStatusText() {
      return String.format(String.valueOf(Formatting.WHITE) + "Server not responding " + String.valueOf(Formatting.GRAY) + "(" + String.valueOf(Formatting.RESET) + "%s.s" + String.valueOf(Formatting.GRAY) + ")", DECIMAL.format((double)this.serverStatus.getElapsedTime() / (double)1000.0F));
   }
}
