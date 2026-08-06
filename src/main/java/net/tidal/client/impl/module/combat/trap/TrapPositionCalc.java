package net.tidal.client.impl.module.combat.trap;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NavigableSet;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Collectors;
import lombok.Generated;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3i;
import net.tidal.client.impl.Managers;

public class TrapPositionCalc {
   private final Comparator<Vec3i> trapOrdering;
   private final ConcurrentNavigableMap<BlockPos, TrapLayer> trapPositions;

   public TrapPositionCalc() {
      this(Comparator.comparingInt(Vec3i::getY).thenComparingInt(Vec3i::getX).thenComparingInt(Vec3i::getZ));
   }

   public TrapPositionCalc(Comparator<Vec3i> trapOrdering) {
      this.trapOrdering = trapOrdering;
      this.trapPositions = new ConcurrentSkipListMap(trapOrdering);
   }

   public void calcTrap(Box boundingBox, TrapSpec trapSpec) {
      this.trapPositions.clear();
      Set<BlockPos> origin = (Set)BlockPos.stream(boundingBox).map(BlockPos::toImmutable).collect(Collectors.toCollection(HashSet::new));
      int feetY = (int)boundingBox.minY;
      int bodyY = feetY + 1;

      for(BlockPos blockPos : origin) {
         this.addCoreLayers(trapSpec, origin, blockPos, feetY, bodyY);
      }

      this.extendLayers(trapSpec, origin, feetY, bodyY);
   }

   private void addCoreLayers(TrapSpec trapSpec, Set<BlockPos> origin, BlockPos blockPos, int feetY, int bodyY) {
      EnumSet<TrapLayer> layers = trapSpec.getLayers();
      if (layers.contains(TrapLayer.FEET_INTERSECT) || layers.contains(TrapLayer.BODY_INTERSECT)) {
         for(BlockPos pos : origin) {
            int inY = pos.method_10264();
            if (feetY == inY) {
               this.trapPositions.put(pos, TrapLayer.FEET_INTERSECT);
            } else if (bodyY == inY) {
               this.trapPositions.put(pos, TrapLayer.BODY_INTERSECT);
            }
         }
      }

      int y = blockPos.method_10264();
      if (feetY == y) {
         if (layers.contains(TrapLayer.FEET)) {
            this.extendTrapAroundPos(blockPos, origin, TrapLayer.FEET, false);
         }

         if (layers.contains(TrapLayer.FLOOR)) {
            this.trapPositions.put(blockPos.down(), TrapLayer.FLOOR);
         }

         if (layers.contains(TrapLayer.CEILING)) {
            this.trapPositions.put(blockPos.up(trapSpec.isLowCeiling() ? 1 : 2), TrapLayer.CEILING);
         }
      }

      if (bodyY == y && layers.contains(TrapLayer.BODY)) {
         this.extendTrapAroundPos(blockPos, origin, TrapLayer.BODY, false);
      }

   }

   private void extendLayers(TrapSpec spec, Set<BlockPos> origin, int feetY, int bodyY) {
      for(BlockPos blockPos : this.trapPositions.keySet()) {
         if (!(Managers.MINING.getMiningProgress(blockPos) < 0.5F)) {
            int y = blockPos.method_10264();
            if (feetY == y && spec.isExtendFeet()) {
               this.extendTrapAroundPos(blockPos, origin, TrapLayer.EXTEND_FEET, true);
            } else if (bodyY == y && spec.isExtendBody()) {
               this.extendTrapAroundPos(blockPos, origin, TrapLayer.EXTEND_BODY, true);
            }
         }
      }

   }

   private void extendTrapAroundPos(BlockPos pos, Set<BlockPos> origin, TrapLayer trapLayer, boolean vertical) {
      for(Direction direction : Direction.values()) {
         if (vertical || !direction.getAxis().isVertical()) {
            BlockPos extend = pos.offset(direction);
            if (!origin.contains(extend)) {
               this.trapPositions.put(extend, trapLayer);
            }
         }
      }

   }

   public List<Map.Entry<BlockPos, TrapLayer>> entriesSortedByLayer(TrapLayer... layerOrder) {
      List<Map.Entry<BlockPos, TrapLayer>> list = new ArrayList(this.trapPositions.entrySet());
      if (layerOrder != null && layerOrder.length != 0) {
         EnumMap<TrapLayer, Integer> rank = new EnumMap(TrapLayer.class);

         for(int i = 0; i < layerOrder.length; ++i) {
            rank.put(layerOrder[i], i);
         }

         list.sort(Comparator.comparingInt((e) -> (Integer)rank.getOrDefault(e.getValue(), Integer.MAX_VALUE)).thenComparing(Map.Entry::getKey, this.trapOrdering));
         return list;
      } else {
         list.sort(Entry.comparingByKey(this.trapOrdering));
         return list;
      }
   }

   public TrapLayer getLayerType(BlockPos blockPos) {
      return (TrapLayer)this.trapPositions.get(blockPos);
   }

   public ConcurrentNavigableMap<BlockPos, TrapLayer> getTrapPositionLayers() {
      return this.trapPositions;
   }

   public NavigableSet<BlockPos> getTrapPositions() {
      return this.trapPositions.keySet();
   }

   @Generated
   public Comparator<Vec3i> getTrapOrdering() {
      return this.trapOrdering;
   }
}
