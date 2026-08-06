package net.tidal.client.impl.inventory;

import net.tidal.client.api.GenericFeature;
import net.tidal.client.api.math.NanoTimer;
import net.tidal.client.api.math.Timer;
import net.tidal.client.impl.module.combat.AutoTotemModule;
import net.tidal.client.util.input.InputUtil;

public class SwapHandler extends GenericFeature {
   private final Timer lastSwapTime = new NanoTimer();

   public SwapHandler() {
      super("AutoSwap");
   }

   public void handleSwaps() {
      if (mc.options.useKey.isPressed() || mc.options.attackKey.isPressed() || InputUtil.isInputtingHotbar()) {
         this.lastSwapTime.reset();
      }
   }

   public boolean canAutoSwap() {
      return this.lastSwapTime.hasPassed(500) && !AutoTotemModule.INSTANCE.isTotemInMainHand();
   }
}
