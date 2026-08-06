package net.tidal.client.impl.module.render;

import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;

public class BlockESPModule extends Toggleable {
   public BlockESPModule() {
      super("BlockESP", "Highlight any block in the world", GuiCategory.RENDER);
   }
}
