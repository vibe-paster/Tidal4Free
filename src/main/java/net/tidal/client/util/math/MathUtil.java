package net.tidal.client.util.math;

import java.math.BigDecimal;
import java.math.RoundingMode;
import lombok.Generated;

public final class MathUtil {
   public static double round(double value, int places) {
      BigDecimal bd = new BigDecimal(value);
      bd = bd.setScale(places, RoundingMode.HALF_UP);
      return bd.doubleValue();
   }

   @Generated
   private MathUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
