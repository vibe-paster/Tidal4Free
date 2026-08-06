package net.tidal.client.impl.rotation;

import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class RotationUtil {
   public static float[] getRotationsTo(Vec3d src, Vec3d dest) {
      float yaw = (float)(Math.toDegrees(Math.atan2(dest.subtract(src).z, dest.subtract(src).x)) - (double)90.0F);
      float pitch = (float)Math.toDegrees(-Math.atan2(dest.subtract(src).y, Math.hypot(dest.subtract(src).x, dest.subtract(src).z)));
      float playerYaw = MinecraftClient.getInstance().player.method_36454();
      float playerPitch = MinecraftClient.getInstance().player.method_36455();
      float yaw1 = playerYaw + MathHelper.wrapDegrees(yaw - playerYaw);
      float pitch1 = playerPitch + MathHelper.wrapDegrees(pitch - playerPitch);
      return new float[]{yaw1, MathHelper.clamp(pitch1, -90.0F, 90.0F)};
   }

   public static Vec3d getRotationVector(float yaw, float pitch) {
      float f = pitch * ((float)Math.PI / 180F);
      float g = -yaw * ((float)Math.PI / 180F);
      float h = MathHelper.cos(g);
      float i = MathHelper.sin(g);
      float j = MathHelper.cos(f);
      float k = MathHelper.sin(f);
      return new Vec3d((double)(i * j), (double)(-k), (double)(h * j));
   }

   @Generated
   private RotationUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
