package net.tidal.client.impl.module.render;

import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;

public class AspectRatioModule extends Toggleable {
   public static AspectRatioModule INSTANCE;
   Config<Float> ratio = (new NumberConfig.Builder("Ratio")).setMin(0.1F).setMax(5.0F).setDefaultValue(1.78F).setDescription("The aspect ratio to force the camera's projection to").build();

   public AspectRatioModule() {
      super("AspectRatio", "Forces a fixed camera aspect ratio, independent of the window shape", GuiCategory.RENDER);
      INSTANCE = this;
   }

   public float getRatio() {
      return (Float)this.ratio.getValue();
   }
}
