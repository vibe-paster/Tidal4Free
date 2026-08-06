package net.tidal.client.api.async;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import net.tidal.client.api.GenericFeature;

public class AsyncFeature<T> extends GenericFeature {
   protected Future<T> currentResult;
   private final T nullValue;

   public AsyncFeature(String name) {
      this(name, (Object)null);
   }

   public AsyncFeature(String name, T defaultValue) {
      this(name, new String[0], defaultValue);
   }

   public AsyncFeature(String name, String[] nameAliases, T defaultValue) {
      super(name, nameAliases);
      this.nullValue = defaultValue;
   }

   public void runAsync(Callable<T> calc) {
      this.currentResult = ClientExecutorService.INSTANCE.submit(calc);
   }

   public void cancelRun() {
      if (this.currentResult != null) {
         this.currentResult.cancel(false);
         this.currentResult = null;
      }

   }

   public T getResults() {
      if (this.currentResult != null && this.currentResult.isDone()) {
         try {
            return (T)this.currentResult.get();
         } catch (ExecutionException | InterruptedException e) {
            ((Exception)e).printStackTrace();
            return this.nullValue;
         }
      } else {
         return this.nullValue;
      }
   }
}
