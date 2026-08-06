package net.tidal.client.impl.render;

import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

public final class Interpolation {
   public static MatrixStack getCameraRotationMatrixStack() {
      MinecraftClient mc = MinecraftClient.getInstance();
      MatrixStack matrixStack = new MatrixStack();
      matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(mc.gameRenderer.getCamera().getPitch()));
      matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(mc.gameRenderer.getCamera().getYaw() + 180.0F));
      return matrixStack;
   }

   public static Vec3d getRenderPosition(Entity entity, float tickDelta) {
      return new Vec3d(MathHelper.lerp((double)tickDelta, entity.lastRenderX, entity.getX()), MathHelper.lerp((double)tickDelta, entity.lastRenderY, entity.getY()), MathHelper.lerp((double)tickDelta, entity.lastRenderZ, entity.getZ()));
   }

   public static Vec3d getRenderPosition(Vec3d pos, Vec3d lastPos, float tickDelta) {
      return pos.subtract(MathHelper.lerp((double)tickDelta, lastPos.x, pos.x), MathHelper.lerp((double)tickDelta, lastPos.y, pos.y), MathHelper.lerp((double)tickDelta, lastPos.z, pos.z));
   }

   public static Box getEntityRenderBox(Entity entity, float tickDelta) {
      Box box = entity.method_5829();
      Box lastBox = box.offset(entity.prevX - entity.getX(), entity.prevY - entity.getY(), entity.prevZ - entity.getZ());
      return getRenderBox(box, lastBox, tickDelta);
   }

   public static Box getRenderBox(Box box, Box lastBox, float tickDelta) {
      return new Box(MathHelper.lerp((double)tickDelta, lastBox.minX, box.minX), MathHelper.lerp((double)tickDelta, lastBox.minY, box.minY), MathHelper.lerp((double)tickDelta, lastBox.minZ, box.minZ), MathHelper.lerp((double)tickDelta, lastBox.maxX, box.maxX), MathHelper.lerp((double)tickDelta, lastBox.maxY, box.maxY), MathHelper.lerp((double)tickDelta, lastBox.maxZ, box.maxZ));
   }

   @Generated
   private Interpolation() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
