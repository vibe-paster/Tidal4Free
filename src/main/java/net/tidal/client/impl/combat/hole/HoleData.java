package net.tidal.client.impl.combat.hole;

import java.util.Arrays;
import java.util.List;
import lombok.Generated;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.util.world.BlockUtil;

public class HoleData {
   private final HoleBlockType blockType;
   private final BlockPos[] holePos;

   public HoleData(boolean hasObsidian, boolean hasBedrock, BlockPos... holePos) {
      if (hasObsidian && hasBedrock) {
         this.blockType = HoleBlockType.MIXED;
      } else if (hasObsidian) {
         this.blockType = HoleBlockType.OBSIDIAN;
      } else if (hasBedrock) {
         this.blockType = HoleBlockType.BEDROCK;
      } else {
         this.blockType = HoleBlockType.OBSIDIAN;
      }

      this.holePos = holePos;
   }

   public boolean checkRange(Vec3d pos, float range) {
      return this.squaredDistanceTo(pos) > (double)MathHelper.square(range);
   }

   public double squaredDistanceTo(Entity entity) {
      return this.squaredDistanceTo(entity.getPos());
   }

   public double squaredDistanceTo(Vec3d pos) {
      return pos.squaredDistanceTo(this.getBoundingBox((double)1.0F).getCenter());
   }

   public Box getBoundingBox(double height) {
      return BlockUtil.getBoundingBox(List.of(this.holePos), height);
   }

   @Generated
   public HoleBlockType getBlockType() {
      return this.blockType;
   }

   @Generated
   public BlockPos[] getHolePos() {
      return this.holePos;
   }

   @Generated
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof HoleData)) {
         return false;
      } else {
         HoleData other = (HoleData)o;
         if (!other.canEqual(this)) {
            return false;
         } else {
            Object this$blockType = this.getBlockType();
            Object other$blockType = other.getBlockType();
            if (this$blockType == null) {
               if (other$blockType != null) {
                  return false;
               }
            } else if (!this$blockType.equals(other$blockType)) {
               return false;
            }

            if (!Arrays.deepEquals(this.getHolePos(), other.getHolePos())) {
               return false;
            } else {
               return true;
            }
         }
      }
   }

   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof HoleData;
   }

   @Generated
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $blockType = this.getBlockType();
      result = result * 59 + ($blockType == null ? 43 : $blockType.hashCode());
      result = result * 59 + Arrays.deepHashCode(this.getHolePos());
      return result;
   }

   @Generated
   public String toString() {
      String var10000 = String.valueOf(this.getBlockType());
      return "HoleData(blockType=" + var10000 + ", holePos=" + Arrays.deepToString(this.getHolePos()) + ")";
   }
}
