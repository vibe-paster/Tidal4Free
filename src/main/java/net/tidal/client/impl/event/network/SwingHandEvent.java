package net.tidal.client.impl.event.network;

import lombok.Generated;
import net.minecraft.util.Hand;
import net.tidal.eventbus.Event;

public class SwingHandEvent extends Event {
   private final Hand hand;

   @Generated
   public SwingHandEvent(Hand hand) {
      this.hand = hand;
   }

   @Generated
   public Hand getHand() {
      return this.hand;
   }
}
