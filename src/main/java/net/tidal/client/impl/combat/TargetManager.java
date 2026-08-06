package net.tidal.client.impl.combat;

import lombok.Generated;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.tidal.client.api.GenericFeature;
import net.tidal.client.impl.Managers;
import net.tidal.eventbus.EventBus;

public class TargetManager extends GenericFeature {
   private PlayerEntity target;

   public TargetManager() {
      super("Combat Target");
      EventBus.INSTANCE.subscribe(this);
   }

   public void clearTarget() {
      this.target = null;
   }

   public PlayerEntity setClosestTarget(float targetRange) {
      return this.target = this.getClosestTarget(targetRange);
   }

   public PlayerEntity getClosestTarget(float targetRange) {
      PlayerEntity best = null;
      double bestDist = Double.MAX_VALUE;

      for(PlayerEntity entity : mc.world.method_18456()) {
         if (entity != mc.player && entity.method_5805() && !entity.method_31481() && !Managers.SOCIAL.isFriend((Entity)entity)) {
            double dist = mc.player.method_5858(entity);
            if (!(dist > (double)MathHelper.square(targetRange)) && dist < bestDist) {
               best = entity;
               bestDist = dist;
            }
         }
      }

      return best;
   }

   public boolean hasTarget() {
      return this.target != null;
   }

   @Generated
   public PlayerEntity getTarget() {
      return this.target;
   }
}
