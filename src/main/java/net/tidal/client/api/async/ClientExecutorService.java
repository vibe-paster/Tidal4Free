package net.tidal.client.api.async;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ClientExecutorService {
   public static ClientExecutorService INSTANCE = new ClientExecutorService();
   private final ExecutorService executor = Executors.newSingleThreadExecutor();

   public Future<?> submit(Callable<?> callable) {
      return this.executor.submit(callable);
   }
}
