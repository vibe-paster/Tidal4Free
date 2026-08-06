package net.tidal.client.impl.combat.hole;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction.Type;
import net.tidal.client.impl.block.AsyncBlockScanner;
import net.tidal.client.impl.block.AsyncBlockState;
import net.tidal.client.impl.module.combat.FillerModule;
import net.tidal.client.impl.module.render.HoleESPModule;
import net.tidal.client.util.world.BlockUtil;

public class HoleScanner extends AsyncBlockScanner {
   private final Set<BlockPos> visited = new ConcurrentSkipListSet();
   private final List<HoleData> safeHoles = new CopyOnWriteArrayList();

   protected void visit(BlockPos pos, AsyncBlockState asyncState) {
      BlockState state = asyncState.getBlockState();
      if (state.method_45474() && this.method_8320(pos.up()).method_45474() && this.method_8320(pos.up(2)).method_45474()) {
         if (!this.method_8320(pos.down()).method_45474() && !this.visited.contains(pos)) {
            boolean scanDoubleHoles = HoleESPModule.INSTANCE.shouldGetDoubles() || FillerModule.INSTANCE.shouldGetDoubles();
            boolean scanQuadHoles = HoleESPModule.INSTANCE.shouldGetQuads();
            if (!scanQuadHoles || !this.scanQuadHole(pos)) {
               if (!scanDoubleHoles || !this.scanDoubleHole(pos, Direction.EAST) && !this.scanDoubleHole(pos, Direction.SOUTH)) {
                  this.scanSingleHole(pos);
               }
            }
         }
      }
   }

   protected int getRadius() {
      return Math.max(10, (int)Math.ceil((double)(HoleESPModule.INSTANCE.getRange() + 1.0F)));
   }

   public List<HoleData> scanHoles() {
      this.visited.clear();
      this.safeHoles.clear();
      this.scanBlocks();
      return this.safeHoles;
   }

   private void scanSingleHole(BlockPos pos) {
      boolean hasBedrock = false;
      boolean hasObsidian = false;

      for(Direction dir : Type.HORIZONTAL) {
         BlockState side = this.method_8320(pos.offset(dir));
         if (BlockUtil.isUnbreakable(side)) {
            hasBedrock = true;
         } else {
            if (!BlockUtil.isExplosionResistant(side)) {
               return;
            }

            hasObsidian = true;
         }
      }

      this.visited.add(pos);
      this.safeHoles.add(new HoleData(hasObsidian, hasBedrock, new BlockPos[]{pos}));
   }

   private boolean scanDoubleHole(BlockPos pos, Direction axisDir) {
      boolean hasBedrock = false;
      boolean hasObsidian = false;
      BlockPos otherPos = pos.offset(axisDir);
      if (this.method_8320(otherPos).method_45474() && !this.method_8320(otherPos.down()).method_45474()) {
         for(BlockPos checkPos : new BlockPos[]{pos, otherPos}) {
            if (!this.visited.contains(checkPos)) {
               for(Direction dir : Type.HORIZONTAL) {
                  BlockPos sidePos = checkPos.offset(dir);
                  BlockState side = this.method_8320(sidePos);
                  if (!sidePos.equals(pos) && !sidePos.equals(otherPos)) {
                     if (BlockUtil.isUnbreakable(side)) {
                        hasBedrock = true;
                     } else {
                        if (!BlockUtil.isExplosionResistant(side)) {
                           return false;
                        }

                        hasObsidian = true;
                     }
                  }
               }
            }
         }

         this.visited.add(pos);
         this.visited.add(otherPos);
         this.safeHoles.add(new HoleData(hasObsidian, hasBedrock, new BlockPos[]{pos, otherPos}));
         return true;
      } else {
         return false;
      }
   }

   private boolean scanQuadHole(BlockPos pos) {
      boolean hasBedrock = false;
      boolean hasObsidian = false;
      BlockPos east = pos.east();
      BlockPos south = pos.south();
      BlockPos southeast = pos.add(1, 0, 1);

      for(BlockPos checkPos : new BlockPos[]{pos, east, south, southeast}) {
         if (!this.method_8320(checkPos).method_45474() || this.method_8320(checkPos.down()).method_45474()) {
            return false;
         }
      }

      Set<BlockPos> holeBlocks = Set.of(pos, east, south, southeast);
      BlockPos[] wallPositions = new BlockPos[]{pos.north(), east.north(), south.south(), southeast.south(), pos.west(), south.west(), east.east(), southeast.east()};

      for(BlockPos wallPos : wallPositions) {
         if (!holeBlocks.contains(wallPos)) {
            BlockState wallState = this.method_8320(wallPos);
            if (BlockUtil.isUnbreakable(wallState)) {
               hasBedrock = true;
            } else {
               if (!BlockUtil.isExplosionResistant(wallState)) {
                  return false;
               }

               hasObsidian = true;
            }
         }
      }

      this.visited.add(pos);
      this.visited.add(east);
      this.visited.add(south);
      this.visited.add(southeast);
      this.safeHoles.add(new HoleData(hasObsidian, hasBedrock, new BlockPos[]{pos, east, south, southeast}));
      return true;
   }
}
