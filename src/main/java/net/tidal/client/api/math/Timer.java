package net.tidal.client.api.math;

import java.util.concurrent.TimeUnit;

public interface Timer {
   boolean hasPassed(Number var1);

   boolean hasPassed(Number var1, TimeUnit var2);

   void reset();

   long getElapsedTime();

   long getElapsedTime(TimeUnit var1);

   float getFactor();
}
