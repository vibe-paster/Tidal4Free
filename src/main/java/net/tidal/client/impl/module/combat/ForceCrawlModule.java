package net.tidal.client.impl.module.combat;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.mining.MiningUtil;
import net.tidal.client.impl.module.world.SpeedMineModule;
import net.tidal.eventbus.annotation.EventListener;

public class ForceCrawlModule extends Toggleable {
   public ForceCrawlModule() {
      super("ForceCrawl", "Mines the block you're standing in using SpeedMine, then disables", GuiCategory.COMBAT);
   }

   @EventListener
   public void onTick(TickEvent.Pre event) {
      if (!this.checkNull()) {
         SpeedMineModule speedMine = SpeedMineModule.INSTANCE;
         if (speedMine.isEnabled()) {
            BlockPos pos = mc.player.method_24515();
            BlockState state = mc.world.method_8320(pos);
            if (!MiningUtil.canMineBlock(state)) {
               this.disable();
            } else {
               if (!speedMine.isMining(pos)) {
                  speedMine.startMining(pos, Direction.UP);
               }

            }
         }
      }
   }
}
