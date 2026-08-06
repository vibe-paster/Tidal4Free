package net.tidal.client.impl.module.movement;

import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.entity.JumpDelayEvent;
import net.tidal.eventbus.annotation.EventListener;

public class NoJumpDelayModule extends Toggleable {
   public NoJumpDelayModule() {
      super("NoJumpDelay", "Removes the vanilla jump delay", GuiCategory.MOVEMENT);
   }

   @EventListener
   public void onJumpDelay(JumpDelayEvent event) {
      event.cancel();
   }
}
