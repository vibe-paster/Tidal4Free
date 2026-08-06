package net.tidal.client.impl.inventory;

import lombok.Generated;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;

public class SwapData {
   private final HotbarCache preHotbar;
   private final int slotFrom;
   private final int slotTo;
   private final long startTime;

   public SwapData(HotbarCache preHotbar, int slotFrom, int slotTo) {
      this(preHotbar, slotFrom, slotTo, System.currentTimeMillis());
   }

   public long getSwapTime() {
      return System.currentTimeMillis() - this.startTime;
   }

   @Generated
   public SwapData(HotbarCache preHotbar, int slotFrom, int slotTo, long startTime) {
      this.preHotbar = preHotbar;
      this.slotFrom = slotFrom;
      this.slotTo = slotTo;
      this.startTime = startTime;
   }

   @Generated
   public HotbarCache getPreHotbar() {
      return this.preHotbar;
   }

   @Generated
   public int getSlotFrom() {
      return this.slotFrom;
   }

   @Generated
   public int getSlotTo() {
      return this.slotTo;
   }

   @Generated
   public long getStartTime() {
      return this.startTime;
   }

   public static class Mutable {
      private boolean swapped;
      private int slotFrom;
      private int slotTo = -1;

      public void reset() {
         this.swapped = false;
         this.slotFrom = -1;
         this.slotTo = -1;
      }

      public ItemStack getItemStack(PlayerInventory playerInventory) {
         return playerInventory.method_5438(this.slotTo);
      }

      @Generated
      public boolean isSwapped() {
         return this.swapped;
      }

      @Generated
      public int getSlotFrom() {
         return this.slotFrom;
      }

      @Generated
      public int getSlotTo() {
         return this.slotTo;
      }

      @Generated
      public void setSwapped(boolean swapped) {
         this.swapped = swapped;
      }

      @Generated
      public void setSlotFrom(int slotFrom) {
         this.slotFrom = slotFrom;
      }

      @Generated
      public void setSlotTo(int slotTo) {
         this.slotTo = slotTo;
      }
   }
}
