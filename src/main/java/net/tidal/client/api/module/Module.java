package net.tidal.client.api.module;

import lombok.Generated;
import net.tidal.client.api.config.ConfigContainer;

public abstract class Module extends ConfigContainer {
   public static final String ID_FORMAT = "%s_module";
   private final String description;
   private final GuiCategory category;

   public Module(String name, String description, GuiCategory category) {
      super(name, new String[0]);
      this.description = description;
      this.category = category;
   }

   public Module(String name, String[] nameAliases, String description, GuiCategory category) {
      super(name, nameAliases);
      this.description = description;
      this.category = category;
   }

   public String getId() {
      return String.format("%s_module", this.getName().toLowerCase());
   }

   @Generated
   public String getDescription() {
      return this.description;
   }

   @Generated
   public GuiCategory getCategory() {
      return this.category;
   }
}
