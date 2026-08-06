package net.tidal.client.util.world;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.function.Predicate;
import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.function.BooleanBiFunction;
import net.minecraft.util.math.Box;
import net.minecraft.util.shape.VoxelShapes;
import org.jetbrains.annotations.Nullable;

public final class WorldUtil {
   public static List<Entity> collectEntitiesInBox(Box boundingBox) {
      return collectEntitiesInBox(Entity.class, boundingBox, (Predicate)null);
   }

   public static <T extends Entity> List<T> collectEntitiesInBox(Class<T> entityClass, Box box, @Nullable Predicate<? super Entity> predicate) {
      List<T> entities = Lists.newArrayList();

      for(Entity entity : MinecraftClient.getInstance().world.getEntities()) {
         if (entity != null && !entity.isRemoved() && entityClass.isAssignableFrom(entity.getClass()) && (predicate == null || predicate.test(entity)) && VoxelShapes.matchesAnywhere(VoxelShapes.cuboid(box), VoxelShapes.cuboid(entity.method_5829()), BooleanBiFunction.AND)) {
            entities.add(entity);
         }
      }

      return entities;
   }

   @Generated
   private WorldUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
