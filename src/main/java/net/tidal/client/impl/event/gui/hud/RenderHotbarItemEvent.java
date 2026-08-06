package net.tidal.client.impl.event.gui.hud;

import lombok.Generated;
import net.minecraft.item.ItemStack;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class RenderHotbarItemEvent extends Event {
   private final int seed;
   private ItemStack stack;

   public RenderHotbarItemEvent(int seed, ItemStack stack) {
      this(seed);
      this.stack = stack;
   }

   @Generated
   public RenderHotbarItemEvent(int seed) {
      this.seed = seed;
   }

   @Generated
   public void setStack(ItemStack stack) {
      this.stack = stack;
   }

   @Generated
   public int getSeed() {
      return this.seed;
   }

   @Generated
   public ItemStack getStack() {
      return this.stack;
   }
}
