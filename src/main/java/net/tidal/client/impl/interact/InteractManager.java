package net.tidal.client.impl.interact;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.function.BooleanBiFunction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.impl.event.world.BlockCollisionEvent;
import net.tidal.client.impl.inventory.SilentSwapType;
import net.tidal.client.impl.mining.MiningData;
import net.tidal.client.impl.module.client.InteractionsModule;
import net.tidal.client.impl.module.combat.KillAuraModule;
import net.tidal.client.impl.module.world.AirPlaceModule;
import net.tidal.client.impl.module.world.NoInteractModule;
import net.tidal.client.impl.module.world.SpeedMineModule;
import net.tidal.client.impl.network.NetworkHandler;
import net.tidal.client.impl.rotation.Rotation;
import net.tidal.client.impl.rotation.RotationUtil;
import net.tidal.client.util.world.BlockUtil;
import net.tidal.client.util.world.WorldUtil;
import net.tidal.eventbus.EventBus;
import net.tidal.eventbus.annotation.EventListener;

public class InteractManager extends NetworkHandler {
   private final InteractionsModule interactConfig;
   private final AirPlaceModule airPlace;
   private final ConcurrentLinkedDeque<PlaceInteraction> placeInteractions;
   private final ConcurrentMap<Entity, Integer> placedEntityIds;
   private boolean placementLock;
   private long limitWindowStartMs;
   private AtomicInteger limitWindowCount;

   public InteractManager() {
      super("Interactions");
      this.interactConfig = InteractionsModule.INSTANCE;
      this.airPlace = AirPlaceModule.INSTANCE;
      this.placeInteractions = new ConcurrentLinkedDeque();
      this.placedEntityIds = new ConcurrentHashMap();
      this.limitWindowCount = new AtomicInteger();
      EventBus.INSTANCE.subscribe(this);
   }

   @EventListener(
      priority = Integer.MIN_VALUE
   )
   public void onTickPost(TickEvent.Post event) {
      long now = System.currentTimeMillis();
      if ((Boolean)this.interactConfig.getIntervalMode().getValue()) {
         if (now - this.limitWindowStartMs >= 100L) {
            this.limitWindowStartMs = now;
            this.limitWindowCount.set(0);
            PlaceInteraction.GLOBAL_COUNT.set(0);
            ItemInteraction.GLOBAL_COUNT.set(0);
         }
      } else {
         PlaceInteraction.GLOBAL_COUNT.set(0);
         ItemInteraction.GLOBAL_COUNT.set(0);
      }

      this.placeInteractions.removeIf((d) -> now - d.getInteractionTime() > 1000L);
   }

   @EventListener
   public void onPacketInbound(PacketEvent.Inbound event) {
      if (!this.checkNull()) {
         Packet var3 = event.getPacket();
         if (var3 instanceof BlockUpdateS2CPacket) {
            BlockUpdateS2CPacket packet = (BlockUpdateS2CPacket)var3;

            for(PlaceInteraction placeInteraction : this.placeInteractions) {
               if (((BlockPos)placeInteraction.getInteract()).equals(packet.getPos())) {
                  placeInteraction.setStatus(packet.getState().method_27852(placeInteraction.getBlock()) ? InteractStatus.SERVER_CONFIRMED : InteractStatus.SERVER_MISMATCH);
                  break;
               }
            }
         }

      }
   }

   @EventListener
   public void onBlockCollide(BlockCollisionEvent event) {
      if (!this.checkNull() && event.getState().method_26215() && (Boolean)this.interactConfig.getSimulation().getValue()) {
         for(PlaceInteraction placeInteraction : this.placeInteractions) {
            if (placeInteraction.getStatus() == InteractStatus.UNCONFIRMED && ((BlockPos)placeInteraction.getInteract()).equals(event.getBlockPos())) {
               VoxelShape collisionShape = placeInteraction.getBlock().getDefaultState().method_26220(mc.world, event.getBlockPos());
               event.cancel();
               event.setCollisionShape(collisionShape);
               return;
            }
         }

      }
   }

   private boolean tryConsumePaperLimit(int amount) {
      long now = System.currentTimeMillis();
      if (now - this.limitWindowStartMs >= 100L) {
         this.limitWindowStartMs = now;
         this.limitWindowCount.set(0);
         PlaceInteraction.GLOBAL_COUNT.set(0);
         ItemInteraction.GLOBAL_COUNT.set(0);
      }

      if (this.limitWindowCount.get() + amount > 8) {
         return false;
      } else {
         this.limitWindowCount.addAndGet(amount);
         return true;
      }
   }

   public boolean placeBlock(PlaceInteraction placeInteraction) {
      BlockPos blockPos = placeInteraction.getPos();
      if (!mc.world.method_24794(blockPos)) {
         return false;
      } else {
         if (SpeedMineModule.INSTANCE.isEnabled()) {
            MiningData mining = SpeedMineModule.INSTANCE.getMainMiningBlock();
            if (mining != null && mining.isDoneMining() && mining.getBlockPos().equals(blockPos)) {
               return false;
            }
         }

         long now = System.currentTimeMillis();
         this.placeInteractions.removeIf((d) -> now - d.getInteractionTime() > 1000L);
         if (!this.check(blockPos) && !this.isEntityBlocking(blockPos, placeInteraction.getBlock(), true)) {
            boolean result = this.placeBlockInternal(placeInteraction);
            if (result) {
               this.placeInteractions.add(placeInteraction);
               PlaceInteraction.GLOBAL_COUNT.incrementAndGet();
            }

            return result;
         } else {
            return false;
         }
      }
   }

   public boolean placeBlockDirect(PlaceInteraction placeInteraction) {
      BlockPos blockPos = placeInteraction.getPos();
      if (!mc.world.method_24794(blockPos)) {
         return false;
      } else if (!placeInteraction.isIgnoreEntities() && this.isEntityBlocking(blockPos, placeInteraction.getBlock(), true)) {
         return false;
      } else {
         boolean result = this.placeBlockInternal(placeInteraction);
         if (result) {
            this.placeInteractions.add(placeInteraction);
            PlaceInteraction.GLOBAL_COUNT.incrementAndGet();
         }

         return result;
      }
   }

   public boolean check(BlockPos blockPos) {
      if (PlaceInteraction.GLOBAL_COUNT.get() > (Integer)this.interactConfig.getBptConfig().getValue()) {
         return true;
      } else {
         Optional<PlaceInteraction> interact = this.placeInteractions.stream().filter((d) -> ((BlockPos)d.getInteract()).equals(blockPos)).findFirst();
         return interact.isPresent() && System.currentTimeMillis() - ((PlaceInteraction)interact.get()).getInteractionTime() < (long)(Integer)this.interactConfig.getInteractDelay().getValue();
      }
   }

   public boolean canPlaceBlock(BlockPos blockPos, Block block) {
      return !this.isEntityBlocking(blockPos, block, false);
   }

   public boolean isEntityBlocking(BlockPos blockPos, Block block, boolean merge) {
      BlockState state = block.getDefaultState();
      VoxelShape shape = state.method_26194(mc.world, blockPos, ShapeContext.absent()).offset(Vec3d.of(blockPos));
      if (shape.isEmpty()) {
         return false;
      } else {
         boolean attacked = false;

         for(Entity entity : WorldUtil.collectEntitiesInBox(shape.getBoundingBox())) {
            if (!entity.isRemoved() && entity.intersectionChecked && VoxelShapes.matchesAnywhere(shape, VoxelShapes.cuboid(entity.method_5829()), BooleanBiFunction.AND)) {
               if (!(entity instanceof EndCrystalEntity) || (Integer)this.placedEntityIds.getOrDefault(entity, 0) > (Integer)this.interactConfig.getInteractAttempts().getValue()) {
                  return true;
               }

               if (merge) {
                  if ((Boolean)this.interactConfig.getAttackCrystals().getValue() && !attacked) {
                     KillAuraModule.INSTANCE.sendAttackPackets(entity, false);
                     attacked = true;
                  }

                  this.placedEntityIds.merge(entity, 1, Integer::sum);
               }
            }
         }

         return false;
      }
   }

   private boolean placeBlockInternal(PlaceInteraction placeInteraction) {
      Direction direction = placeInteraction.getDirection();
      boolean airPlacing = placeInteraction.getHand() == Hand.MAIN_HAND && direction == null && (this.airPlace.isEnabled() || placeInteraction.isOffhandSwap()) && !this.airPlace.isForceAirPlace();
      if (airPlacing) {
         direction = this.getAirPlaceDirection(placeInteraction.getPos());
         placeInteraction.setDirection(direction);
         placeInteraction.setAirPlace(true);
      }

      if (!airPlacing && NoInteractModule.INSTANCE.shouldBlockClientInteract() && BlockUtil.isStorageBlock(placeInteraction.getInteractPos())) {
         return false;
      } else {
         boolean offhandSwap = airPlacing && this.airPlace.isGrim() || placeInteraction.isOffhandSwap();
         if (offhandSwap) {
            this.sendPacket(new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, direction != null ? direction : Direction.DOWN));
         }

         if (direction != null && (!(Boolean)this.interactConfig.getIntervalMode().getValue() || this.tryConsumePaperLimit(1))) {
            Vec3d eyePos = mc.player.method_33571();
            boolean shouldSneak = !airPlacing && BlockUtil.isInteractable(placeInteraction.getInteractPos()) && !mc.player.method_5715();
            if (shouldSneak) {
               Managers.MOVEMENT.setSilentSneaking(true);
            }

            if ((Boolean)this.interactConfig.getInteractRotate().getValue()) {
               float[] rots = RotationUtil.getRotationsTo(eyePos, placeInteraction.getInteractVec());
               Managers.ROTATION.setSilentRotation(new Rotation(rots[0], rots[1]));
            }

            if (offhandSwap) {
               placeInteraction.setHand(Hand.OFF_HAND);
            }

            if (shouldSneak) {
               Managers.MOVEMENT.setSilentSneaking(false);
            }

            ActionResult actionResult = placeInteraction.applyInteraction();
            boolean success = actionResult != null && actionResult.isAccepted();
            if (success) {
               this.sendPacket(new HandSwingC2SPacket(placeInteraction.getHand()));
            }

            if (shouldSneak) {
               Managers.MOVEMENT.setSilentSneaking(false);
            }

            if (offhandSwap) {
               this.sendPacket(new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, direction));
            }

            return success;
         } else {
            if (offhandSwap) {
               this.sendPacket(new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, direction != null ? direction : Direction.DOWN));
            }

            return false;
         }
      }
   }

   public boolean startPlacement(int slot) {
      if (!this.placementLock && slot != -1) {
         if (mc.player.method_6115() && !(Boolean)this.interactConfig.getMultiTask().getValue()) {
            return false;
         } else {
            return !Managers.INVENTORY.startSwap(slot, SilentSwapType.HOTBAR) ? false : (this.placementLock = true);
         }
      } else {
         return false;
      }
   }

   public void endPlacement() {
      if ((Boolean)this.interactConfig.getInteractRotate().getValue()) {
         Managers.ROTATION.resetSilentRotation();
      }

      Managers.INVENTORY.endSwap(SilentSwapType.HOTBAR);
      this.placementLock = false;
   }

   public void interactItem(ItemInteraction itemInteraction) {
      if (!(Boolean)this.interactConfig.getIntervalMode().getValue() || this.tryConsumePaperLimit(1)) {
         ActionResult actionResult = itemInteraction.applyInteraction();
         ItemInteraction.GLOBAL_COUNT.incrementAndGet();
         boolean success = actionResult != null && actionResult.isAccepted();
         if (success) {
            this.sendPacket(new HandSwingC2SPacket(itemInteraction.getHand()));
         }

      }
   }

   private Direction getAirPlaceDirection(BlockPos pos) {
      Vec3d eye = mc.player.method_33571();
      Vec3d center = pos.toCenterPos();
      Direction bestDir = Direction.DOWN;
      double bestDistSq = Double.MAX_VALUE;

      for(Direction dir : Direction.values()) {
         Vec3d face = center.add((new Vec3d(dir.getUnitVector())).multiply((double)0.5F));
         double distSq = eye.squaredDistanceTo(face);
         if (distSq < bestDistSq) {
            bestDistSq = distSq;
            bestDir = dir;
         }
      }

      return bestDir;
   }

   public void playBlockPlaceSound(BlockPos blockPos, BlockState state) {
      BlockSoundGroup blockSoundGroup = state.method_26231();
      this.runOnThread(() -> mc.world.method_8396(mc.player, blockPos, blockSoundGroup.getPlaceSound(), SoundCategory.BLOCKS, (blockSoundGroup.getVolume() + 1.0F) / 2.0F, blockSoundGroup.getPitch() * 0.8F));
   }
}
