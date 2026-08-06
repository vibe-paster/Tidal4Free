package net.tidal.client.impl.module.misc;

import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.gui.screen.slot.ShulkerNestedEvent;
import net.tidal.eventbus.annotation.EventListener;

public class ShulkerceptionModule extends Toggleable {
   public ShulkerceptionModule() {
      super("Shulkerception", "Put shulkers inside shulkers", GuiCategory.MISCELLANEOUS);
   }

   @EventListener
   public void onShulkerNested(ShulkerNestedEvent event) {
      event.cancel();
   }
}
