package net.tidal.client.impl.world;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EntityView;

public abstract class AsyncEntityScanner implements AsyncEntityView {
   protected LivingEntityState localEntity;
   protected final ConcurrentMap<Integer, EntityState> entities = new ConcurrentHashMap();

   public void createEntityLookup(EntityView world, Vec3d c) {
      this.clearEntityLookup();
      float r2 = this.getRadius() * this.getRadius();
      Box box = new Box(c.x - (double)this.getRadius(), c.y - (double)this.getRadius(), c.z - (double)this.getRadius(), c.x + (double)this.getRadius(), c.y + (double)this.getRadius(), c.z + (double)this.getRadius());
      LivingEntity localPlayer = MinecraftClient.getInstance().player;

      for(Entity entity : world.getOtherEntities(localPlayer, box, (e) -> e.squaredDistanceTo(c) <= (double)r2)) {
         this.addEntityLookup(entity);
      }

      this.localEntity = new LivingEntityState(localPlayer);
   }

   public void addEntityLookup(Entity entity) {
      ConcurrentMap var10000 = this.entities;
      Integer var10001 = entity.method_5628();
      Object var10002;
      if (entity instanceof LivingEntity livingEntity) {
         var10002 = new LivingEntityState(livingEntity);
      } else {
         var10002 = new EntityState(entity);
      }

      var10000.put(var10001, var10002);
   }

   public void clearEntityLookup() {
      this.entities.clear();
   }

   public LivingEntityState getLocalEntity() {
      return this.localEntity;
   }

   public EntityState getEntityById(int id) {
      return (EntityState)this.entities.get(id);
   }

   public List<EntityState> getOtherEntities(EntityState except, Box box) {
      List<EntityState> otherEntities = new CopyOnWriteArrayList();

      for(EntityState state : this.getEntities()) {
         if (!state.equals(except) && state.getBoundingBox().intersects(box)) {
            otherEntities.add(state);
         }
      }

      return otherEntities;
   }

   public Collection<EntityState> getEntities() {
      return this.entities.values();
   }

   public Collection<LivingEntityState> getLivingEntities() {
      return this.getEntities().stream().filter((e) -> e instanceof LivingEntityState).map((e) -> (LivingEntityState)e).toList();
   }

   protected abstract float getRadius();
}
