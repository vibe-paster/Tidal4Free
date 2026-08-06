package net.tidal.client.impl.rotation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class Rotation {
   private float yaw;
   private float pitch;

   public Rotation(float yaw, float pitch) {
      this.yaw = yaw;
      this.pitch = pitch;
   }

   public Rotation(Entity entity) {
      this(entity.getYaw(), entity.getPitch());
   }

   public Rotation add(Rotation other) {
      return new Rotation(this.yaw + other.yaw, this.pitch + other.pitch);
   }

   public Rotation subtract(Rotation other) {
      return new Rotation(this.yaw - other.yaw, this.pitch - other.pitch);
   }

   public Rotation multiply(float scale) {
      return new Rotation(this.yaw * scale, this.pitch * scale);
   }

   public void apply(Entity entity) {
      entity.setYaw(this.yaw);
      entity.setPitch(this.pitch);
   }

   public void applyToPlayer() {
      this.apply(MinecraftClient.getInstance().player);
   }

   public float[] getComponents() {
      return new float[]{this.yaw, this.pitch};
   }

   public static Rotation calculateNewRotation(Rotation prev, double dx, double dy) {
      double gcd = getGcd();
      Rotation delta = new Rotation((float)(dx * gcd * (double)0.15F), (float)(dy * gcd * (double)0.15F));
      Rotation newRot = prev.add(delta);
      newRot = newRot.withPitch(MathHelper.clamp(newRot.pitch, -90.0F, 90.0F));
      return newRot;
   }

   public static List<Rotation> approximateCursorDeltas(Rotation deltaRotation) {
      double gcd = getGcd() * (double)0.15F;
      double tx = (double)(-deltaRotation.getYaw()) / gcd;
      double ty = (double)(-deltaRotation.getPitch()) / gcd;
      List<Rotation> possibilities = new ArrayList();
      possibilities.add(calculateNewRotation(new Rotation(0.0F, 0.0F), Math.floor(tx), Math.floor(ty)));
      possibilities.add(calculateNewRotation(new Rotation(0.0F, 0.0F), Math.ceil(tx), Math.floor(ty)));
      possibilities.add(calculateNewRotation(new Rotation(0.0F, 0.0F), Math.ceil(tx), Math.ceil(ty)));
      possibilities.add(calculateNewRotation(new Rotation(0.0F, 0.0F), Math.floor(tx), Math.ceil(ty)));
      return possibilities;
   }

   public Rotation correctSensitivity(Rotation prev) {
      Rotation delta = this.closestDelta(prev);
      List<Rotation> options = approximateCursorDeltas(delta);
      return (Rotation)options.stream().min(Comparator.comparingDouble(this::fov)).orElse(this);
   }

   public Rotation smoothedTurn(Rotation target, double smoothness) {
      Rotation delta = target.closestDelta(this).multiply((float)smoothness);
      return this.add(delta);
   }

   public float fov(Rotation other) {
      Rotation delta = this.closestDelta(other);
      return (float)Math.sqrt((double)(delta.yaw * delta.yaw + delta.pitch * delta.pitch));
   }

   public Rotation closestDelta(Rotation other) {
      float dyaw = MathHelper.wrapDegrees(other.yaw - this.yaw);
      float dpitch = other.pitch - this.pitch;
      return new Rotation(dyaw, dpitch);
   }

   public Vec3d toForwardVector() {
      double yawRad = Math.toRadians((double)this.yaw);
      double pitchRad = Math.toRadians((double)this.pitch);
      return new Vec3d(Math.sin(-yawRad) * Math.cos(pitchRad), -Math.sin(pitchRad), Math.cos(-yawRad) * Math.cos(pitchRad));
   }

   public Rotation withYaw(float newYaw) {
      return new Rotation(newYaw, this.pitch);
   }

   public Rotation withPitch(float newPitch) {
      return new Rotation(this.yaw, newPitch);
   }

   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         Rotation rotation = (Rotation)o;
         return Float.compare(rotation.getYaw(), this.yaw) == 0 && Float.compare(rotation.getPitch(), this.pitch) == 0;
      } else {
         return false;
      }
   }

   private static double getGcd() {
      double sensitivity = (Double)MinecraftClient.getInstance().options.getMouseSensitivity().getValue() * 0.6 + 0.2;
      double scaled = sensitivity * sensitivity * sensitivity;
      return MinecraftClient.getInstance().options.getPerspective().isFirstPerson() && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().player.method_31550() ? scaled : scaled * (double)8.0F;
   }

   @Generated
   public float getYaw() {
      return this.yaw;
   }

   @Generated
   public float getPitch() {
      return this.pitch;
   }

   @Generated
   public void setYaw(float yaw) {
      this.yaw = yaw;
   }

   @Generated
   public void setPitch(float pitch) {
      this.pitch = pitch;
   }
}
