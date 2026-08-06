package net.tidal.client.impl.module.combat.anchor;

import java.util.Collection;
import java.util.Set;
import java.util.TreeSet;
import lombok.Generated;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.block.AsyncBlockState;
import net.tidal.client.impl.interact.InteractDirection;
import net.tidal.client.impl.module.combat.AnchorAuraModule;
import net.tidal.client.impl.module.combat.util.MovementExtrapolation;
import net.tidal.client.impl.module.world.AirPlaceModule;
import net.tidal.client.impl.world.AsyncWorldScanner;
import net.tidal.client.impl.world.EntityState;
import net.tidal.client.impl.world.LivingEntityState;
import net.tidal.client.impl.world.explosion.ExplosionTrace;

public class AnchorScanner extends AsyncWorldScanner {
   private final AnchorAuraModule module;
   private final Set<AnchorData> data = new TreeSet();

   protected void visit(BlockPos pos, AsyncBlockState state) {
      if (!this.checkBlocking(pos)) {
         double range = pos.method_19770(this.getLocalEntity().getPos());
         if (!(range > (double)MathHelper.square((Float)this.module.getAnchorRangeConfig().getValue()))) {
            BlockState blockState = this.method_8320(pos);
            Block block = blockState.method_26204();
            if (Managers.INTERACT.canPlaceBlock(pos, block) || !blockState.method_45474()) {
               if (blockState.method_45474() && !AirPlaceModule.INSTANCE.isEnabled()) {
                  Direction direction = InteractDirection.getInteractDirection(pos, this.module.isStrictDirection());
                  if (direction == null) {
                     return;
                  }
               }

               AnchorData positionData = new AnchorData(pos, System.currentTimeMillis());
               if (block == Blocks.RESPAWN_ANCHOR) {
                  positionData.setAnchor(true);
               } else if (!blockState.method_45474()) {
                  return;
               }

               float maxSelf = positionData.isAnchor() ? (Float)this.module.getMaxSelfBreak().getValue() : (Float)this.module.getMaxSelfPlace().getValue();
               float selfDamage = this.getDamage(pos, this.getLocalEntity().getEntity());
               if (!(selfDamage > maxSelf) && !(this.getLocalEntity().getTotalHealth() - selfDamage < 0.5F)) {
                  positionData.setSelfDamage(selfDamage);

                  for(LivingEntityState entityState : this.getLivingEntities()) {
                     Entity entity = entityState.getEntity();
                     if (entity instanceof PlayerEntity && entity != this.getLocalEntity().getEntity()) {
                        double targetRange = entity.squaredDistanceTo(this.getLocalEntity().getEntity());
                        if (!(targetRange > (double)MathHelper.square((Float)this.module.getRangeConfig().getValue()))) {
                           float damage = this.getDamage(pos, entity);
                           if (damage > positionData.getDamage() || damage > entityState.getTotalHealth()) {
                              positionData.setDamage(damage);
                              positionData.setTarget((PlayerEntity)entity);
                           }

                           if (damage > entityState.getTotalHealth()) {
                              positionData.setDamage(damage);
                              positionData.setTarget((PlayerEntity)entity);
                              break;
                           }
                        }
                     }
                  }

                  float minDamage = positionData.isAnchor() ? (Float)this.module.getMinBreakDamage().getValue() : (Float)this.module.getMinDamage().getValue();
                  if (positionData.getDamage() > minDamage) {
                     this.data.add(positionData);
                  }

               }
            }
         }
      }
   }

   protected int getRadius() {
      return (int)Math.ceil((double)(Float)this.module.getRangeConfig().getValue());
   }

   public Collection<AnchorData> getData() {
      this.data.clear();
      this.scanBlocks();
      return this.data;
   }

   public float getDamage(BlockPos pos, Entity entity) {
      int extrapolation = (Integer)this.module.getExtrapolateConfig().getValue();
      Vec3d extrapolatedPos = extrapolation <= 0 ? entity.getPos() : MovementExtrapolation.extrapolatePosition(this, (box) -> this.method_20812(entity, box), entity.getVelocity(), entity.method_5829(), extrapolation);
      Box boundingBox = entity.getDimensions(entity.getPose()).getBoxAt(extrapolatedPos);
      return ExplosionTrace.getDamageToPos(this, pos.toBottomCenterPos(), extrapolatedPos, boundingBox, 10.0F, (Boolean)this.module.getIgnoreTerrain().getValue(), Set.of(pos));
   }

   public boolean checkBlocking(BlockPos pos) {
      for(EntityState state : this.getOtherEntities((EntityState)null, new Box(pos))) {
         Entity entity = state.getEntity();
         if (!(entity instanceof ExperienceOrbEntity) && !(entity instanceof ItemEntity)) {
            return true;
         }
      }

      return false;
   }

   @Generated
   public AnchorScanner(AnchorAuraModule module) {
      this.module = module;
   }
}
