package net.tidal.client.impl.module.world.nuker;

import java.util.Collection;
import java.util.concurrent.ConcurrentSkipListSet;
import lombok.Generated;
import net.minecraft.util.math.BlockPos;
import net.tidal.client.api.async.AsyncFeature;
import net.tidal.client.impl.module.world.NukerModule;

public class NukeCalcManager extends AsyncFeature<Collection<BlockPos>> {
   private final NukeScanner scanner;

   public NukeCalcManager(NukeScanner scanner) {
      super("Nuclear bombs");
      this.scanner = scanner;
   }

   public void runCalc(NukerModule.ScanMode mode) {
      mode.scan(this.scanner, mc.world);
      this.runAsync(() -> new ConcurrentSkipListSet(this.scanner.scanAndGet()));
   }

   @Generated
   public NukeScanner getScanner() {
      return this.scanner;
   }
}
