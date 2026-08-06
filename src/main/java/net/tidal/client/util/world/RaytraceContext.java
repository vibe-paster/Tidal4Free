package net.tidal.client.util.world;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public record RaytraceContext(Vec3d start, Vec3d end) {
   public RaycastContext getContextFromEntity(Entity entity) {
      return new RaycastContext(this.start, this.end, ShapeType.COLLIDER, FluidHandling.NONE, entity);
   }
}
