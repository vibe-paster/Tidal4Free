package net.tidal.client.impl.module.combat.trap;

import java.util.EnumSet;
import lombok.Generated;

public class TrapSpec {
   private final EnumSet<TrapLayer> layers;
   private boolean extendFeet;
   private boolean extendBody;
   private boolean lowCeiling;

   @Generated
   private static boolean $default$extendFeet() {
      return false;
   }

   @Generated
   private static boolean $default$extendBody() {
      return false;
   }

   @Generated
   private static boolean $default$lowCeiling() {
      return false;
   }

   @Generated
   TrapSpec(EnumSet<TrapLayer> layers, boolean extendFeet, boolean extendBody, boolean lowCeiling) {
      this.layers = layers;
      this.extendFeet = extendFeet;
      this.extendBody = extendBody;
      this.lowCeiling = lowCeiling;
   }

   @Generated
   public static TrapSpecBuilder builder() {
      return new TrapSpecBuilder();
   }

   @Generated
   public EnumSet<TrapLayer> getLayers() {
      return this.layers;
   }

   @Generated
   public boolean isExtendFeet() {
      return this.extendFeet;
   }

   @Generated
   public boolean isExtendBody() {
      return this.extendBody;
   }

   @Generated
   public boolean isLowCeiling() {
      return this.lowCeiling;
   }

   @Generated
   public static class TrapSpecBuilder {
      @Generated
      private EnumSet<TrapLayer> layers;
      @Generated
      private boolean extendFeet$set;
      @Generated
      private boolean extendFeet$value;
      @Generated
      private boolean extendBody$set;
      @Generated
      private boolean extendBody$value;
      @Generated
      private boolean lowCeiling$set;
      @Generated
      private boolean lowCeiling$value;

      @Generated
      TrapSpecBuilder() {
      }

      @Generated
      public TrapSpecBuilder layers(EnumSet<TrapLayer> layers) {
         this.layers = layers;
         return this;
      }

      @Generated
      public TrapSpecBuilder extendFeet(boolean extendFeet) {
         this.extendFeet$value = extendFeet;
         this.extendFeet$set = true;
         return this;
      }

      @Generated
      public TrapSpecBuilder extendBody(boolean extendBody) {
         this.extendBody$value = extendBody;
         this.extendBody$set = true;
         return this;
      }

      @Generated
      public TrapSpecBuilder lowCeiling(boolean lowCeiling) {
         this.lowCeiling$value = lowCeiling;
         this.lowCeiling$set = true;
         return this;
      }

      @Generated
      public TrapSpec build() {
         boolean extendFeet$value = this.extendFeet$value;
         if (!this.extendFeet$set) {
            extendFeet$value = TrapSpec.$default$extendFeet();
         }

         boolean extendBody$value = this.extendBody$value;
         if (!this.extendBody$set) {
            extendBody$value = TrapSpec.$default$extendBody();
         }

         boolean lowCeiling$value = this.lowCeiling$value;
         if (!this.lowCeiling$set) {
            lowCeiling$value = TrapSpec.$default$lowCeiling();
         }

         return new TrapSpec(this.layers, extendFeet$value, extendBody$value, lowCeiling$value);
      }

      @Generated
      public String toString() {
         String var10000 = String.valueOf(this.layers);
         return "TrapSpec.TrapSpecBuilder(layers=" + var10000 + ", extendFeet$value=" + this.extendFeet$value + ", extendBody$value=" + this.extendBody$value + ", lowCeiling$value=" + this.lowCeiling$value + ")";
      }
   }
}
