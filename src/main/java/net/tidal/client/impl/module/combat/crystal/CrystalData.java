package net.tidal.client.impl.module.combat.crystal;

import lombok.Generated;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.impl.render.animation.Animation;
import net.tidal.client.impl.world.LivingEntityState;

public class CrystalData<T> {
   private T value;
   private Vec3d crystalVec;
   private LivingEntityState target;
   private double damageToTarget;
   private double damageToPlayer;
   private final Animation animation = new Animation(true, 250.0F);

   public void copyFrom(CrystalData<T> crystalData) {
      this.crystalVec = crystalData.getCrystalVec();
      this.target = crystalData.getTarget();
      this.damageToTarget = crystalData.getDamageToTarget();
      this.damageToPlayer = crystalData.getDamageToPlayer();
   }

   @Generated
   public CrystalData(T value, Vec3d crystalVec, LivingEntityState target, double damageToTarget, double damageToPlayer) {
      this.value = value;
      this.crystalVec = crystalVec;
      this.target = target;
      this.damageToTarget = damageToTarget;
      this.damageToPlayer = damageToPlayer;
   }

   @Generated
   public T getValue() {
      return this.value;
   }

   @Generated
   public Vec3d getCrystalVec() {
      return this.crystalVec;
   }

   @Generated
   public LivingEntityState getTarget() {
      return this.target;
   }

   @Generated
   public double getDamageToTarget() {
      return this.damageToTarget;
   }

   @Generated
   public double getDamageToPlayer() {
      return this.damageToPlayer;
   }

   @Generated
   public Animation getAnimation() {
      return this.animation;
   }

   @Generated
   public void setValue(T value) {
      this.value = value;
   }

   @Generated
   public void setCrystalVec(Vec3d crystalVec) {
      this.crystalVec = crystalVec;
   }

   @Generated
   public void setTarget(LivingEntityState target) {
      this.target = target;
   }

   @Generated
   public void setDamageToTarget(double damageToTarget) {
      this.damageToTarget = damageToTarget;
   }

   @Generated
   public void setDamageToPlayer(double damageToPlayer) {
      this.damageToPlayer = damageToPlayer;
   }

   @Generated
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof CrystalData)) {
         return false;
      } else {
         CrystalData<?> other = (CrystalData)o;
         if (!other.canEqual(this)) {
            return false;
         } else {
            Object this$value = this.getValue();
            Object other$value = other.getValue();
            if (this$value == null) {
               if (other$value != null) {
                  return false;
               }
            } else if (!this$value.equals(other$value)) {
               return false;
            }

            Object this$crystalVec = this.getCrystalVec();
            Object other$crystalVec = other.getCrystalVec();
            if (this$crystalVec == null) {
               if (other$crystalVec != null) {
                  return false;
               }
            } else if (!this$crystalVec.equals(other$crystalVec)) {
               return false;
            }

            return true;
         }
      }
   }

   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof CrystalData;
   }

   @Generated
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $value = this.getValue();
      result = result * 59 + ($value == null ? 43 : $value.hashCode());
      Object $crystalVec = this.getCrystalVec();
      result = result * 59 + ($crystalVec == null ? 43 : $crystalVec.hashCode());
      return result;
   }

   @Generated
   public String toString() {
      String var10000 = String.valueOf(this.getValue());
      return "CrystalData(value=" + var10000 + ", crystalVec=" + String.valueOf(this.getCrystalVec()) + ", target=" + String.valueOf(this.getTarget()) + ", damageToTarget=" + this.getDamageToTarget() + ", damageToPlayer=" + this.getDamageToPlayer() + ", animation=" + String.valueOf(this.getAnimation()) + ")";
   }

   public static class Immediate<T> extends CrystalData<T> {
      private final String tag;

      public Immediate(String tag, T value, Vec3d crystalVec, LivingEntityState target, float damageToTarget, float damageToPlayer) {
         super(value, crystalVec, target, (double)damageToTarget, (double)damageToPlayer);
         this.tag = tag;
      }

      public Immediate(T value, Vec3d crystalVec, LivingEntityState target, float damageToTarget, float damageToPlayer) {
         this((String)null, value, crystalVec, target, damageToTarget, damageToPlayer);
      }

      @Generated
      public String getTag() {
         return this.tag;
      }
   }
}
