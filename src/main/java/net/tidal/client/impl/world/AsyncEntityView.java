package net.tidal.client.impl.world;

import java.util.Collection;
import net.minecraft.util.math.Box;

public interface AsyncEntityView {
   LivingEntityState getLocalEntity();

   EntityState getEntityById(int var1);

   Collection<EntityState> getOtherEntities(EntityState var1, Box var2);

   Collection<EntityState> getEntities();

   Collection<LivingEntityState> getLivingEntities();
}
