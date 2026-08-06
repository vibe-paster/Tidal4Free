package net.tidal.client.api;

import net.tidal.eventbus.Event;
import net.tidal.eventbus.EventBus;

public class ListeningFeature extends GenericFeature {
   public ListeningFeature(String name) {
      super(name);
   }

   public ListeningFeature(String name, String[] nameAliases) {
      super(name, nameAliases);
   }

   protected void runOnThread(Runnable runnable) {
      if (mc.method_18854()) {
         runnable.run();
      } else {
         mc.execute(runnable);
      }

   }

   protected <E extends Event> void addListener(Class<E> eventType, EventBus.Invoker<? super E> invoker) {
      EventBus.INSTANCE.addListener(eventType, invoker);
   }

   protected <E extends Event> void addListener(Class<E> eventType, EventBus.Invoker<? super E> invoker, int priority) {
      EventBus.INSTANCE.addListener(eventType, invoker, priority);
   }
}
