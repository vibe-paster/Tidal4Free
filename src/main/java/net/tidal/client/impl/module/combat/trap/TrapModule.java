package net.tidal.client.impl.module.combat.trap;

import java.util.EnumSet;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.module.impl.ObsidianPlacerModule;

public abstract class TrapModule extends ObsidianPlacerModule {
   protected final TrapPositionCalc trapPos = new TrapPositionCalc();

   public TrapModule(String name, String description, GuiCategory category) {
      super(name, description, category);
   }

   public TrapModule(String name, String[] nameAliases, String description, GuiCategory category) {
      super(name, nameAliases, description, category);
   }

   public abstract EnumSet<TrapLayer> getLayers();
}
