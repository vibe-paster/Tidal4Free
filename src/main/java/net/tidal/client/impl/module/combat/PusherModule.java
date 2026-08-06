package net.tidal.client.impl.module.combat;

import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.PistonBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.client.impl.module.client.InteractionsModule;
import net.tidal.client.impl.module.impl.ObsidianPlacerModule;
import net.tidal.client.impl.rotation.RotationUtil;
import net.tidal.eventbus.annotation.EventListener;

public class PusherModule extends ObsidianPlacerModule {
   public static PusherModule INSTANCE;
   Config<Float> range = (new NumberConfig.Builder("Range")).setMin(1.0F).setMax(15.0F).setDefaultValue(6.0F).setFormat("m").setDescription("The range to search for targets and place the piston/redstone").build();
   Config<Integer> delayTicksConfig = (new NumberConfig.Builder("Delay")).setMin(0).setMax(20).setDefaultValue(5).setFormat(" ticks").setDescription("The delay between placement cycles").build();
   Config<Boolean> rotateConfig = (new BooleanConfig.Builder("Rotate")).setDescription("Rotates to face the piston direction before placing").setDefaultValue(true).build();
   Config<Float> rotateSpeedConfig = (new NumberConfig.Builder("RotateSpeed")).setMin(10.0F).setMax(360.0F).setDefaultValue(360.0F).setVisible(() -> this.rotateConfig.getValue()).setDescription("How fast Pusher's own rotation turns toward the target each tick").build();
   Config<Float> rotateEaseConfig = (new NumberConfig.Builder("RotateEase")).setMin(0.05F).setMax(1.0F).setDefaultValue(1.0F).setVisible(() -> this.rotateConfig.getValue()).setDescription("How eagerly the turn closes the remaining distance each tick").build();
   Config<Boolean> autoDisableConfig = (new BooleanConfig.Builder("AutoDisable")).setDescription("Disables once a piston has appeared against the target - the push is already set up").setDefaultValue(true).build();
   private static final Direction[] HORIZONTAL;
   private static final Set<Block> UNPUSHABLE_BLOCKS;
   private static final String ROTATION_ID = "Pusher";
   private static final int ROTATE_HOLD_TICKS = 2;
   private LivingEntity target;
   private Setup pending;
   private int delayTicks;
   private int rotateHeld;

   public PusherModule() {
      super("Pusher", "Pushes enemies phased in a hole out of it with a piston", GuiCategory.COMBAT);
      INSTANCE = this;
   }

   public String getModuleData() {
      return this.target != null ? this.target.method_5477().getString() : super.getModuleData();
   }

   public boolean isValid(Entity entity) {
      return !Managers.SOCIAL.isFriend(entity) && super.isValid(entity);
   }

   public void onEnable() {
      this.reset();
   }

   public void onDisable() {
      super.onDisable();
      this.reset();
   }

   private void reset() {
      this.target = null;
      this.pending = null;
      this.delayTicks = 0;
      this.rotateHeld = 0;
      if (!this.checkNull()) {
         Managers.ROTATION.releaseMotionRotation("Pusher");
      }

   }

   @EventListener
   public void onTick(TickEvent.Pre event) {
      if (!this.checkNull() && !(mc.player.method_6032() <= 0.0F)) {
         this.target = this.findTarget();
         if (this.target == null) {
            this.clearPending();
         } else if ((Boolean)this.autoDisableConfig.getValue() && this.hasPistonAgainst(this.target)) {
            this.disable();
         } else if (this.delayTicks < (Integer)this.delayTicksConfig.getValue()) {
            ++this.delayTicks;
         } else {
            Setup setup = this.findSetup();
            if (setup == null) {
               this.clearPending();
            } else {
               if (this.pending == null || this.pending.dir() != setup.dir()) {
                  this.rotateHeld = 0;
               }

               this.pending = setup;
               if ((Boolean)this.rotateConfig.getValue()) {
                  Vec3d eyePos = mc.player.method_33571();
                  Vec3d lookTarget = eyePos.add(new Vec3d(setup.dir().getUnitVector()));
                  float[] rotations = RotationUtil.getRotationsTo(eyePos, lookTarget);
                  Managers.ROTATION.requestMotionRotation("Pusher", rotations[0], rotations[1], (Float)this.rotateSpeedConfig.getValue(), (Float)this.rotateEaseConfig.getValue(), false);
                  if (Managers.ROTATION.isRotationSettled("Pusher")) {
                     ++this.rotateHeld;
                  } else {
                     this.rotateHeld = 0;
                  }
               } else {
                  this.rotateHeld = 2;
               }

               if (this.rotateHeld >= 2) {
                  this.place(setup);
               }
            }
         }
      }
   }

   private void clearPending() {
      if (this.pending != null) {
         Managers.ROTATION.releaseMotionRotation("Pusher");
         this.pending = null;
      }

      this.rotateHeld = 0;
   }

   private boolean hasPistonAgainst(LivingEntity entity) {
      return BlockPos.stream(entity.method_5829()).anyMatch((pos) -> {
         BlockState state = mc.world.method_8320(pos);
         return state.method_27852(Blocks.PISTON) || state.method_27852(Blocks.STICKY_PISTON) || state.method_27852(Blocks.PISTON_HEAD);
      });
   }

   private LivingEntity findTarget() {
      double rangeSq = (double)((Float)this.range.getValue() * (Float)this.range.getValue());
      LivingEntity best = null;
      double bestDist = Double.MAX_VALUE;

      for(Entity entity : mc.world.getEntities()) {
         if (entity instanceof LivingEntity living) {
            if (this.isValid(entity)) {
               double dist = mc.player.method_5858(entity);
               if (!(dist > rangeSq) && this.isPushable(living) && dist < bestDist) {
                  bestDist = dist;
                  best = living;
               }
            }
         }
      }

      return best;
   }

   private boolean isPushable(LivingEntity entity) {
      if (!PistonCrystalModule.INSTANCE.isPhased(entity)) {
         return false;
      } else {
         BlockPos feet = entity.method_24515();
         BlockPos exposed = feet.up();
         BlockState exposedState = mc.world.method_8320(exposed);
         if (!UNPUSHABLE_BLOCKS.contains(exposedState.method_26204()) && !(exposedState.method_26214(mc.world, exposed) < 0.0F)) {
            return !mc.world.method_8320(feet.up(2)).method_45474();
         } else {
            return false;
         }
      }
   }

   private Setup findSetup() {
      BlockPos exposed = this.target.method_24515().up();
      double rangeSq = (double)((Float)this.range.getValue() * (Float)this.range.getValue());
      Vec3d eyePos = mc.player.method_33571();

      for(Direction dir : HORIZONTAL) {
         BlockPos pistonPos = exposed.offset(dir);
         if (!(eyePos.squaredDistanceTo(pistonPos.toCenterPos()) > rangeSq)) {
            BlockState state = mc.world.method_8320(pistonPos);
            if (this.isPiston(state)) {
               if (!state.method_28498(PistonBlock.field_10927) || state.method_11654(PistonBlock.field_10927) == dir.getOpposite()) {
                  RedstoneSpot redstone = this.findRedstoneSpot(pistonPos, dir, eyePos, rangeSq);
                  if (redstone != null && redstone.place()) {
                     return new Setup(dir, pistonPos, redstone.pos(), false, true);
                  }
               }
            } else if (this.canPlaceBlock(pistonPos, Blocks.PISTON)) {
               return new Setup(dir, pistonPos, (BlockPos)null, true, false);
            }
         }
      }

      return null;
   }

   private RedstoneSpot findRedstoneSpot(BlockPos pistonPos, Direction dir, Vec3d eyePos, double rangeSq) {
      BlockPos above = pistonPos.up();
      BlockPos inDir = pistonPos.offset(dir);
      BlockPos cw = pistonPos.offset(dir.rotateYClockwise());
      BlockPos ccw = pistonPos.offset(dir.rotateYCounterclockwise());
      BlockPos below = pistonPos.down();

      for(BlockPos pos : new BlockPos[]{above, inDir, cw, ccw, below}) {
         if (mc.world.method_8320(pos).method_27852(Blocks.REDSTONE_BLOCK)) {
            return new RedstoneSpot(pos, false);
         }
      }

      for(BlockPos pos : new BlockPos[]{above, inDir, cw, ccw, below}) {
         if (this.canPlaceBlock(pos, Blocks.REDSTONE_BLOCK) && eyePos.squaredDistanceTo(pos.toCenterPos()) <= rangeSq) {
            return new RedstoneSpot(pos, true);
         }
      }

      return null;
   }

   private boolean isPiston(BlockState state) {
      return state.method_27852(Blocks.PISTON) || state.method_27852(Blocks.STICKY_PISTON);
   }

   private int findPistonSlot() {
      int slot = InventoryUtil.getHotbarItem(Items.PISTON).getSlot();
      return slot != -1 ? slot : InventoryUtil.getHotbarItem(Items.STICKY_PISTON).getSlot();
   }

   private void place(Setup setup) {
      boolean placed = false;
      if (setup.placePiston()) {
         int pistonSlot = this.findPistonSlot();
         if (pistonSlot == -1) {
            return;
         }

         Block pistonBlock = mc.player.method_31548().method_5438(pistonSlot).getItem() == Items.STICKY_PISTON ? Blocks.STICKY_PISTON : Blocks.PISTON;
         boolean prevInteractRotate = (Boolean)InteractionsModule.INSTANCE.getInteractRotate().getValue();
         InteractionsModule.INSTANCE.getInteractRotate().setValue(false);

         try {
            Managers.ROTATION.withClientRotation(() -> this.runSingleBlockPlacementDirect(setup.pistonPos(), pistonBlock, pistonSlot));
         } finally {
            InteractionsModule.INSTANCE.getInteractRotate().setValue(prevInteractRotate);
         }

         placed = true;
      } else if (setup.placeRedstone()) {
         int redstoneSlot = InventoryUtil.getHotbarItem(Items.REDSTONE_BLOCK).getSlot();
         if (redstoneSlot == -1) {
            return;
         }

         placed = this.runSingleBlockPlacementDirect(setup.redstonePos(), Blocks.REDSTONE_BLOCK, redstoneSlot);
      }

      if (placed) {
         Managers.ROTATION.releaseMotionRotation("Pusher");
         this.pending = null;
         this.rotateHeld = 0;
         this.delayTicks = 0;
      }
   }

   static {
      HORIZONTAL = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
      UNPUSHABLE_BLOCKS = Set.of(Blocks.OBSIDIAN, Blocks.CRYING_OBSIDIAN, Blocks.REINFORCED_DEEPSLATE, Blocks.RESPAWN_ANCHOR);
   }

   private static record RedstoneSpot(BlockPos pos, boolean place) {
   }

   private static record Setup(Direction dir, BlockPos pistonPos, BlockPos redstonePos, boolean placePiston, boolean placeRedstone) {
   }
}
