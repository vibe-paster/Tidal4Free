package net.tidal.client.util.world;

import java.util.Optional;
import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.tidal.client.impl.module.render.FreecamModule;
import net.tidal.client.impl.rotation.RotationUtil;

public final class RaytraceUtil {
   public static HitResult raycast(Entity viewEntity, double reach, Vec3d position, float[] angles) {
      return (HitResult)Optional.ofNullable(raycastFromEntity(viewEntity, reach, position, angles)).orElseGet(() -> raycast(reach, position, angles));
   }

   public static HitResult raycast(double reach, Vec3d position, float[] angles) {
      Vec3d rotationVector = RotationUtil.getRotationVector(angles[0], angles[1]);
      return MinecraftClient.getInstance().world.method_17742(new RaycastContext(position, position.add(rotationVector.x * reach, rotationVector.y * reach, rotationVector.z * reach), ShapeType.COLLIDER, FluidHandling.NONE, MinecraftClient.getInstance().player));
   }

   public static HitResult raycastFromCamera(double reach) {
      Camera view = MinecraftClient.getInstance().gameRenderer.getCamera();
      Vec3d viewPos = FreecamModule.INSTANCE.isEnabled() ? FreecamModule.INSTANCE.getPosition() : view.getPos();
      float[] viewRot = FreecamModule.INSTANCE.isEnabled() ? new float[]{FreecamModule.INSTANCE.getYaw(), FreecamModule.INSTANCE.getPitch()} : new float[]{view.getYaw(), view.getPitch()};
      return raycastFromEntity(view.getFocusedEntity(), reach, viewPos, viewRot);
   }

   public static HitResult raycastFromEntity(Entity viewEntity, double reach, Vec3d position, float[] angles) {
      Vec3d vec3d2 = RotationUtil.getRotationVector(angles[0], angles[1]);
      Vec3d vec3d3 = position.add(vec3d2.x * reach, vec3d2.y * reach, vec3d2.z * reach);
      Box box = Box.of(position, (double)0.0F, (double)0.0F, (double)0.0F).stretch(vec3d2.multiply(reach)).expand((double)1.0F, (double)1.0F, (double)1.0F);
      return ProjectileUtil.raycast(viewEntity, position, vec3d3, box, (entity) -> !entity.isSpectator() && entity.canHit(), reach * reach);
   }

   public static boolean canSee(Vec3d toSee, Entity entity) {
      RaycastContext context = new RaycastContext(entity.getEyePos(), toSee, ShapeType.COLLIDER, FluidHandling.NONE, entity);
      return MinecraftClient.getInstance().world.method_17742(context).method_17783() == Type.MISS;
   }

   @Generated
   private RaytraceUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
