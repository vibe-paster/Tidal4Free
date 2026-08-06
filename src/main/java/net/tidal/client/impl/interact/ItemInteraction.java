package net.tidal.client.impl.interact;

import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.item.Item;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.rotation.Rotation;

public class ItemInteraction extends Interaction<Item> {
   public static final AtomicInteger GLOBAL_COUNT = new AtomicInteger();
   private final Rotation rotation;

   public ItemInteraction(Item interact, Hand hand, Rotation rotation, boolean clientInteract) {
      super("ItemUseInteraction", interact, hand, clientInteract);
      this.rotation = rotation;
   }

   public ItemInteraction(Item interact, Hand hand, boolean clientInteract) {
      super("ItemUseInteraction", interact, hand, clientInteract);
      this.rotation = Managers.ROTATION.hasClientRotation() ? Managers.ROTATION.getClientRotation() : new Rotation(mc.player);
   }

   public ActionResult applyInteraction() {
      if (this.clientInteract && !mc.method_18854()) {
         Rotation playerRotation = new Rotation(mc.player);
         this.rotation.applyToPlayer();
         ActionResult result = mc.interactionManager.interactItem(mc.player, this.hand);
         playerRotation.applyToPlayer();
         return result;
      } else {
         this.sendSequencedPacket((id) -> new PlayerInteractItemC2SPacket(this.hand, id, this.rotation.getYaw(), this.rotation.getPitch()));
         return ActionResult.SUCCESS;
      }
   }
}
