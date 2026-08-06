package net.tidal.eventbus;

import java.lang.invoke.CallSite;
import java.lang.invoke.LambdaMetafactory;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.tidal.eventbus.annotation.EventListener;

public final class EventBus {
   public static final EventBus INSTANCE = new EventBus();
   private final Map<Class<?>, InvokerNode> event2InvokerMap = new ConcurrentHashMap();
   private final Map<Method, MethodHandle> invokerFactoryCache = new ConcurrentHashMap();

   private EventBus() {
   }

   public void dispatch(Event event) {
      InvokerNode head = (InvokerNode)this.event2InvokerMap.get(event.getClass());
      if (head != null) {
         synchronized(head) {
            for(InvokerNode current = head.next; current != null; current = current.next) {
               if (event.isReceiveCanceled()) {
                  return;
               }

               Invoker<Event> invoker = current.invoker;
               invoker.invoke(event);
            }

         }
      }
   }

   public <E extends Event> void addListener(Class<E> eventType, Invoker<? super E> invoker) {
      this.addListener(eventType, invoker, 0);
   }

   public <E extends Event> void addListener(Class<E> eventType, Invoker<? super E> invoker, int priority) {
      this.insert(eventType, new InvokerNode(invoker, invoker, priority));
   }

   public void subscribe(Object subscriber) {
      Class<?> clazz = subscriber.getClass();
      MethodHandles.Lookup lookup = MethodHandles.lookup();

      for(Method method : clazz.getDeclaredMethods()) {
         if (method.isAnnotationPresent(EventListener.class)) {
            method.setAccessible(true);
            Class<?>[] paramTypes = method.getParameterTypes();
            if (paramTypes.length == 1 && Event.class.isAssignableFrom(paramTypes[0])) {
               Class<?> eventType = paramTypes[0];
               int priority = ((EventListener)method.getAnnotation(EventListener.class)).priority();
               MethodHandle factory = (MethodHandle)this.invokerFactoryCache.computeIfAbsent(method, (m) -> {
                  try {
                     MethodHandle handle = lookup.unreflect(m);
                     MethodType factoryType = MethodType.methodType(Invoker.class, clazz);
                     MethodType interfaceType = MethodType.methodType(Void.TYPE, Event.class);
                     MethodType targetType = MethodType.methodType(Void.TYPE, eventType);
                     CallSite site = LambdaMetafactory.metafactory(lookup, "invoke", factoryType, interfaceType, handle, targetType);
                     return site.getTarget();
                  } catch (Throwable t) {
                     throw new RuntimeException("Failed to create invoker factory for: " + String.valueOf(m), t);
                  }
               });

               Invoker<?> invoker;
               try {
                  invoker = factory.invoke(subscriber);
               } catch (Throwable t) {
                  throw new RuntimeException("Failed to bind invoker for: " + String.valueOf(method), t);
               }

               this.insert(eventType, new InvokerNode(invoker, subscriber, priority));
            }
         }
      }

   }

   private void insert(Class<?> eventType, InvokerNode newNode) {
      InvokerNode head = (InvokerNode)this.event2InvokerMap.computeIfAbsent(eventType, (key) -> new InvokerNode((Invoker)null, (Object)null, Integer.MIN_VALUE));
      synchronized(head) {
         InvokerNode prev = head;

         InvokerNode curr;
         for(curr = head.next; curr != null && curr.priority >= newNode.priority; curr = curr.next) {
            prev = curr;
         }

         prev.next = newNode;
         newNode.next = curr;
      }
   }

   public void unsubscribe(Object subscriber) {
      for(Map.Entry<Class<?>, InvokerNode> entry : this.event2InvokerMap.entrySet()) {
         InvokerNode head = (InvokerNode)entry.getValue();
         synchronized(head) {
            InvokerNode prev = head;

            for(InvokerNode curr = head.next; curr != null; curr = curr.next) {
               if (curr.subscriber == subscriber) {
                  prev.next = curr.next;
               } else {
                  prev = curr;
               }
            }
         }
      }

   }

   public static final class InvokerNode {
      private volatile InvokerNode next;
      private final Invoker<? extends Event> invoker;
      private final Object subscriber;
      private final int priority;

      private InvokerNode(Invoker<? extends Event> invoker, Object subscriber, int priority) {
         this.invoker = invoker;
         this.subscriber = subscriber;
         this.priority = priority;
      }
   }

   @FunctionalInterface
   public interface Invoker<E extends Event> {
      void invoke(E var1);
   }
}
