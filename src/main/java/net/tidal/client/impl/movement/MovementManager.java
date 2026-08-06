package net.tidal.client.impl.movement;

import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.tidal.client.impl.event.network.InteractSneakEvent;
import net.tidal.client.impl.module.client.RotationsModule;
import net.tidal.client.impl.network.NetworkHandler;
import net.tidal.eventbus.EventBus;
import net.tidal.eventbus.annotation.EventListener;

public class MovementManager extends NetworkHandler {
   private final RotationsModule rotationConfig;
   private boolean sneaking;

   public MovementManager() {
      super("Movement");
      this.rotationConfig = RotationsModule.INSTANCE;
      EventBus.INSTANCE.subscribe(this);
   }

   @EventListener
   public void onInteractSneak(InteractSneakEvent event) {
      if (this.sneaking) {
         event.cancel();
      }

   }

   public void setSilentSneaking(boolean sneaking) {
      if (sneaking) {
         this.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.PRESS_SHIFT_KEY));
      } else {
         this.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.RELEASE_SHIFT_KEY));
      }

   }
}
