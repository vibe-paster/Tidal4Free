package net.tidal.client.impl.world;

import net.tidal.client.api.GenericFeature;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.eventbus.EventBus;
import net.tidal.eventbus.annotation.EventListener;

public class FallDistManager extends GenericFeature {
   private double lastY = Double.NaN;
   private float accumulated = 0.0F;

   public FallDistManager() {
      super("FallDistance");
      EventBus.INSTANCE.subscribe(this);
   }

   public void reset() {
      this.lastY = Double.NaN;
      this.accumulated = 0.0F;
   }

   @EventListener
   public void onTick(TickEvent.Post event) {
      if (this.checkNull()) {
         this.reset();
      } else if (!mc.player.method_24828() && !mc.player.method_5799() && !mc.player.method_5869() && !mc.player.method_6101() && !mc.player.method_6128() && !mc.player.method_31549().flying) {
         if (Double.isNaN(this.lastY)) {
            this.lastY = mc.player.method_23318();
            this.accumulated = 0.0F;
         } else {
            double dy = mc.player.method_23318() - this.lastY;
            if (dy < (double)0.0F) {
               this.accumulated += (float)(-dy);
            }

            this.lastY = mc.player.method_23318();
         }
      } else {
         this.lastY = mc.player.method_23318();
         this.accumulated = 0.0F;
      }
   }

   public float getFallDistance() {
      return this.accumulated;
   }
}
