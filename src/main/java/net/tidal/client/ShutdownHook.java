package net.tidal.client;

public class ShutdownHook extends Thread {
   public ShutdownHook() {
      this.setName("Tidal-ShutdownHook");
   }

   public void run() {
      Tidal.CONFIG.saveModConfiguration();
   }
}
