package net.tidal.client.impl.event;

import net.tidal.eventbus.Event;

public class TickEvent extends Event {
   public static class Pre extends TickEvent {
   }

   public static class Post extends TickEvent {
   }
}
