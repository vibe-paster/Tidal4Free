package net.tidal.client.impl.module.render;

import net.tidal.client.api.macro.HoldKeybind;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.ListeningToggleable;

public class ZoomModule extends ListeningToggleable {
   private int prevFov = 100;

   public ZoomModule() {
      super("Zoom", "Zooms in the camera", GuiCategory.RENDER);
      this.setKeybind(new HoldKeybind(67, this));
   }

   public void onEnable() {
      if (mc.options != null) {
         this.prevFov = (Integer)mc.options.getFov().getValue();
         if (mc.currentScreen == null) {
            mc.options.smoothCameraEnabled = true;
            mc.options.getFov().setValue(30);
         }
      }
   }

   public void onDisable() {
      if (mc.options != null) {
         mc.options.smoothCameraEnabled = false;
         mc.options.getFov().setValue(this.prevFov);
      }
   }
}
