package net.tidal.client.impl.event.network;

import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

public class MovementFactorEvent extends Event {
   @Cancelable
   public static class Item extends MovementFactorEvent {
   }

   @Cancelable
   public static class Slowdown extends MovementFactorEvent {
   }
}
