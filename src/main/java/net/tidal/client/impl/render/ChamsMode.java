package net.tidal.client.impl.render;

public enum ChamsMode {
   OFF,
   PLAIN,
   LINE,
   FILL,
   BOTH;

   public boolean isEnabled() {
      return this != OFF;
   }

   public ChamsRenderer toRenderer() {
      ChamsRenderer var10000;
      switch (this.ordinal()) {
         case 2 -> var10000 = ChamsRenderer.LINE;
         case 3 -> var10000 = ChamsRenderer.CHAMS;
         case 4 -> var10000 = ChamsRenderer.BOTH;
         default -> var10000 = ChamsRenderer.NONE;
      }

      return var10000;
   }

   // $FF: synthetic method
   private static ChamsMode[] $values() {
      return new ChamsMode[]{OFF, PLAIN, LINE, FILL, BOTH};
   }
}
