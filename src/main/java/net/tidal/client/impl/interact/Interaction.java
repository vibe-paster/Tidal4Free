package net.tidal.client.impl.interact;

import lombok.Generated;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.tidal.client.impl.network.NetworkHandler;

public abstract class Interaction<T> extends NetworkHandler {
   protected T interact;
   protected Hand hand;
   protected boolean clientInteract;
   private final long interactionTime;
   protected InteractStatus status;

   public Interaction(String name, T interact, Hand hand, boolean clientInteract) {
      super(name);
      this.status = InteractStatus.UNCONFIRMED;
      this.interact = interact;
      this.hand = hand;
      this.clientInteract = clientInteract;
      this.interactionTime = System.currentTimeMillis();
   }

   public Interaction(String name, Hand hand, boolean clientInteract) {
      super(name);
      this.status = InteractStatus.UNCONFIRMED;
      this.hand = hand;
      this.clientInteract = clientInteract;
      this.interactionTime = System.currentTimeMillis();
   }

   public abstract ActionResult applyInteraction();

   @Generated
   public T getInteract() {
      return this.interact;
   }

   @Generated
   public Hand getHand() {
      return this.hand;
   }

   @Generated
   public boolean isClientInteract() {
      return this.clientInteract;
   }

   @Generated
   public long getInteractionTime() {
      return this.interactionTime;
   }

   @Generated
   public InteractStatus getStatus() {
      return this.status;
   }

   @Generated
   public void setInteract(T interact) {
      this.interact = interact;
   }

   @Generated
   public void setHand(Hand hand) {
      this.hand = hand;
   }

   @Generated
   public void setClientInteract(boolean clientInteract) {
      this.clientInteract = clientInteract;
   }

   @Generated
   public void setStatus(InteractStatus status) {
      this.status = status;
   }
}
