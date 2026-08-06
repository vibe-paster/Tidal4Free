package net.tidal.client.impl.world.explosion;

import java.util.Set;
import lombok.Generated;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.impl.world.AsyncWorldScanner;

public abstract class ExplosionScanner extends AsyncWorldScanner {
   private final float explosionPower;

   public float getExplosionDamage(Vec3d pos, Vec3d entityPos, Box boundingBox, boolean ignoreTerrain) {
      return ExplosionTrace.getDamageToPos(this, pos, entityPos, boundingBox, this.explosionPower, ignoreTerrain);
   }

   public float getExplosionDamage(Vec3d pos, Vec3d entityPos, Box boundingBox, boolean ignoreTerrain, Set<BlockPos> ignoredBlocks) {
      return ExplosionTrace.getDamageToPos(this, pos, entityPos, boundingBox, this.explosionPower, ignoreTerrain, ignoredBlocks);
   }

   @Generated
   public ExplosionScanner(float explosionPower) {
      this.explosionPower = explosionPower;
   }
}
