package net.tidal.client.impl.world;

import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class EntityState {
   private final String name;
   private final int id;
   private final EntityType<?> entityType;
   private final Vec3d pos;
   private final Vec3d eyePos;
   private final Vec3d velocity;
   private final Box boundingBox;
   private final EntityDimensions dimensions;
   private final boolean alive;
   private final boolean descending;
   private final int age;

   public EntityState(Entity entity) {
      this.name = entity.method_5477().getString();
      this.id = entity.method_5628();
      this.entityType = entity.getType();
      this.pos = entity.getPos();
      this.eyePos = entity.getEyePos();
      this.velocity = new Vec3d(entity.getX() - entity.prevX, entity.getY() - entity.prevY, entity.getZ() - entity.prevZ);
      this.boundingBox = entity.method_5829();
      this.dimensions = entity.getDimensions(entity.getPose());
      this.alive = entity.isAlive();
      this.descending = entity.isDescending();
      this.age = entity.age;
   }

   public double getX() {
      return this.pos.method_10216();
   }

   public double getY() {
      return this.pos.method_10214();
   }

   public double getZ() {
      return this.pos.method_10215();
   }

   public BlockPos getBlockPos() {
      return BlockPos.ofFloored(this.pos);
   }

   public double squaredDistanceTo(Vec3d pos) {
      return this.pos.squaredDistanceTo(pos);
   }

   public Entity getEntity() {
      return MinecraftClient.getInstance().world.method_8469(this.id);
   }

   public boolean isDead() {
      return this.getEntity() == null || !this.alive;
   }

   @Generated
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof EntityState)) {
         return false;
      } else {
         EntityState other = (EntityState)o;
         if (!other.canEqual(this)) {
            return false;
         } else if (this.getId() != other.getId()) {
            return false;
         } else if (this.isAlive() != other.isAlive()) {
            return false;
         } else if (this.isDescending() != other.isDescending()) {
            return false;
         } else if (this.getAge() != other.getAge()) {
            return false;
         } else {
            Object this$name = this.getName();
            Object other$name = other.getName();
            if (this$name == null) {
               if (other$name != null) {
                  return false;
               }
            } else if (!this$name.equals(other$name)) {
               return false;
            }

            Object this$entityType = this.getEntityType();
            Object other$entityType = other.getEntityType();
            if (this$entityType == null) {
               if (other$entityType != null) {
                  return false;
               }
            } else if (!this$entityType.equals(other$entityType)) {
               return false;
            }

            Object this$pos = this.getPos();
            Object other$pos = other.getPos();
            if (this$pos == null) {
               if (other$pos != null) {
                  return false;
               }
            } else if (!this$pos.equals(other$pos)) {
               return false;
            }

            Object this$eyePos = this.getEyePos();
            Object other$eyePos = other.getEyePos();
            if (this$eyePos == null) {
               if (other$eyePos != null) {
                  return false;
               }
            } else if (!this$eyePos.equals(other$eyePos)) {
               return false;
            }

            Object this$velocity = this.getVelocity();
            Object other$velocity = other.getVelocity();
            if (this$velocity == null) {
               if (other$velocity != null) {
                  return false;
               }
            } else if (!this$velocity.equals(other$velocity)) {
               return false;
            }

            Object this$boundingBox = this.getBoundingBox();
            Object other$boundingBox = other.getBoundingBox();
            if (this$boundingBox == null) {
               if (other$boundingBox != null) {
                  return false;
               }
            } else if (!this$boundingBox.equals(other$boundingBox)) {
               return false;
            }

            Object this$dimensions = this.getDimensions();
            Object other$dimensions = other.getDimensions();
            if (this$dimensions == null) {
               if (other$dimensions != null) {
                  return false;
               }
            } else if (!this$dimensions.equals(other$dimensions)) {
               return false;
            }

            return true;
         }
      }
   }

   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof EntityState;
   }

   @Generated
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getId();
      result = result * 59 + (this.isAlive() ? 79 : 97);
      result = result * 59 + (this.isDescending() ? 79 : 97);
      result = result * 59 + this.getAge();
      Object $name = this.getName();
      result = result * 59 + ($name == null ? 43 : $name.hashCode());
      Object $entityType = this.getEntityType();
      result = result * 59 + ($entityType == null ? 43 : $entityType.hashCode());
      Object $pos = this.getPos();
      result = result * 59 + ($pos == null ? 43 : $pos.hashCode());
      Object $eyePos = this.getEyePos();
      result = result * 59 + ($eyePos == null ? 43 : $eyePos.hashCode());
      Object $velocity = this.getVelocity();
      result = result * 59 + ($velocity == null ? 43 : $velocity.hashCode());
      Object $boundingBox = this.getBoundingBox();
      result = result * 59 + ($boundingBox == null ? 43 : $boundingBox.hashCode());
      Object $dimensions = this.getDimensions();
      result = result * 59 + ($dimensions == null ? 43 : $dimensions.hashCode());
      return result;
   }

   @Generated
   public String toString() {
      String var10000 = this.getName();
      return "EntityState(name=" + var10000 + ", id=" + this.getId() + ", entityType=" + String.valueOf(this.getEntityType()) + ", pos=" + String.valueOf(this.getPos()) + ", eyePos=" + String.valueOf(this.getEyePos()) + ", velocity=" + String.valueOf(this.getVelocity()) + ", boundingBox=" + String.valueOf(this.getBoundingBox()) + ", dimensions=" + String.valueOf(this.getDimensions()) + ", alive=" + this.isAlive() + ", descending=" + this.isDescending() + ", age=" + this.getAge() + ")";
   }

   @Generated
   public String getName() {
      return this.name;
   }

   @Generated
   public int getId() {
      return this.id;
   }

   @Generated
   public EntityType<?> getEntityType() {
      return this.entityType;
   }

   @Generated
   public Vec3d getPos() {
      return this.pos;
   }

   @Generated
   public Vec3d getEyePos() {
      return this.eyePos;
   }

   @Generated
   public Vec3d getVelocity() {
      return this.velocity;
   }

   @Generated
   public Box getBoundingBox() {
      return this.boundingBox;
   }

   @Generated
   public EntityDimensions getDimensions() {
      return this.dimensions;
   }

   @Generated
   public boolean isAlive() {
      return this.alive;
   }

   @Generated
   public boolean isDescending() {
      return this.descending;
   }

   @Generated
   public int getAge() {
      return this.age;
   }
}
