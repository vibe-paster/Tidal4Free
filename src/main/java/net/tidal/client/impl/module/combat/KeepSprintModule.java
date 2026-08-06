package net.tidal.client.impl.module.combat;

import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.entity.player.SprintResetEvent;
import net.tidal.eventbus.annotation.EventListener;

public class KeepSprintModule extends Toggleable {
   public KeepSprintModule() {
      super("KeepSprint", "Keeps sprinting while attacking", GuiCategory.COMBAT);
   }

   @EventListener
   public void onSprintReset(SprintResetEvent event) {
      event.cancel();
   }
}
