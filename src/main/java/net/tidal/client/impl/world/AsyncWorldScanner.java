package net.tidal.client.impl.world;

import java.util.Collection;
import java.util.List;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.impl.block.AsyncBlockScanner;

public abstract class AsyncWorldScanner extends AsyncBlockScanner implements AsyncEntityView {
   protected final AsyncEntityScanner entityScanner = new AsyncEntityScanner() {
      protected float getRadius() {
         return (float)AsyncWorldScanner.this.getRadius();
      }
   };

   public void createWorldLookup(ClientWorld world, ClientPlayerEntity player, boolean sphere) {
      this.createEntityLookup(world, player.method_33571());
      if (sphere) {
         this.createSphere(world, BlockPos.ofFloored(player.method_33571()));
      } else {
         this.createCube(world, BlockPos.ofFloored(player.method_33571()));
      }

   }

   public void createCube(ClientWorld world, BlockPos center) {
      super.createCube(world, center);
      this.createEntityLookup(world, center.toCenterPos());
   }

   public void createSphere(ClientWorld world, BlockPos center) {
      super.createSphere(world, center);
      this.createEntityLookup(world, center.toCenterPos());
   }

   public void createEntityLookup(ClientWorld world, Vec3d center) {
      this.entityScanner.createEntityLookup(world, center);
   }

   public LivingEntityState getLocalEntity() {
      return this.entityScanner.getLocalEntity();
   }

   public EntityState getEntityById(int id) {
      return this.entityScanner.getEntityById(id);
   }

   public List<EntityState> getOtherEntities(EntityState except, Box box) {
      return this.entityScanner.getOtherEntities(except, box);
   }

   public Collection<EntityState> getEntities() {
      return this.entityScanner.getEntities();
   }

   public Collection<LivingEntityState> getLivingEntities() {
      return this.entityScanner.getLivingEntities();
   }
}
