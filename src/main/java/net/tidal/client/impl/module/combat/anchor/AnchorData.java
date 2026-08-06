package net.tidal.client.impl.module.combat.anchor;

import lombok.Generated;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;

public class AnchorData implements Comparable<AnchorData> {
   private final BlockPos pos;
   private final Long time;
   private PlayerEntity target;
   private boolean anchor;
   private boolean placed;
   private float selfDamage;
   private float damage;

   public boolean isPlaced() {
      return !this.anchor ? false : this.placed;
   }

   public AnchorData copy() {
      AnchorData data = new AnchorData(this.pos, System.currentTimeMillis());
      data.setTarget(this.target);
      data.setAnchor(this.anchor);
      data.setPlaced(this.placed);
      data.setSelfDamage(this.selfDamage);
      data.setDamage(this.damage);
      return data;
   }

   public int compareTo(AnchorData o) {
      if (this.anchor != o.anchor) {
         return Boolean.compare(o.anchor, this.anchor);
      } else {
         return (double)Math.abs(o.damage - this.damage) < (double)1.0F ? Float.compare(this.selfDamage, o.selfDamage) : Float.compare(o.damage, this.damage);
      }
   }

   @Generated
   public BlockPos getPos() {
      return this.pos;
   }

   @Generated
   public Long getTime() {
      return this.time;
   }

   @Generated
   public PlayerEntity getTarget() {
      return this.target;
   }

   @Generated
   public boolean isAnchor() {
      return this.anchor;
   }

   @Generated
   public float getSelfDamage() {
      return this.selfDamage;
   }

   @Generated
   public float getDamage() {
      return this.damage;
   }

   @Generated
   public void setTarget(PlayerEntity target) {
      this.target = target;
   }

   @Generated
   public void setAnchor(boolean anchor) {
      this.anchor = anchor;
   }

   @Generated
   public void setPlaced(boolean placed) {
      this.placed = placed;
   }

   @Generated
   public void setSelfDamage(float selfDamage) {
      this.selfDamage = selfDamage;
   }

   @Generated
   public void setDamage(float damage) {
      this.damage = damage;
   }

   @Generated
   public AnchorData(BlockPos pos, Long time) {
      this.pos = pos;
      this.time = time;
   }
}
