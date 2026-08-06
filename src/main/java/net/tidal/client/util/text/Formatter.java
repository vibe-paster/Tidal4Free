package net.tidal.client.util.text;

import lombok.Generated;

public final class Formatter {
   public static String capitalize(String string) {
      String var10000 = string.substring(0, 1).toUpperCase();
      return var10000 + string.substring(1);
   }

   public static String formatEnum(Enum<?> in) {
      String name = in.name();
      if (!name.equalsIgnoreCase("KMH") && !name.equalsIgnoreCase("BPS") && !name.equalsIgnoreCase("NCP") && !name.equalsIgnoreCase("XQZ")) {
         if (name.equalsIgnoreCase("Strict_NCP")) {
            return "StrictNCP";
         } else if (name.equalsIgnoreCase("Military_Time")) {
            return "24H";
         } else if (name.equalsIgnoreCase("Meridiem_Time")) {
            return "12H";
         } else if (name.equalsIgnoreCase("TWO_B_TWO_T")) {
            return "2b2t";
         } else if (!name.contains("_")) {
            char firstChar = name.charAt(0);
            String suffixChars = name.split(String.valueOf(firstChar), 2)[1];
            String var10000 = String.valueOf(firstChar).toUpperCase();
            return var10000 + suffixChars.toLowerCase();
         } else {
            String[] names = name.split("_");
            StringBuilder nameToReturn = new StringBuilder();

            for(String n : names) {
               char firstChar = n.charAt(0);
               String suffixChars = n.split(String.valueOf(firstChar), 2)[1];
               nameToReturn.append(String.valueOf(firstChar).toUpperCase()).append(suffixChars.toLowerCase());
            }

            return nameToReturn.toString();
         }
      } else {
         return name.toUpperCase();
      }
   }

   @Generated
   private Formatter() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
