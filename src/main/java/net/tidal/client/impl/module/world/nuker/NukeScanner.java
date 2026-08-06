package net.tidal.client.impl.module.world.nuker;

import java.util.Collection;
import java.util.Comparator;
import java.util.concurrent.ConcurrentSkipListSet;
import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.tidal.client.impl.block.AsyncBlockScanner;
import net.tidal.client.impl.block.AsyncBlockState;
import net.tidal.client.impl.module.world.NukerModule;

public class NukeScanner extends AsyncBlockScanner {
   private final NukerModule module;
   private final ConcurrentSkipListSet<BlockPos> result;

   public NukeScanner(NukerModule module) {
      this.module = module;
      this.result = new ConcurrentSkipListSet(Comparator.comparing((pos) -> -MinecraftClient.getInstance().player.method_5707(pos.toCenterPos())));
   }

   protected void visit(BlockPos pos, AsyncBlockState state) {
      if (this.module.isValid(pos, state.getBlockState())) {
         double dist = MinecraftClient.getInstance().player.method_5707(pos.toCenterPos());
         if (!(dist > (double)MathHelper.square(this.module.getRange()))) {
            this.result.add(pos);
         }
      }
   }

   public Collection<BlockPos> scanAndGet() {
      this.result.clear();
      this.scanBlocks();
      return this.result;
   }

   protected int getRadius() {
      return (int)Math.ceil((double)(this.module.getRange() + 1.0F));
   }

   @Generated
   public NukerModule getModule() {
      return this.module;
   }

   @Generated
   public ConcurrentSkipListSet<BlockPos> getResult() {
      return this.result;
   }
}
