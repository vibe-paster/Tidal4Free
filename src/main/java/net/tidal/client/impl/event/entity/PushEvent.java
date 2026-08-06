package net.tidal.client.impl.event.entity;

import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

public class PushEvent extends Event {
   @Cancelable
   public static class Entity extends PushEvent {
   }

   @Cancelable
   public static class Liquid extends PushEvent {
   }
}
