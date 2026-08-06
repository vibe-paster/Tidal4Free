package net.tidal.client.api.font;

import lombok.Generated;

public enum FontStyle {
   PLAIN(0),
   BOLD(1),
   ITALIC(2),
   BOLD_ITALIC(3);

   private final int awtStyle;

   private FontStyle(int awtStyle) {
      this.awtStyle = awtStyle;
   }

   @Generated
   public int getAwtStyle() {
      return this.awtStyle;
   }

   // $FF: synthetic method
   private static FontStyle[] $values() {
      return new FontStyle[]{PLAIN, BOLD, ITALIC, BOLD_ITALIC};
   }
}
