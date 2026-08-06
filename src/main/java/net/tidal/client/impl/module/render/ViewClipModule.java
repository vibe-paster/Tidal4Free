package net.tidal.client.impl.module.render;

import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.render.CameraClipEvent;
import net.tidal.eventbus.annotation.EventListener;

public class ViewClipModule extends Toggleable {
   Config<Float> distanceConfig = (new NumberConfig.Builder("Distance")).setMin(1.0F).setMax(30.0F).setDefaultValue(4.0F).setFormat("m").setDescription("The camera clip distance").build();

   public ViewClipModule() {
      super("ViewClip", new String[]{"CameraClip"}, "Clips the third-person camera through blocks", GuiCategory.RENDER);
   }

   @EventListener
   public void onCameraClip(CameraClipEvent event) {
      event.cancel();
      event.setDistance((Float)this.distanceConfig.getValue());
   }
}
