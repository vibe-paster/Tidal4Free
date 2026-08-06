package net.tidal.client.impl.mining;

import lombok.Generated;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.network.NetworkHandler;
import net.tidal.client.impl.render.BoxRender;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Easing;

public class MiningData {
   private final PlayerEntity player;
   private final BlockPos blockPos;
   private final Direction direction;
   private boolean started;
   private final float maxProgress;
   private final ItemStack miningStack;
   private float blockDamage;
   private float lastDamage;
   private int ticksMining;
   private final long introStartMs;
   private static final long EARLY_SHRINK_MS = 150L;

   public void abort(NetworkHandler handler) {
      handler.sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, this.blockPos, this.direction));
   }

   public float tickDelta() {
      return this.tickDelta(false);
   }

   public float tickDelta(boolean isMultitasking) {
      this.lastDamage = this.blockDamage;
      if (this.isDoneMining()) {
         if (!isMultitasking) {
            ++this.ticksMining;
         }

         return this.blockDamage;
      } else {
         this.blockDamage += this.getBlockBreakingDelta();
         return this.blockDamage;
      }
   }

   public void resetTicksMining() {
      this.ticksMining = 0;
   }

   public void render(MatrixStack matrixStack, float tickDelta, BoxRender boxRender, int startColor, int endColor, float alpha) {
      this.render(matrixStack, tickDelta, boxRender, startColor, endColor, alpha, this.maxProgress, false, false, false, true);
   }

   public void render(MatrixStack matrixStack, float tickDelta, BoxRender boxRender, int startColor, int endColor, float alpha, float miningSpeed) {
      this.render(matrixStack, tickDelta, boxRender, startColor, endColor, alpha, miningSpeed, false, false, false, true);
   }

   public void render(MatrixStack matrixStack, float tickDelta, BoxRender boxRender, int startColor, int endColor, float alpha, float miningSpeed, boolean earlyShrink) {
      this.render(matrixStack, tickDelta, boxRender, startColor, endColor, alpha, miningSpeed, earlyShrink, false, false, true);
   }

   public void render(MatrixStack matrixStack, float tickDelta, BoxRender boxRender, int startColor, int endColor, float alpha, float miningSpeed, boolean earlyShrink, boolean earlyGrow, boolean inward) {
      this.render(matrixStack, tickDelta, boxRender, startColor, endColor, alpha, miningSpeed, earlyShrink, earlyGrow, inward, true);
   }

   public void render(MatrixStack matrixStack, float tickDelta, BoxRender boxRender, int startColor, int endColor, float alpha, float miningSpeed, boolean earlyShrink, boolean earlyGrow, boolean inward, boolean bloom) {
      BlockState state = this.getBlockState();
      VoxelShape outlineShape = state.method_26218(MinecraftClient.getInstance().world, this.blockPos);
      Box boundingBox = outlineShape != null && !outlineShape.isEmpty() ? outlineShape.getBoundingBox() : VoxelShapes.fullCube().getBoundingBox();
      double scale = this.getScale(miningSpeed, tickDelta, earlyShrink, earlyGrow, inward);
      int color = ColorUtil.interpolateColor(Math.min(this.blockDamage / miningSpeed, 1.0F), endColor, startColor);
      Vec3d center = boundingBox.offset(this.blockPos).getCenter();
      double dx = (boundingBox.maxX - boundingBox.minX) * scale;
      double dy = (boundingBox.maxY - boundingBox.minY) * scale;
      double dz = (boundingBox.maxZ - boundingBox.minZ) * scale;
      Box scaled = Box.of(center, dx, dy, dz);
      boxRender.render(matrixStack, scaled, color, alpha);
      if (bloom) {
         Managers.BLOOM.glowBox(matrixStack, scaled, color);
      }

   }

   private double getScale(float miningSpeed, float tickDelta, boolean earlyShrink, boolean earlyGrow, boolean inward) {
      if (this.isDoneMining()) {
         return (double)1.0F;
      } else {
         if (earlyShrink || earlyGrow) {
            long introElapsed = System.currentTimeMillis() - this.introStartMs;
            if (introElapsed < 150L) {
               double introFactor = Easing.SMOOTH_STEP.ease((double)introElapsed / (double)150.0F);
               return earlyShrink ? (double)1.0F - introFactor : introFactor;
            }
         }

         double progressScale = Easing.SMOOTH_STEP.ease((double)this.getLinearScale(miningSpeed, tickDelta));
         return inward ? (double)1.0F - progressScale : progressScale;
      }
   }

   private float getLinearScale(float maxProgress, float tickDelta) {
      return MathHelper.clamp((this.blockDamage + (this.blockDamage - this.lastDamage) * tickDelta) / (float)Math.max(0.001, (double)maxProgress), 0.0F, 1.0F);
   }

   public float getProgress() {
      return MathHelper.clamp(this.blockDamage / (float)Math.max(0.001, (double)this.maxProgress), 0.0F, 1.0F);
   }

   public double getSquaredDistanceTo() {
      return this.player.method_5707(this.blockPos.toCenterPos());
   }

   public BlockState getBlockState() {
      return MinecraftClient.getInstance().world.method_8320(this.blockPos);
   }

   public float getBlockBreakingDelta() {
      BlockState state = this.getBlockState();
      float f = state.method_26214(MinecraftClient.getInstance().world, this.blockPos);
      if (f == -1.0F) {
         return 0.0F;
      } else {
         int i = MiningUtil.canHarvest(this.miningStack, state) ? 30 : 100;
         return MiningUtil.getBlockBreakingSpeed(this.player, this.miningStack, state) / f / (float)i;
      }
   }

   public boolean isDoneMining() {
      return this.blockDamage >= this.maxProgress;
   }

   public boolean isAlmostDone(int ticks) {
      return !this.isBlockMined() && this.blockDamage + (float)ticks * this.getBlockBreakingDelta() >= this.maxProgress;
   }

   public boolean isBlockMined() {
      return this.isDoneMining() && this.isAir();
   }

   public boolean isAir() {
      return !MiningUtil.canMineBlock(this.getBlockState());
   }

   public boolean hasMinedFor(int ticksMining) {
      return this.ticksMining >= ticksMining;
   }

   public MiningData copy(float maxProgress) {
      return builder().player(this.player).blockPos(this.blockPos).direction(this.direction).maxProgress(maxProgress).miningStack(this.miningStack.copy()).blockDamage(this.blockDamage).lastDamage(this.lastDamage).ticksMining(this.ticksMining).build();
   }

   @Generated
   private static PlayerEntity $default$player() {
      return MinecraftClient.getInstance().player;
   }

   @Generated
   private static long $default$introStartMs() {
      return System.currentTimeMillis();
   }

   @Generated
   MiningData(PlayerEntity player, BlockPos blockPos, Direction direction, boolean started, float maxProgress, ItemStack miningStack, float blockDamage, float lastDamage, int ticksMining, long introStartMs) {
      this.player = player;
      this.blockPos = blockPos;
      this.direction = direction;
      this.started = started;
      this.maxProgress = maxProgress;
      this.miningStack = miningStack;
      this.blockDamage = blockDamage;
      this.lastDamage = lastDamage;
      this.ticksMining = ticksMining;
      this.introStartMs = introStartMs;
   }

   @Generated
   public static MiningDataBuilder builder() {
      return new MiningDataBuilder();
   }

   @Generated
   public boolean equals(Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof MiningData)) {
         return false;
      } else {
         MiningData other = (MiningData)o;
         if (!other.canEqual(this)) {
            return false;
         } else {
            Object this$blockPos = this.getBlockPos();
            Object other$blockPos = other.getBlockPos();
            if (this$blockPos == null) {
               if (other$blockPos != null) {
                  return false;
               }
            } else if (!this$blockPos.equals(other$blockPos)) {
               return false;
            }

            return true;
         }
      }
   }

   @Generated
   protected boolean canEqual(Object other) {
      return other instanceof MiningData;
   }

   @Generated
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $blockPos = this.getBlockPos();
      result = result * 59 + ($blockPos == null ? 43 : $blockPos.hashCode());
      return result;
   }

   @Generated
   public PlayerEntity getPlayer() {
      return this.player;
   }

   @Generated
   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   @Generated
   public Direction getDirection() {
      return this.direction;
   }

   @Generated
   public boolean isStarted() {
      return this.started;
   }

   @Generated
   public float getMaxProgress() {
      return this.maxProgress;
   }

   @Generated
   public ItemStack getMiningStack() {
      return this.miningStack;
   }

   @Generated
   public float getBlockDamage() {
      return this.blockDamage;
   }

   @Generated
   public float getLastDamage() {
      return this.lastDamage;
   }

   @Generated
   public int getTicksMining() {
      return this.ticksMining;
   }

   @Generated
   public long getIntroStartMs() {
      return this.introStartMs;
   }

   @Generated
   public void setStarted(boolean started) {
      this.started = started;
   }

   @Generated
   public void setBlockDamage(float blockDamage) {
      this.blockDamage = blockDamage;
   }

   @Generated
   public void setLastDamage(float lastDamage) {
      this.lastDamage = lastDamage;
   }

   @Generated
   public void setTicksMining(int ticksMining) {
      this.ticksMining = ticksMining;
   }

   @Generated
   public static class MiningDataBuilder {
      @Generated
      private boolean player$set;
      @Generated
      private PlayerEntity player$value;
      @Generated
      private BlockPos blockPos;
      @Generated
      private Direction direction;
      @Generated
      private boolean started;
      @Generated
      private float maxProgress;
      @Generated
      private ItemStack miningStack;
      @Generated
      private float blockDamage;
      @Generated
      private float lastDamage;
      @Generated
      private int ticksMining;
      @Generated
      private boolean introStartMs$set;
      @Generated
      private long introStartMs$value;

      @Generated
      MiningDataBuilder() {
      }

      @Generated
      public MiningDataBuilder player(PlayerEntity player) {
         this.player$value = player;
         this.player$set = true;
         return this;
      }

      @Generated
      public MiningDataBuilder blockPos(BlockPos blockPos) {
         this.blockPos = blockPos;
         return this;
      }

      @Generated
      public MiningDataBuilder direction(Direction direction) {
         this.direction = direction;
         return this;
      }

      @Generated
      public MiningDataBuilder started(boolean started) {
         this.started = started;
         return this;
      }

      @Generated
      public MiningDataBuilder maxProgress(float maxProgress) {
         this.maxProgress = maxProgress;
         return this;
      }

      @Generated
      public MiningDataBuilder miningStack(ItemStack miningStack) {
         this.miningStack = miningStack;
         return this;
      }

      @Generated
      public MiningDataBuilder blockDamage(float blockDamage) {
         this.blockDamage = blockDamage;
         return this;
      }

      @Generated
      public MiningDataBuilder lastDamage(float lastDamage) {
         this.lastDamage = lastDamage;
         return this;
      }

      @Generated
      public MiningDataBuilder ticksMining(int ticksMining) {
         this.ticksMining = ticksMining;
         return this;
      }

      @Generated
      public MiningDataBuilder introStartMs(long introStartMs) {
         this.introStartMs$value = introStartMs;
         this.introStartMs$set = true;
         return this;
      }

      @Generated
      public MiningData build() {
         PlayerEntity player$value = this.player$value;
         if (!this.player$set) {
            player$value = MiningData.$default$player();
         }

         long introStartMs$value = this.introStartMs$value;
         if (!this.introStartMs$set) {
            introStartMs$value = MiningData.$default$introStartMs();
         }

         return new MiningData(player$value, this.blockPos, this.direction, this.started, this.maxProgress, this.miningStack, this.blockDamage, this.lastDamage, this.ticksMining, introStartMs$value);
      }

      @Generated
      public String toString() {
         String var10000 = String.valueOf(this.player$value);
         return "MiningData.MiningDataBuilder(player$value=" + var10000 + ", blockPos=" + String.valueOf(this.blockPos) + ", direction=" + String.valueOf(this.direction) + ", started=" + this.started + ", maxProgress=" + this.maxProgress + ", miningStack=" + String.valueOf(this.miningStack) + ", blockDamage=" + this.blockDamage + ", lastDamage=" + this.lastDamage + ", ticksMining=" + this.ticksMining + ", introStartMs$value=" + this.introStartMs$value + ")";
      }
   }
}
