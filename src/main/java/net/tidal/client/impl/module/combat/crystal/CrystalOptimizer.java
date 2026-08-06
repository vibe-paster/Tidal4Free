package net.tidal.client.impl.module.combat.crystal;

import java.util.Set;
import java.util.concurrent.ConcurrentSkipListSet;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.tidal.client.api.LoggingFeature;
import net.tidal.client.impl.event.render.RenderEntityWorldEvent;
import net.tidal.eventbus.EventBus;
import net.tidal.eventbus.annotation.EventListener;

public class CrystalOptimizer extends LoggingFeature {
   private final Set<Integer> deadCrystals = new ConcurrentSkipListSet();

   public CrystalOptimizer() {
      super("Crystal Optimizer");
      EventBus.INSTANCE.subscribe(this);
   }

   @EventListener
   public void onRenderEntity(RenderEntityWorldEvent event) {
      if (event.getEntity() instanceof EndCrystalEntity && this.isDead(event.getEntity())) {
         event.cancel();
      }

   }

   public boolean isDead(Entity entity) {
      return this.deadCrystals.contains(entity.method_5628());
   }

   public void setDead(int id) {
      this.deadCrystals.add(id);
   }
}
