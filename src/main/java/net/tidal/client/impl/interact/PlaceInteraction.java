package net.tidal.client.impl.interact;

import java.util.concurrent.atomic.AtomicInteger;
import lombok.Generated;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.module.world.AirPlaceModule;

public class PlaceInteraction extends Interaction<BlockPos> {
   public static final AtomicInteger GLOBAL_COUNT = new AtomicInteger();
   private final Block block;
   private boolean airPlace;
   private final boolean offhandSwap;
   private final boolean ignoreEntities;
   private Direction direction;
   private Vec3d customHitVec;

   public PlaceInteraction(BlockPos pos, Block block, Direction direction, Hand hand, boolean clientInteract, boolean airPlace, boolean offhandSwap, boolean ignoreEntities) {
      super("BlockPlaceInteraction", pos, hand, clientInteract);
      this.block = block;
      this.direction = direction;
      this.airPlace = airPlace;
      this.offhandSwap = offhandSwap;
      this.ignoreEntities = ignoreEntities;
   }

   public PlaceInteraction(BlockPos pos, Block block, Direction direction, Hand hand, boolean clientInteract, boolean airPlace, boolean offhandSwap) {
      this(pos, block, direction, hand, clientInteract, airPlace, offhandSwap, false);
   }

   public PlaceInteraction(BlockPos pos, Block block, Direction direction, Hand hand, boolean clientInteract, boolean airPlace) {
      this(pos, block, direction, hand, clientInteract, airPlace, false, false);
   }

   public PlaceInteraction(BlockPos pos, Block block, Direction direction, Hand hand) {
      this(pos, block, direction, hand, false, AirPlaceModule.INSTANCE.isForceAirPlace(), false, false);
   }

   public static Builder builder() {
      return new Builder();
   }

   public BlockPos getPos() {
      return (BlockPos)this.getInteract();
   }

   public BlockPos getInteractPos() {
      return this.airPlace ? (BlockPos)this.interact : ((BlockPos)this.interact).offset(this.direction.getOpposite());
   }

   public Vec3d getInteractVec() {
      return this.customHitVec != null ? this.customHitVec : this.getInteractPos().toCenterPos().add((new Vec3d(this.direction.getUnitVector())).multiply((double)0.5F));
   }

   public BlockState getState() {
      return MinecraftClient.getInstance().world.method_8320(this.getPos());
   }

   public boolean equals(Object o) {
      boolean var10000;
      if (o instanceof PlaceInteraction i) {
         if (((BlockPos)i.getInteract()).equals(this.getInteract())) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   public ActionResult applyInteraction() {
      Box box = new Box(this.getPos());
      BlockHitResult result = new BlockHitResult(this.getInteractVec(), this.direction, this.getInteractPos(), box.contains(mc.player.method_33571()));
      if (this.clientInteract && mc.method_18854()) {
         return mc.interactionManager.interactBlock(mc.player, this.hand, result);
      } else {
         this.sendSequencedPacket((id) -> new PlayerInteractBlockC2SPacket(this.hand, result, id));
         Managers.INTERACT.playBlockPlaceSound(this.interact, this.getState());
         return ActionResult.SUCCESS;
      }
   }

   @Generated
   public Block getBlock() {
      return this.block;
   }

   @Generated
   public boolean isAirPlace() {
      return this.airPlace;
   }

   @Generated
   public boolean isOffhandSwap() {
      return this.offhandSwap;
   }

   @Generated
   public boolean isIgnoreEntities() {
      return this.ignoreEntities;
   }

   @Generated
   public Direction getDirection() {
      return this.direction;
   }

   @Generated
   public Vec3d getCustomHitVec() {
      return this.customHitVec;
   }

   @Generated
   public void setAirPlace(boolean airPlace) {
      this.airPlace = airPlace;
   }

   @Generated
   public void setDirection(Direction direction) {
      this.direction = direction;
   }

   @Generated
   public void setCustomHitVec(Vec3d customHitVec) {
      this.customHitVec = customHitVec;
   }

   public static class Builder {
      private BlockPos pos;
      private Block block;
      private Direction direction;
      private Hand hand;
      private boolean clientInteract;
      private boolean airPlace;
      private boolean offhandSwap;
      private boolean ignoreEntities;

      public Builder pos(BlockPos pos) {
         this.pos = pos;
         return this;
      }

      public Builder block(Block block) {
         this.block = block;
         return this;
      }

      public Builder direction(Direction direction) {
         this.direction = direction;
         return this;
      }

      public Builder hand(Hand hand) {
         this.hand = hand;
         return this;
      }

      public Builder clientInteract(boolean clientInteract) {
         this.clientInteract = clientInteract;
         return this;
      }

      public Builder airPlace(boolean airPlace) {
         this.airPlace = airPlace;
         return this;
      }

      public Builder offhandSwap(boolean offhandSwap) {
         this.offhandSwap = offhandSwap;
         return this;
      }

      public Builder ignoreEntities(boolean ignoreEntities) {
         this.ignoreEntities = ignoreEntities;
         return this;
      }

      public PlaceInteraction build() {
         return new PlaceInteraction(this.pos, this.block, this.direction, this.hand, this.clientInteract, this.airPlace, this.offhandSwap, this.ignoreEntities);
      }
   }
}
