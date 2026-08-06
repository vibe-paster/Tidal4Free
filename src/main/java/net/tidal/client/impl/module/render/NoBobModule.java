package net.tidal.client.impl.module.render;

import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.eventbus.annotation.EventListener;

public class NoBobModule extends Toggleable {
   public NoBobModule() {
      super("NoBob", "Prevents the bobbing animation", GuiCategory.RENDER);
   }

   @EventListener
   public void onTick(TickEvent.Post event) {
      if (!this.checkNull()) {
         mc.player.field_53039 = 4.0F;
      }

   }
}
