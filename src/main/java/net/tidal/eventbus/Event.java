package net.tidal.eventbus;

import lombok.Generated;
import net.tidal.eventbus.annotation.Cancelable;

public class Event {
   private final boolean cancelable = this.getClass().isAnnotationPresent(Cancelable.class);
   private boolean canceled;
   private boolean receiveCanceled;

   public void setCanceled(boolean cancel) {
      if (this.isCancelable()) {
         this.canceled = cancel;
      } else {
         throw new IllegalStateException("Cannot set event canceled");
      }
   }

   public void receiveCanceled() {
      this.receiveCanceled = true;
   }

   public void cancel() {
      this.setCanceled(true);
   }

   @Generated
   public boolean isCancelable() {
      return this.cancelable;
   }

   @Generated
   public boolean isCanceled() {
      return this.canceled;
   }

   @Generated
   public boolean isReceiveCanceled() {
      return this.receiveCanceled;
   }
}
