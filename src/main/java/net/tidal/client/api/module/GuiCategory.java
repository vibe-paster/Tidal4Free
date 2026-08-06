package net.tidal.client.api.module;

import lombok.Generated;

public enum GuiCategory {
   COMBAT("Combat"),
   MOVEMENT("Movement"),
   PLAYER("Player"),
   MISCELLANEOUS("Miscellaneous"),
   RENDER("Render"),
   CLIENT("Client"),
   HUD("HUD");

   private final String name;

   @Generated
   private GuiCategory(final String name) {
      this.name = name;
   }

   @Generated
   public String getName() {
      return this.name;
   }

   // $FF: synthetic method
   private static GuiCategory[] $values() {
      return new GuiCategory[]{COMBAT, MOVEMENT, PLAYER, MISCELLANEOUS, RENDER, CLIENT, HUD};
   }
}
