package net.tidal.client.impl.combat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import net.tidal.client.api.async.AsyncFeature;
import net.tidal.client.impl.combat.hole.HoleData;
import net.tidal.client.impl.combat.hole.HoleScanner;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.module.combat.FillerModule;
import net.tidal.client.impl.module.render.HoleESPModule;
import net.tidal.client.util.entity.EntityUtil;
import net.tidal.eventbus.EventBus;
import net.tidal.eventbus.annotation.EventListener;

public class SafeHoleManager extends AsyncFeature<Collection<HoleData>> {
   private final HoleScanner scanner = new HoleScanner();

   public SafeHoleManager() {
      super("Holes", new ArrayList());
      EventBus.INSTANCE.subscribe(this);
   }

   @EventListener
   public void onTick(TickEvent.Post event) {
      if (!this.checkNull()) {
         if (!HoleESPModule.INSTANCE.isEnabled() && !FillerModule.INSTANCE.isEnabled()) {
            this.currentResult = null;
         } else {
            if (this.currentResult == null || this.currentResult.isDone()) {
               this.scanner.createCube(mc.world, EntityUtil.getRoundedBlockPos(mc.player));
               HoleScanner var10001 = this.scanner;
               Objects.requireNonNull(var10001);
               this.runAsync(var10001::scanHoles);
            }

         }
      }
   }
}
