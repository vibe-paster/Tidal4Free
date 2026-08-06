package net.tidal.client.impl.event.gui.screen;

import lombok.Generated;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class RenderTooltipEvent extends Event {
   private final DrawContext context;
   private final ItemStack stack;
   private final int x;
   private final int y;

   @Generated
   public DrawContext getContext() {
      return this.context;
   }

   @Generated
   public ItemStack getStack() {
      return this.stack;
   }

   @Generated
   public int getX() {
      return this.x;
   }

   @Generated
   public int getY() {
      return this.y;
   }

   @Generated
   public RenderTooltipEvent(DrawContext context, ItemStack stack, int x, int y) {
      this.context = context;
      this.stack = stack;
      this.x = x;
      this.y = y;
   }
}
