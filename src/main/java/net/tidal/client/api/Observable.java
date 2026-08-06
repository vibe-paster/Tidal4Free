package net.tidal.client.api;

import java.util.function.Consumer;

public interface Observable<T> {
   void setValue(T var1);

   T getValue();

   void addObserver(Consumer<T> var1);

   void removeObserver(Consumer<T> var1);
}
