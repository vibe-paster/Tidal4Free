package net.tidal.client.gui.hud;

import net.tidal.client.gui.clickgui.ComponentFactory;
import net.tidal.client.gui.clickgui.Frame;
import net.tidal.client.gui.clickgui.ModuleComponent;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.module.impl.hud.HudModule;

public class HudFrame extends Frame {
   public HudFrame(String title, int x, int y, int width, int titleHeight) {
      super(title, (float)x, (float)y, (float)width, (float)titleHeight);
      float moduleY = this.getTitleHeight() + 2.0F;

      for(HudModule module : Managers.MODULES.getHudModules()) {
         ComponentFactory factory = this.getComponentFactory();
         ModuleComponent component = factory.createModuleComponent(module, this, 2.0F, moduleY, (float)width - 4.0F, 15.0F);
         this.components.add(component);
         this.allComponents.add(component);
         moduleY += component.getHeight() + 1.0F;
      }

   }
}
