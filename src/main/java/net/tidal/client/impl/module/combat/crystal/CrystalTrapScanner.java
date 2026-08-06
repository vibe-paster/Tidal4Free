package net.tidal.client.impl.module.combat.crystal;

import java.util.EnumSet;
import java.util.Set;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.impl.mining.MiningData;
import net.tidal.client.impl.module.combat.AutoCrystalModule;
import net.tidal.client.impl.module.combat.trap.TrapLayer;
import net.tidal.client.impl.module.combat.trap.TrapPositionCalc;
import net.tidal.client.impl.module.combat.trap.TrapSpec;
import net.tidal.client.impl.module.combat.util.AsyncDamageUtil;
import net.tidal.client.impl.world.EntityState;
import net.tidal.client.impl.world.LivingEntityState;

public abstract class CrystalTrapScanner extends CrystalEntityScanner {
   private final TrapPositionCalc trapPositionCalc = new TrapPositionCalc();
   private static final EntityDimensions ITEM_DIMENSIONS = EntityDimensions.fixed(0.25F, 0.25F);
   private static final TrapSpec FEET_TRAP_SPEC;

   protected CrystalTrapScanner(AutoCrystalModule autoCrystal) {
      super(autoCrystal);
   }

   protected boolean isSurroundBreakPos(BlockPos blockPos, Vec3d crystalVec, PlayerEntity target, MiningData currentMine) {
      BlockPos minePos = currentMine.getBlockPos();
      LivingEntityState state = (LivingEntityState)this.getEntityById(target.method_5628());
      this.trapPositionCalc.calcTrap(state.getBoundingBox(), FEET_TRAP_SPEC);
      if (!this.trapPositionCalc.getTrapPositions().contains(minePos)) {
         return false;
      } else {
         if (currentMine.isDoneMining()) {
            float baseDamage = this.getAssumedDamage(minePos.toBottomCenterPos(), minePos, state);
            if (baseDamage < (Float)this.autoCrystal.getMinDamage().getValue()) {
               return false;
            }

            for(EntityState entityState : this.getOtherEntities((EntityState)null, new Box(minePos))) {
               if (entityState.getEntityType() == EntityType.ITEM && this.getExplosionDamage(crystalVec, entityState.getPos(), entityState.getBoundingBox(), false, Set.of(minePos)) >= 5.0F) {
                  return true;
               }
            }
         } else if (currentMine.isAlmostDone((Integer)this.autoCrystal.getPrePlace().getValue())) {
            Vec3d simPos = minePos.toBottomCenterPos();
            return this.getExplosionDamage(blockPos.up().toBottomCenterPos(), simPos, ITEM_DIMENSIONS.getBoxAt(simPos), false, Set.of(minePos)) >= 5.0F;
         }

         return false;
      }
   }

   protected float getAssumedDamage(Vec3d crystalVec, BlockPos ignore, LivingEntityState state) {
      return AsyncDamageUtil.getAssumedDamage(this.getExplosionDamage(crystalVec, state.getPos(), state.getBoundingBox(), (Boolean)this.autoCrystal.getIgnoreTerrain().getValue(), Set.of(ignore)), state);
   }

   static {
      FEET_TRAP_SPEC = TrapSpec.builder().layers(EnumSet.of(TrapLayer.FEET)).extendBody(false).extendFeet(false).build();
   }
}
