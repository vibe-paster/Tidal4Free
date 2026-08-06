package net.tidal.client.impl.module.combat.crystal;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.block.AsyncBlockState;
import net.tidal.client.impl.mining.MiningData;
import net.tidal.client.impl.module.combat.AutoCrystalModule;
import net.tidal.client.impl.module.combat.util.MovementExtrapolation;
import net.tidal.client.impl.module.world.SpeedMineModule;
import net.tidal.client.impl.world.EntityState;
import net.tidal.client.impl.world.LivingEntityState;
import net.tidal.client.util.entity.PlayerUtil;
import net.tidal.client.util.world.RaytraceUtil;

public class CrystalBaseScanner extends CrystalCevScanner {
   private final List<CrystalData<?>> crystalBases = new CopyOnWriteArrayList();

   public CrystalBaseScanner(AutoCrystalModule autoCrystal) {
      super(autoCrystal);
   }

   protected void visit(BlockPos pos, AsyncBlockState asyncState) {
      Box crystalBB = this.autoCrystal.getCrystalBox(pos.up());
      if (!this.hasEntityBlockingCrystal(crystalBB)) {
         double placeDist = this.getLocalEntity().getEyePos().squaredDistanceTo(pos.toCenterPos());
         if ((Boolean)this.autoCrystal.getIgnoreTerrain().getValue() || !(placeDist > (double)MathHelper.square((Float)this.autoCrystal.getPlaceTrace().getValue())) || RaytraceUtil.canSee(new Vec3d(pos.up()), this.getLocalEntity().getEntity())) {
            if (!(placeDist > (double)MathHelper.square((Float)this.autoCrystal.getPlaceRange().getValue()))) {
               Vec3d explosionCenter = pos.toBottomCenterPos().add((double)0.0F, (double)1.0F, (double)0.0F);
               Vec3d localPos = this.getLocalEntity().getPos();
               Box localBox = this.getLocalEntity().getBoundingBox();
               float local = !PlayerUtil.isInSurvival(MinecraftClient.getInstance().player) ? 0.0F : this.getExplosionDamage(explosionCenter, localPos, localBox, (Boolean)this.autoCrystal.getIgnoreTerrain().getValue());

               for(LivingEntityState entity : this.getLivingEntities()) {
                  if (!Managers.SOCIAL.isFriend(entity.getName()) && (entity.getTotalArmor() > 0 || (Boolean)this.autoCrystal.getTargetNakeds().getValue()) && this.autoCrystal.isValid(entity.getEntityType())) {
                     int ticks = (Integer)this.autoCrystal.getExtrapolateTicks().getValue();
                     Vec3d entityPos = ticks <= 0 ? entity.getPos() : MovementExtrapolation.extrapolatePosition(this, (box) -> this.getBlockCollisions(entity, box), entity.getVelocity(), entity.getBoundingBox(), ticks);
                     double blockDist = explosionCenter.squaredDistanceTo(entityPos);
                     if (!(blockDist > (double)144.0F)) {
                        double dist = this.getLocalEntity().squaredDistanceTo(entityPos);
                        if (!(dist > (double)MathHelper.square((Float)this.autoCrystal.getTargetRange().getValue()))) {
                           Box boundingBox = entity.getDimensions().getBoxAt(entityPos);
                           float damage = this.getExplosionDamage(explosionCenter, entityPos, boundingBox, (Boolean)this.autoCrystal.getIgnoreTerrain().getValue());
                           this.crystalBases.add(this.factory.createData(pos, explosionCenter, entity, damage, local, () -> this.getImmediateTag(pos, explosionCenter)));
                        }
                     }
                  }
               }

            }
         }
      }
   }

   protected int getRadius() {
      return (int)Math.ceil((double)(Float)this.autoCrystal.getTargetRange().getValue());
   }

   public List<CrystalData<?>> scanCrystalBases() {
      this.crystalBases.clear();
      this.scanBlocks();
      return this.crystalBases;
   }

   private boolean hasEntityBlockingCrystal(Box box) {
      for(EntityState entity1 : this.getOtherEntities((EntityState)null, box)) {
         if (!this.autoCrystal.canIgnoreEntity(entity1.getEntityType(), false)) {
            return true;
         }
      }

      return false;
   }

   private String getImmediateTag(BlockPos pos, Vec3d crystalVec) {
      if (!SpeedMineModule.INSTANCE.isUsedByAutoMine()) {
         return null;
      } else {
         PlayerEntity target = Managers.TARGETING.getTarget();
         MiningData currentMine = SpeedMineModule.INSTANCE.getMainMiningBlock();
         if (target != null && currentMine != null) {
            if ((Boolean)this.autoCrystal.getTargetItems().getValue() && this.isSurroundBreakPos(pos, crystalVec, target, currentMine)) {
               return "AS";
            } else {
               return (Boolean)this.autoCrystal.getCevBreak().getValue() && this.isCevBreakerPos(pos, target, currentMine) ? "Cev" : null;
            }
         } else {
            return null;
         }
      }
   }
}
