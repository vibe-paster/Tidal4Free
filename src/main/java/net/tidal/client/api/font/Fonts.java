package net.tidal.client.api.font;

import lombok.Generated;

public enum Fonts {
   VERDANA("Verdana", 9.5F),
   ARIAL("Arial", 10.0F),
   HELVETICA("Helvetica", 10.0F),
   DIALOG("Dialog", 9.5F),
   VANILLA("Minecraft", 9.0F);

   private final String name;
   private final float size;

   private Fonts(String name, float size) {
      this.name = name;
      this.size = size;
   }

   @Generated
   public String getName() {
      return this.name;
   }

   @Generated
   public float getSize() {
      return this.size;
   }

   // $FF: synthetic method
   private static Fonts[] $values() {
      return new Fonts[]{VERDANA, ARIAL, HELVETICA, DIALOG, VANILLA};
   }
}
