package net.tidal.client.impl.interact;

public enum InteractStatus {
   UNCONFIRMED,
   SERVER_CONFIRMED,
   SERVER_MISMATCH;

   // $FF: synthetic method
   private static InteractStatus[] $values() {
      return new InteractStatus[]{UNCONFIRMED, SERVER_CONFIRMED, SERVER_MISMATCH};
   }
}
