package net.tidal.client.impl.module.movement;

import net.minecraft.util.math.Box;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.eventbus.annotation.EventListener;

public class ParkourModule extends Toggleable {
   private boolean jumping;

   public ParkourModule() {
      super("Parkour", "Jumps at the edge of blocks", GuiCategory.MOVEMENT);
   }

   public void onDisable() {
      if (this.jumping) {
         mc.options.jumpKey.setPressed(false);
         this.jumping = false;
      }

   }

   @EventListener
   public void onTick(TickEvent.Pre event) {
      if (!this.checkNull()) {
         Box playerBox = mc.player.method_5829().offset((double)0.0F, (double)-0.5F, (double)0.0F).expand(-0.001, (double)0.0F, -0.001);
         if (mc.player.method_24828() && !mc.player.method_5715() && mc.world.method_18026(playerBox)) {
            mc.options.jumpKey.setPressed(true);
            this.jumping = true;
         } else if (this.jumping) {
            mc.options.jumpKey.setPressed(false);
            this.jumping = false;
         }

      }
   }
}
