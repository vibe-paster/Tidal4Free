package net.tidal.client.impl.module.combat.crystal;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EntityType;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.module.combat.AutoCrystalModule;
import net.tidal.client.impl.module.combat.util.MovementExtrapolation;
import net.tidal.client.impl.world.EntityState;
import net.tidal.client.impl.world.LivingEntityState;
import net.tidal.client.impl.world.explosion.ExplosionScanner;
import net.tidal.client.util.entity.PlayerUtil;

public abstract class CrystalEntityScanner extends ExplosionScanner {
   protected final AutoCrystalModule autoCrystal;
   protected final CrystalDataFactory factory;
   private final List<CrystalData<?>> crystalEntities = new CopyOnWriteArrayList();

   protected CrystalEntityScanner(AutoCrystalModule autoCrystal) {
      super(12.0F);
      this.autoCrystal = autoCrystal;
      this.factory = new CrystalDataFactory(autoCrystal);
   }

   public List<CrystalData<?>> scanCrystalEntities() {
      this.crystalEntities.clear();

      for(EntityState state : this.getEntities()) {
         if (state.isAlive() && state.getEntityType() == EntityType.END_CRYSTAL) {
            this.visitEndCrystal(state);
         }
      }

      return this.crystalEntities;
   }

   private void visitEndCrystal(EntityState crystal) {
      if (crystal.getAge() >= (Integer)this.autoCrystal.getTicksExisted().getValue()) {
         double breakDist = this.getLocalEntity().getEyePos().squaredDistanceTo(crystal.getPos());
         if (!(breakDist > (double)MathHelper.square((Float)this.autoCrystal.getBreakRange().getValue()))) {
            Vec3d localPos = this.getLocalEntity().getPos();
            Box localBox = this.getLocalEntity().getBoundingBox();
            float local = !PlayerUtil.isInSurvival(MinecraftClient.getInstance().player) ? 0.0F : this.getExplosionDamage(crystal.getPos(), localPos, localBox, (Boolean)this.autoCrystal.getIgnoreTerrain().getValue());

            for(LivingEntityState entity : this.getLivingEntities()) {
               if (!Managers.SOCIAL.isFriend(entity.getName()) && (entity.getTotalArmor() > 0 || (Boolean)this.autoCrystal.getTargetNakeds().getValue()) && this.autoCrystal.isValid(entity.getEntityType())) {
                  int ticks = (Integer)this.autoCrystal.getExtrapolateTicks().getValue();
                  Vec3d entityPos = ticks <= 0 ? entity.getPos() : MovementExtrapolation.extrapolatePosition(this, (box) -> this.getBlockCollisions(entity, box), entity.getVelocity(), entity.getBoundingBox(), ticks);
                  double entityDist = crystal.squaredDistanceTo(entityPos);
                  if (!(entityDist > (double)144.0F)) {
                     double dist = this.getLocalEntity().squaredDistanceTo(entityPos);
                     if (!(dist > (double)MathHelper.square((Float)this.autoCrystal.getTargetRange().getValue()))) {
                        Box boundingBox = entity.getDimensions().getBoxAt(entityPos);
                        float damage = this.getExplosionDamage(crystal.getPos(), entityPos, boundingBox, (Boolean)this.autoCrystal.getIgnoreTerrain().getValue());
                        this.crystalEntities.add(this.factory.createData(crystal, crystal.getPos(), entity, damage, local));
                     }
                  }
               }
            }

         }
      }
   }

   protected int getRadius() {
      return (int)Math.ceil((double)((Float)this.autoCrystal.getBreakRange().getValue() + 1.0F));
   }
}
