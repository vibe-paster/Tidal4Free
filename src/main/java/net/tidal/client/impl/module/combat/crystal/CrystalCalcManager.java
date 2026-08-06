package net.tidal.client.impl.module.combat.crystal;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.tidal.client.api.async.AsyncFeature;
import net.tidal.client.impl.module.combat.AutoCrystalModule;
import net.tidal.client.impl.world.EntityState;

public class CrystalCalcManager extends AsyncFeature<Collection<CrystalData<?>>> {
   private final AutoCrystalModule autoCrystalModule;
   private final CrystalBaseScanner baseScanner;

   public CrystalCalcManager(AutoCrystalModule autoCrystalModule) {
      super("End Crystals", new ArrayList());
      this.autoCrystalModule = autoCrystalModule;
      this.baseScanner = new CrystalBaseScanner(autoCrystalModule);
   }

   public void runCalc() {
      if (this.currentResult == null || this.currentResult.isDone()) {
         this.baseScanner.createWorldLookup(mc.world, mc.player, true);
         this.runAsync(() -> {
            List<CrystalData<?>> crystalData = new ArrayList();
            crystalData.addAll(this.baseScanner.scanCrystalBases());
            crystalData.addAll(this.baseScanner.scanCrystalEntities());
            return crystalData;
         });
      }

   }

   public List<CrystalData<BlockPos>> getBaseResults() {
      return ((Collection)this.getResults()).stream().filter((d) -> d.getValue() instanceof BlockPos).map((d) -> d).toList();
   }

   public List<CrystalData<BlockPos>> getBasePlacements() {
      return this.getBaseResults().stream().filter((d) -> this.autoCrystalModule.canUseOnBlock((BlockPos)d.getValue())).toList();
   }

   public List<CrystalData<EntityState>> getEntityResults() {
      return ((Collection)this.getResults()).stream().filter((d) -> d.getValue() instanceof EntityState).map((d) -> d).toList();
   }
}
