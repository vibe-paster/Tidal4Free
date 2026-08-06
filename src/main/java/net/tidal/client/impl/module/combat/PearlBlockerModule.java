package net.tidal.client.impl.module.combat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.network.EntitySpawnEvent;
import net.tidal.client.impl.event.network.PlayerUpdateEvent;
import net.tidal.client.impl.interact.InteractDirection;
import net.tidal.client.impl.module.impl.ObsidianPlacerModule;
import net.tidal.client.util.math.TrajectoryUtil;
import net.tidal.eventbus.annotation.EventListener;

public class PearlBlockerModule extends ObsidianPlacerModule {
   Config<Float> placeRange = (new NumberConfig.Builder("Range")).setMin(1.0F).setMax(6.0F).setDefaultValue(4.0F).setFormat("m").setDescription("Range to place blocks").build();
   Config<Float> placeDistance = (new NumberConfig.Builder("Distance")).setMin(1.0F).setMax(6.0F).setDefaultValue(1.5F).setFormat("m").setDescription("Range from the pearl to place the blocking position").build();
   Config<Integer> extrapolateTicks = (new NumberConfig.Builder("Extrapolate")).setMin(0).setDefaultValue(20).setMax(100).setFormat(" ticks").setDescription("The number of ticks ahead to predict pearl velocity").build();
   private final List<Integer> thrownPearls = new ArrayList();

   public PearlBlockerModule() {
      super("PearlBlocker", "Blocks thrown ender pearls", GuiCategory.COMBAT);
   }

   @EventListener
   public void onUpdate(PlayerUpdateEvent.Pre event) {
      if (!this.checkNull() && !this.thrownPearls.isEmpty()) {
         int obbySlot = this.findBestObbySlot();
         if (obbySlot != -1) {
            this.placements.clear();
            Iterator<Integer> iterator = this.thrownPearls.iterator();

            while(iterator.hasNext()) {
               Integer id = (Integer)iterator.next();
               Entity entity = mc.world.method_8469(id);
               if (entity != null && !entity.horizontalCollision) {
                  if (entity instanceof ProjectileEntity) {
                     ProjectileEntity projectile = (ProjectileEntity)entity;
                     Entity owner = projectile.method_24921();
                     if (owner == mc.player || owner != null && Managers.SOCIAL.isFriend(owner)) {
                        iterator.remove();
                        continue;
                     }
                  }

                  for(Vec3d vec : TrajectoryUtil.getPearlTrajectory(entity, (Integer)this.extrapolateTicks.getValue() * 2).reversed()) {
                     if (!(mc.player.method_5707(vec) > (double)MathHelper.square((Float)this.placeRange.getValue()))) {
                        BlockPos pos = BlockPos.ofFloored(vec);
                        Direction dir = InteractDirection.getInteractDirection(pos);
                        if (dir == null) {
                           for(Direction direction : Direction.values()) {
                              BlockPos offset = pos.offset(direction);
                              Direction helpingDir = InteractDirection.getInteractDirection(offset);
                              if (helpingDir != null) {
                                 this.placements.add(offset);
                                 break;
                              }
                           }
                        }

                        this.placements.add(pos);
                        break;
                     }
                  }
               } else {
                  iterator.remove();
               }
            }

            if (!this.placements.isEmpty() && Managers.INTERACT.startPlacement(obbySlot)) {
               for(BlockPos placement : this.placements) {
                  this.placeObby(placement);
               }

               Managers.INTERACT.endPlacement();
            }
         }
      }
   }

   @EventListener
   public void onEntitySpawn(EntitySpawnEvent event) {
      if (!this.checkNull()) {
         if (event.getType() == EntityType.ENDER_PEARL) {
            this.thrownPearls.add(event.getEntityId());
         }

      }
   }
}
