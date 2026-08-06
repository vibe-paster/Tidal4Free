package net.tidal.client.impl.event;

import net.tidal.eventbus.Event;

public class WorldEvent extends Event {
   public static class Join extends WorldEvent {
   }

   public static class Disconnect extends WorldEvent {
   }
}
