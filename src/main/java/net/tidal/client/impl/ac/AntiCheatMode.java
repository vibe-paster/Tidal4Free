package net.tidal.client.impl.ac;

public enum AntiCheatMode {
   VANILLA,
   NCP,
   GRIM,
   TWO_B_TWO_T;

   public static final float GCD_DIVISOR = (float)(Math.pow((double)0.2F, (double)3.0F) * (double)8.0F * 0.15 - 0.001);

   // $FF: synthetic method
   private static AntiCheatMode[] $values() {
      return new AntiCheatMode[]{VANILLA, NCP, GRIM, TWO_B_TWO_T};
   }
}
