package net.tidal.client.impl.module.combat.anchor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.TreeSet;
import lombok.Generated;
import net.tidal.client.api.async.AsyncFeature;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.module.combat.AnchorAuraModule;
import net.tidal.client.util.entity.EntityUtil;
import net.tidal.eventbus.EventBus;
import net.tidal.eventbus.annotation.EventListener;

public class AnchorManager extends AsyncFeature<Collection<AnchorData>> {
   private final AnchorAuraModule module;
   private final AnchorScanner scanner;

   public AnchorManager(AnchorAuraModule module) {
      super("Anchors", new ArrayList());
      this.module = module;
      this.scanner = new AnchorScanner(module);
      EventBus.INSTANCE.subscribe(this);
   }

   @EventListener
   public void onTick_Pre(TickEvent.Pre event) {
      if (this.check()) {
         this.currentResult = null;
      } else {
         if (this.currentResult == null || this.currentResult.isDone()) {
            this.scanner.createSphere(mc.world, EntityUtil.getRoundedBlockPos(mc.player));
            this.scanner.createEntityLookup(mc.world, mc.player.method_33571());
            this.runAsync(() -> new TreeSet(this.scanner.getData()));
         }

      }
   }

   public boolean check() {
      if (this.checkNull()) {
         return true;
      } else {
         return !this.module.isEnabled();
      }
   }

   @Generated
   public AnchorAuraModule getModule() {
      return this.module;
   }

   @Generated
   public AnchorScanner getScanner() {
      return this.scanner;
   }
}
