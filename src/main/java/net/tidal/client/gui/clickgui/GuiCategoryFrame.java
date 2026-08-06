package net.tidal.client.gui.clickgui;

import lombok.Generated;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Module;
import net.tidal.client.impl.Managers;

public class GuiCategoryFrame extends Frame {
   private final GuiCategory guiCategory;

   public GuiCategoryFrame(GuiCategory guiCategory, float x, float y, float width, float titleHeight) {
      super(guiCategory.getName(), x, y, width, titleHeight);
      this.guiCategory = guiCategory;
      float moduleY = this.getTitleHeight() + 2.0F;

      for(Module module1 : Managers.MODULES.getAllModules()) {
         if (module1.getCategory().equals(guiCategory)) {
            ComponentFactory factory = this.getComponentFactory();
            ModuleComponent component = factory.createModuleComponent(module1, this, 2.0F, moduleY, width - 4.0F, 15.0F);
            this.components.add(component);
            this.allComponents.add(component);
            moduleY += component.getHeight() + 1.0F;
         }
      }

   }

   @Generated
   public GuiCategory getGuiCategory() {
      return this.guiCategory;
   }
}
