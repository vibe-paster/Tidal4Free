package net.tidal.client.irc.user;

import lombok.Generated;
import net.minecraft.util.Formatting;
import net.tidal.client.irc.CapeType;

public final class OnlineUser {
   private final String name;
   private final UserType usertype;
   private final CapeType capeType;

   public OnlineUser(String name, UserType usertype, CapeType capeType) {
      this.name = name;
      this.usertype = usertype;
      this.capeType = capeType;
   }

   @Generated
   public String getName() {
      return this.name;
   }

   @Generated
   public UserType getUsertype() {
      return this.usertype;
   }

   @Generated
   public CapeType getCapeType() {
      return this.capeType;
   }

   public static enum UserType {
      RELEASE(Formatting.WHITE, Formatting.GRAY, 0),
      BETA(Formatting.BLUE, Formatting.WHITE, 1),
      DEV(Formatting.RED, Formatting.WHITE, 2);

      private final Formatting colorCode;
      private final Formatting chatColorCode;
      private final int rank;

      private UserType(Formatting colorCode, Formatting chatColorCode, int rank) {
         this.colorCode = colorCode;
         this.chatColorCode = chatColorCode;
         this.rank = rank;
      }

      @Generated
      public Formatting getColorCode() {
         return this.colorCode;
      }

      @Generated
      public Formatting getChatColorCode() {
         return this.chatColorCode;
      }

      @Generated
      public int getRank() {
         return this.rank;
      }

      // $FF: synthetic method
      private static UserType[] $values() {
         return new UserType[]{RELEASE, BETA, DEV};
      }
   }
}
