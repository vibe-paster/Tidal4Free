package net.tidal.client.impl.module.combat;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.PistonBlock;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.GameMode;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.render.RenderWorldEvent;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.client.impl.inventory.SilentSwapType;
import net.tidal.client.impl.module.client.InteractionsModule;
import net.tidal.client.impl.module.client.ThemeModule;
import net.tidal.client.impl.module.combat.util.DamageUtil;
import net.tidal.client.impl.module.hud.NotificationsHudModule;
import net.tidal.client.impl.module.impl.ObsidianPlacerModule;
import net.tidal.client.impl.render.BoxRender;
import net.tidal.client.impl.render.Easing;
import net.tidal.client.impl.render.animation.Animation;
import net.tidal.client.impl.rotation.Rotation;
import net.tidal.client.impl.rotation.RotationUtil;
import net.tidal.client.impl.world.explosion.ExplosionTrace;
import net.tidal.client.impl.world.explosion.ExplosionUtil;
import net.tidal.client.util.world.WorldUtil;
import net.tidal.eventbus.annotation.EventListener;

public class PistonCrystalModule extends ObsidianPlacerModule {
   public static PistonCrystalModule INSTANCE;
   Config<Float> targetRange = (new NumberConfig.Builder("TargetRange")).setMin(1.0F).setMax(15.0F).setDefaultValue(10.0F).setFormat("m").setDescription("The range to search for targets").build();
   Config<Float> placeRange = (new NumberConfig.Builder("PlaceRange")).setMin(1.0F).setMax(6.0F).setDefaultValue(6.0F).setFormat("m").setDescription("The range to place the piston/base/redstone").build();
   Config<Float> breakRangeConfig = (new NumberConfig.Builder("BreakRange")).setMin(1.0F).setMax(6.0F).setDefaultValue(3.0F).setFormat("m").setDescription("The range to attack the pushed crystal").build();
   Config<Float> minDamage = (new NumberConfig.Builder("MinDamage")).setMin(0.0F).setMax(36.0F).setDefaultValue(6.0F).setDescription("The minimum crystal damage required to the target").build();
   Config<Boolean> autoBaseConfig = (new BooleanConfig.Builder("AutoBase")).setDescription("Places obsidian automatically if there's none at the base").setDefaultValue(true).build();
   Config<Integer> delayTicksConfig = (new NumberConfig.Builder("Delay")).setMin(0).setMax(20).setDefaultValue(10).setFormat(" ticks").setDescription("The delay between placement cycles").build();
   Config<Boolean> swingConfig = (new BooleanConfig.Builder("Swing")).setDescription("Swings the hand when placing/attacking").setDefaultValue(true).build();
   Config<Boolean> rotateConfig = (new BooleanConfig.Builder("Rotate")).setDescription("Rotates to face the piston direction before placing").setDefaultValue(true).build();
   Config<Float> rotateSpeedConfig = (new NumberConfig.Builder("RotateSpeed")).setMin(10.0F).setMax(360.0F).setDefaultValue(360.0F).setVisible(() -> this.rotateConfig.getValue()).setDescription("How fast PistonCrystal's own rotation turns toward the target each tick").build();
   Config<Float> rotateEaseConfig = (new NumberConfig.Builder("RotateEase")).setMin(0.05F).setMax(1.0F).setDefaultValue(1.0F).setVisible(() -> this.rotateConfig.getValue()).setDescription("How eagerly the turn closes the remaining distance each tick - 1.0 (homovore's own default) snaps straight there, lower values trail behind more").build();
   Config<Boolean> allowTopSetup = (new BooleanConfig.Builder("TopSetup")).setDescription("Also considers setups that push the crystal down onto the target's head from above").setDefaultValue(true).build();
   Config<Float> maxSelfDamage = (new NumberConfig.Builder("MaxSelfDamage")).setMin(0.0F).setMax(36.0F).setDefaultValue(8.0F).setDescription("The maximum crystal damage allowed to yourself").build();
   Config<Boolean> antiSuicide = (new BooleanConfig.Builder("AntiSuicide")).setDescription("Won't set up a placement that would kill you").setDefaultValue(true).build();
   Config<Float> predictTicks = (new NumberConfig.Builder("Predict")).setMin(0.0F).setMax(6.0F).setDefaultValue(2.0F).setFormat(" ticks").setDescription("How many ticks of the target's current horizontal velocity to project forward when searching for a setup - the full obsidian/piston/redstone/crystal sequence takes several ticks even at best speed, so aiming at where the target currently stands consistently lands behind a moving one").build();
   Config<Boolean> wallSafetyConfig = (new BooleanConfig.Builder("WallSafety")).setDescription("Also checks self-damage as if you were standing where the crystal itself will be, not just your actual current position - protects against ending up next to your own placement later (chasing the target into it, phasing/clipping against it)").setDefaultValue(true).build();
   private Entity target;
   private Setup pending;
   private Setup active;
   private int delayTicks;
   private int rotateHeld;
   private int waitTicks;
   private int pistonSlot;
   private int redstoneSlot;
   private int crystalSlot;
   private final Map<BlockPos, Animation> renderPositions = new ConcurrentHashMap();
   private final Set<BlockPos> knownBases = ConcurrentHashMap.newKeySet();
   private static final Direction[] HORIZONTAL;
   private static final String ROTATION_ID = "PistonCrystal";
   private static final int ROTATE_HOLD_TICKS = 2;
   private static final int EXTEND_TIMEOUT_TICKS = 10;
   private static final double BREAK_NUDGE = (double)0.0625F;
   private static final long RENDER_FADE_MS = 500L;

   public PistonCrystalModule() {
      super("PistonCrystal", "Pushes end crystals into targets using pistons", GuiCategory.COMBAT);
      INSTANCE = this;
   }

   public String getModuleData() {
      return this.target != null ? this.target.method_5477().getString() : super.getModuleData();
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
      this.active = null;
      this.delayTicks = 0;
      this.rotateHeld = 0;
      this.waitTicks = 0;
      this.renderPositions.clear();
      this.knownBases.clear();
      if (!this.checkNull()) {
         Managers.ROTATION.releaseMotionRotation("PistonCrystal");
      }

   }

   private void addRenderPosition(BlockPos pos) {
      this.fadeOutAnimations.remove(pos);
      Animation animation = new Animation(true, 500.0F);
      animation.reset();
      this.renderPositions.put(pos, animation);
   }

   private void fadeOutRenderPositions(Setup setup) {
      if (setup != null) {
         for(BlockPos pos : new BlockPos[]{setup.base(), setup.pistonPos(), setup.redstonePos(), setup.crystalPos()}) {
            Animation animation = (Animation)this.renderPositions.get(pos);
            if (animation != null) {
               animation.setState(false);
            }
         }

      }
   }

   @EventListener
   public void onRenderWorld(RenderWorldEvent.Post event) {
      this.renderPositions.entrySet().removeIf((entryx) -> !((Animation)entryx.getValue()).getState() && ((Animation)entryx.getValue()).getFactor() <= 0.01);
      int color = ThemeModule.INSTANCE.getPrimaryColor().getRGB();

      for(Map.Entry<BlockPos, Animation> entry : this.renderPositions.entrySet()) {
         float alpha = (float)Easing.SMOOTH_STEP.ease(((Animation)entry.getValue()).getFactor());
         BoxRender.FILL.render(event.getMatrixStack(), (BlockPos)entry.getKey(), color, alpha);
         Managers.BLOOM.glowBox(event.getMatrixStack(), new Box((BlockPos)entry.getKey()), color);
      }

   }

   private void notifyOutOfBlocks(String message) {
      this.sendErrorChatMessage(message);
      if (NotificationsHudModule.INSTANCE.isEnabled()) {
         NotificationsHudModule.INSTANCE.addNotification(message);
      }

   }

   public boolean isValid(Entity entity) {
      if (Managers.SOCIAL.isFriend(entity)) {
         return false;
      } else {
         if (entity instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity)entity;
            if (mc.getNetworkHandler() != null) {
               PlayerListEntry info = mc.getNetworkHandler().getPlayerListEntry(player.method_5667());
               if (info != null && (info.getGameMode() == GameMode.CREATIVE || info.getGameMode() == GameMode.SPECTATOR)) {
                  return false;
               }
            }
         }

         return super.isValid(entity);
      }
   }

   public boolean isPositionReserved(BlockPos pos) {
      return isSetupPosition(this.pending, pos) || isSetupPosition(this.active, pos) || this.knownBases.contains(pos);
   }

   private static boolean isSetupPosition(Setup setup, BlockPos pos) {
      return setup != null && (pos.equals(setup.base()) || pos.equals(setup.pistonPos()) || pos.equals(setup.redstonePos()));
   }

   @EventListener
   public void onTick(TickEvent.Pre event) {
      if (!this.checkNull() && !(mc.player.method_6032() <= 0.0F)) {
         if (!this.knownBases.isEmpty()) {
            this.knownBases.removeIf((pos) -> !this.isCrystalBaseBlock(mc.world.method_8320(pos)));
         }

         if (!mc.player.method_6115()) {
            if (this.active != null) {
               this.tickActive();
            } else if (this.delayTicks < (Integer)this.delayTicksConfig.getValue()) {
               ++this.delayTicks;
            } else {
               this.pistonSlot = this.findPistonSlot();
               if (this.pistonSlot == -1) {
                  this.notifyOutOfBlocks("No pistons found in inventory.");
                  this.disable();
               } else {
                  this.redstoneSlot = InventoryUtil.getHotbarItem(Items.REDSTONE_BLOCK).getSlot();
                  if (this.redstoneSlot == -1) {
                     this.notifyOutOfBlocks("No redstone blocks found in inventory.");
                     this.disable();
                  } else {
                     this.crystalSlot = InventoryUtil.getItemSlot(Items.END_CRYSTAL);
                     if (this.crystalSlot == -1) {
                        this.notifyOutOfBlocks("No end crystals found in inventory.");
                        this.disable();
                     } else {
                        this.target = this.findTarget();
                        if (this.target == null) {
                           this.clearPending();
                        } else {
                           Setup setup = this.findSetup();
                           if (setup == null) {
                              this.clearPending();
                           } else if (!this.breakCrystalsAround(setup.head())) {
                              if (this.pending == null || this.pending.outDir() != setup.outDir()) {
                                 this.rotateHeld = 0;
                              }

                              this.pending = setup;
                              if ((Boolean)this.rotateConfig.getValue()) {
                                 Vec3d eyePos = mc.player.method_33571();
                                 Vec3d lookTarget = eyePos.add(new Vec3d(setup.outDir().getUnitVector()));
                                 float[] rotations = RotationUtil.getRotationsTo(eyePos, lookTarget);
                                 Managers.ROTATION.requestMotionRotation("PistonCrystal", rotations[0], rotations[1], (Float)this.rotateSpeedConfig.getValue(), (Float)this.rotateEaseConfig.getValue(), false);
                                 if (Managers.ROTATION.isRotationSettled("PistonCrystal")) {
                                    ++this.rotateHeld;
                                 } else {
                                    this.rotateHeld = 0;
                                 }
                              } else {
                                 this.rotateHeld = 2;
                              }

                              if (this.rotateHeld >= 2) {
                                 this.place(setup, this.pistonSlot, this.redstoneSlot, this.crystalSlot);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void clearPending() {
      if (this.pending != null) {
         Managers.ROTATION.releaseMotionRotation("PistonCrystal");
         this.pending = null;
      }

      this.rotateHeld = 0;
   }

   private void tickActive() {
      ++this.waitTicks;
      BlockState pistonState = mc.world.method_8320(this.active.pistonPos());
      boolean extended = this.isPiston(pistonState) && pistonState.method_28498(PistonBlock.EXTENDED) && (Boolean)pistonState.method_11654(PistonBlock.EXTENDED);
      if (!extended) {
         BlockState crystalCell = mc.world.method_8320(this.active.crystalPos());
         extended = crystalCell.method_27852(Blocks.PISTON_HEAD) || crystalCell.method_27852(Blocks.MOVING_PISTON);
      }

      if (extended) {
         this.breakCrystalsAround(this.active.head());
         this.fadeOutRenderPositions(this.active);
         this.active = null;
      } else {
         if (this.waitTicks > 10) {
            this.breakCrystalsAround(this.active.head());
            this.fadeOutRenderPositions(this.active);
            this.active = null;
         }

      }
   }

   private Box predictedBoundingBox(Entity entity) {
      Vec3d velocity = entity.getVelocity();
      Vec3d offset = (new Vec3d(velocity.x, (double)0.0F, velocity.z)).multiply((double)(Float)this.predictTicks.getValue());
      return entity.method_5829().offset(offset);
   }

   private Setup findSetup() {
      Box bb = this.predictedBoundingBox(this.target);
      int minX = MathHelper.floor(bb.minX);
      int maxX = MathHelper.floor(bb.maxX - 1.0E-7);
      int minZ = MathHelper.floor(bb.minZ);
      int maxZ = MathHelper.floor(bb.maxZ - 1.0E-7);
      int feetY = MathHelper.floor(bb.minY);
      Vec3d eyePos = mc.player.method_33571();
      boolean lowPose = this.target.getHeight() <= 1.0F;
      Setup best = null;

      for(int bx = minX; bx <= maxX; ++bx) {
         for(int bz = minZ; bz <= maxZ; ++bz) {
            BlockPos cell = new BlockPos(bx, feetY, bz);
            BlockPos[] heads = lowPose ? new BlockPos[]{cell, cell.up()} : new BlockPos[]{cell.up()};

            for(BlockPos head : heads) {
               for(Direction dir : HORIZONTAL) {
                  Setup side = this.sideSetup(head, dir, eyePos);
                  if (side != null && (best == null || side.damage() > best.damage())) {
                     best = side;
                  }

                  if ((Boolean)this.allowTopSetup.getValue()) {
                     Setup top = this.topSetup(head, dir, eyePos);
                     if (top != null && (best == null || top.damage() > best.damage())) {
                        best = top;
                     }
                  }
               }
            }
         }
      }

      return best;
   }

   private Setup sideSetup(BlockPos head, Direction dir, Vec3d eyePos) {
      BlockPos crystalPos = head.offset(dir);
      BlockPos base = crystalPos.down();
      BlockPos pistonPos = head.offset(dir, 2);
      boolean placeBase = !this.isCrystalBaseBlock(mc.world.method_8320(base));
      if (placeBase && !this.canAutoBase(base)) {
         return null;
      } else if (mc.world.method_8320(crystalPos).method_26215() && mc.world.method_8320(head).method_26215()) {
         Vec3d explosionPos = new Vec3d((double)head.method_10263() + (double)0.5F, (double)head.method_10264(), (double)head.method_10260() + (double)0.5F);
         return this.buildSetup(dir, crystalPos, base, pistonPos, head, explosionPos, eyePos, placeBase);
      } else {
         return null;
      }
   }

   private Setup topSetup(BlockPos head, Direction dir, Vec3d eyePos) {
      BlockPos base = head.offset(dir);
      BlockPos crystalPos = base.up();
      BlockPos pistonPos = crystalPos.offset(dir);
      boolean placeBase = !this.isCrystalBaseBlock(mc.world.method_8320(base));
      if (placeBase && !this.canAutoBase(base)) {
         return null;
      } else if (!mc.world.method_8320(crystalPos).method_26215()) {
         return null;
      } else {
         BlockPos dest = head.up();
         Vec3d explosionPos = mc.world.method_8320(dest).method_26215() ? new Vec3d((double)dest.method_10263() + (double)0.5F, (double)dest.method_10264(), (double)dest.method_10260() + (double)0.5F) : new Vec3d((double)crystalPos.method_10263() + (double)0.5F - (double)dir.getOffsetX() * (double)0.5F, (double)crystalPos.method_10264(), (double)crystalPos.method_10260() + (double)0.5F - (double)dir.getOffsetZ() * (double)0.5F);
         return this.buildSetup(dir, crystalPos, base, pistonPos, head, explosionPos, eyePos, placeBase);
      }
   }

   private Setup buildSetup(Direction outDir, BlockPos crystalPos, BlockPos base, BlockPos pistonPos, BlockPos head, Vec3d explosionPos, Vec3d eyePos, boolean placeBase) {
      if (!this.canUsePistonPos(pistonPos)) {
         return null;
      } else {
         double placeRangeSq = (double)((Float)this.placeRange.getValue() * (Float)this.placeRange.getValue());
         if (eyePos.squaredDistanceTo(pistonPos.toCenterPos()) > placeRangeSq) {
            return null;
         } else if (eyePos.squaredDistanceTo(base.toCenterPos()) > placeRangeSq) {
            return null;
         } else {
            Box crystalBox = new Box(explosionPos.x - (double)1.0F, explosionPos.y, explosionPos.z - (double)1.0F, explosionPos.x + (double)1.0F, explosionPos.y + (double)2.0F, explosionPos.z + (double)1.0F);
            double breakRangeSq = (double)((Float)this.breakRangeConfig.getValue() * (Float)this.breakRangeConfig.getValue());
            if (squaredDistanceToBox(eyePos, crystalBox) > breakRangeSq) {
               return null;
            } else {
               float damage = this.calcCrystalDamage(this.target, explosionPos);
               if (damage < (Float)this.minDamage.getValue()) {
                  return null;
               } else {
                  float selfDamage = this.calcCrystalDamage(mc.player, explosionPos);
                  if (selfDamage > (Float)this.maxSelfDamage.getValue()) {
                     return null;
                  } else if ((Boolean)this.antiSuicide.getValue() && selfDamage >= DamageUtil.getHealth(mc.player)) {
                     return null;
                  } else {
                     if ((Boolean)this.wallSafetyConfig.getValue()) {
                        float worstCaseSelfDamage = this.calcWorstCaseSelfDamage(explosionPos, crystalPos);
                        if (worstCaseSelfDamage > (Float)this.maxSelfDamage.getValue() || (Boolean)this.antiSuicide.getValue() && worstCaseSelfDamage >= DamageUtil.getHealth(mc.player)) {
                           return null;
                        }
                     }

                     RedstoneSpot redstone = this.findRedstoneSpot(pistonPos, outDir, explosionPos, eyePos, placeRangeSq);
                     if (redstone == null) {
                        return null;
                     } else {
                        return new Setup(outDir, pistonPos, redstone.pos(), crystalPos, base, head, redstone.place(), placeBase, damage);
                     }
                  }
               }
            }
         }
      }
   }

   private RedstoneSpot findRedstoneSpot(BlockPos pistonPos, Direction outDir, Vec3d explosionPos, Vec3d eyePos, double placeRangeSq) {
      BlockPos above = pistonPos.up();
      BlockPos inDir = pistonPos.offset(outDir);
      BlockPos cw = pistonPos.offset(outDir.rotateYClockwise());
      BlockPos ccw = pistonPos.offset(outDir.rotateYCounterclockwise());
      BlockPos below = pistonPos.down();
      if (this.isRedstoneBlock(mc.world.method_8320(above))) {
         return new RedstoneSpot(above, false);
      } else if (this.isRedstoneBlock(mc.world.method_8320(inDir))) {
         return new RedstoneSpot(inDir, false);
      } else if (this.isRedstoneBlock(mc.world.method_8320(cw))) {
         return new RedstoneSpot(cw, false);
      } else if (this.isRedstoneBlock(mc.world.method_8320(ccw))) {
         return new RedstoneSpot(ccw, false);
      } else if (this.isRedstoneBlock(mc.world.method_8320(below))) {
         return new RedstoneSpot(below, false);
      } else {
         BlockPos fallback = null;

         for(BlockPos pos : new BlockPos[]{above, inDir, cw, ccw, below}) {
            if (this.canPlaceBlock(pos, Blocks.REDSTONE_BLOCK) && eyePos.squaredDistanceTo(pos.toCenterPos()) <= placeRangeSq) {
               if (this.isRedstoneSafe(pos, explosionPos)) {
                  return new RedstoneSpot(pos, true);
               }

               if (fallback == null) {
                  fallback = pos;
               }
            }
         }

         return fallback == null ? null : new RedstoneSpot(fallback, true);
      }
   }

   private boolean isRedstoneSafe(BlockPos pos, Vec3d explosionPos) {
      Vec3d to = pos.toCenterPos();
      if (explosionPos.squaredDistanceTo(to) > (double)36.0F) {
         return true;
      } else {
         Vec3d diff = to.subtract(explosionPos);
         int steps = (int)Math.ceil(diff.length() / (double)0.25F);
         long last = Long.MIN_VALUE;
         BlockPos.Mutable cursor = new BlockPos.Mutable();

         for(int i = 1; i < steps; ++i) {
            double s = (double)i / (double)steps;
            cursor.set(MathHelper.floor(explosionPos.x + diff.x * s), MathHelper.floor(explosionPos.y + diff.y * s), MathHelper.floor(explosionPos.z + diff.z * s));
            long key = cursor.method_10063();
            if (key != last) {
               last = key;
               if (cursor.equals(pos)) {
                  break;
               }

               if (mc.world.method_8320(cursor).method_26204().getBlastResistance() >= 600.0F) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   private boolean canUsePistonPos(BlockPos pos) {
      return this.isPiston(mc.world.method_8320(pos)) || this.canPlaceBlock(pos, Blocks.PISTON);
   }

   private boolean canAutoBase(BlockPos base) {
      return (Boolean)this.autoBaseConfig.getValue() && this.findBestObbySlot() != -1 && this.canPlaceBlock(base, this.getCurrentObbyBlock());
   }

   private boolean isPiston(BlockState state) {
      return state.method_27852(Blocks.PISTON) || state.method_27852(Blocks.STICKY_PISTON);
   }

   private boolean isCrystalBaseBlock(BlockState state) {
      return state.method_27852(Blocks.OBSIDIAN) || state.method_27852(Blocks.BEDROCK);
   }

   private boolean isRedstoneBlock(BlockState state) {
      return state.method_27852(Blocks.REDSTONE_BLOCK);
   }

   private static double squaredDistanceToBox(Vec3d p, Box box) {
      double dx = p.x < box.minX ? box.minX - p.x : (p.x > box.maxX ? p.x - box.maxX : (double)0.0F);
      double dy = p.y < box.minY ? box.minY - p.y : (p.y > box.maxY ? p.y - box.maxY : (double)0.0F);
      double dz = p.z < box.minZ ? box.minZ - p.z : (p.z > box.maxZ ? p.z - box.maxZ : (double)0.0F);
      return dx * dx + dy * dy + dz * dz;
   }

   private int findPistonSlot() {
      int slot = InventoryUtil.getHotbarItem(Items.PISTON).getSlot();
      return slot != -1 ? slot : InventoryUtil.getHotbarItem(Items.STICKY_PISTON).getSlot();
   }

   private void place(Setup setup, int pistonSlot, int redstoneSlot, int crystalSlot) {
      if (!setup.placeBase() || this.runSingleObbyPlacementDirect(setup.base())) {
         this.addRenderPosition(setup.base());
         this.knownBases.add(setup.base());
         Block pistonBlock = mc.player.method_31548().method_5438(pistonSlot).getItem() == Items.STICKY_PISTON ? Blocks.STICKY_PISTON : Blocks.PISTON;
         boolean prevInteractRotate = (Boolean)InteractionsModule.INSTANCE.getInteractRotate().getValue();
         InteractionsModule.INSTANCE.getInteractRotate().setValue(false);
         boolean[] pistonPlacedHolder = new boolean[]{false};

         try {
            Managers.ROTATION.withClientRotation(() -> pistonPlacedHolder[0] = this.runSingleBlockPlacementDirect(setup.pistonPos(), pistonBlock, pistonSlot));
         } finally {
            InteractionsModule.INSTANCE.getInteractRotate().setValue(prevInteractRotate);
         }

         boolean pistonPlaced = pistonPlacedHolder[0];
         if (pistonPlaced) {
            this.addRenderPosition(setup.pistonPos());
            if (!setup.placeRedstone() || this.runSingleBlockPlacementDirect(setup.redstonePos(), Blocks.REDSTONE_BLOCK, redstoneSlot)) {
               this.addRenderPosition(setup.redstonePos());
               this.placeCrystal(setup.base(), crystalSlot);
               this.addRenderPosition(setup.crystalPos());
               Managers.ROTATION.releaseMotionRotation("PistonCrystal");
               this.pending = null;
               this.rotateHeld = 0;
               this.active = setup;
               this.waitTicks = 0;
               this.delayTicks = 0;
            }
         }
      }
   }

   private void placeCrystal(BlockPos base, int slot) {
      if (Managers.INVENTORY.startSwap(slot, SilentSwapType.HOTBAR)) {
         Vec3d hitVec = base.toCenterPos().add((double)0.0F, (double)0.5F, (double)0.0F);
         BlockHitResult result = new BlockHitResult(hitVec, Direction.UP, base, false);
         this.sendSequencedPacket((id) -> new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, result, id));
         if ((Boolean)this.swingConfig.getValue()) {
            mc.player.method_6104(Hand.MAIN_HAND);
         } else {
            this.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
         }

         Managers.INVENTORY.endSwap(SilentSwapType.HOTBAR);
      }
   }

   private boolean breakCrystalsAround(BlockPos head) {
      Vec3d eyePos = mc.player.method_33571();
      double breakRangeSq = (double)((Float)this.breakRangeConfig.getValue() * (Float)this.breakRangeConfig.getValue());
      Box area = (new Box(head)).expand((double)1.0F);
      boolean found = false;

      for(EndCrystalEntity crystal : WorldUtil.collectEntitiesInBox(EndCrystalEntity.class, area, (Predicate)null)) {
         found = true;
         if (squaredDistanceToBox(eyePos, crystal.method_5829()) <= breakRangeSq) {
            this.attackBlockingCrystal(crystal);
         }
      }

      return found;
   }

   private void attackBlockingCrystal(EndCrystalEntity crystal) {
      Vec3d eyePos = mc.player.method_33571();
      Vec3d hit = this.closestPointOnBox(eyePos, crystal.method_5829());
      float[] rotations = RotationUtil.getRotationsTo(eyePos, hit);
      if (this.canHitCrystal(crystal, rotations[0], rotations[1])) {
         Managers.ROTATION.setSilentRotation(new Rotation(rotations[0], rotations[1]));
         this.sendAttackPackets(crystal, (Boolean)this.swingConfig.getValue());
      }
   }

   private boolean canHitCrystal(EndCrystalEntity crystal, float yaw, float pitch) {
      Box bb = crystal.method_5829();
      Vec3d eyePos = mc.player.method_33571();
      if (bb.contains(eyePos.x, eyePos.y, eyePos.z)) {
         return true;
      } else {
         Vec3d look = RotationUtil.getRotationVector(yaw, pitch);
         Vec3d reachEnd = eyePos.add(look.multiply((double)(Float)this.breakRangeConfig.getValue()));
         return bb.raycast(eyePos, reachEnd).isPresent();
      }
   }

   private Vec3d closestPointOnBox(Vec3d eyePos, Box box) {
      boolean minX = eyePos.x < box.minX;
      boolean maxX = eyePos.x > box.maxX;
      boolean minZ = eyePos.z < box.minZ;
      boolean maxZ = eyePos.z > box.maxZ;
      double x = MathHelper.clamp(eyePos.x, box.minX, box.maxX);
      double y = MathHelper.clamp(eyePos.y, box.minY, box.maxY);
      double z = MathHelper.clamp(eyePos.z, box.minZ, box.maxZ);
      if (minX) {
         x += (double)0.0625F;
      } else if (maxX) {
         x -= (double)0.0625F;
      }

      if (minZ) {
         z += (double)0.0625F;
      } else if (maxZ) {
         z -= (double)0.0625F;
      }

      return new Vec3d(x, y, z);
   }

   private float calcCrystalDamage(Entity entity, Vec3d explosionPos) {
      float var10000;
      if (entity instanceof LivingEntity living) {
         var10000 = (float)ExplosionUtil.crystalDamageToEntity(mc.world, living, explosionPos);
      } else {
         var10000 = 0.0F;
      }

      return var10000;
   }

   private float calcWorstCaseSelfDamage(Vec3d explosionPos, BlockPos crystalPos) {
      Box realBox = mc.player.method_5829();
      double halfWidth = (realBox.maxX - realBox.minX) / (double)2.0F;
      double height = realBox.maxY - realBox.minY;
      Vec3d worstCasePos = crystalPos.toCenterPos();
      Box worstCaseBox = new Box(worstCasePos.x - halfWidth, worstCasePos.y, worstCasePos.z - halfWidth, worstCasePos.x + halfWidth, worstCasePos.y + height, worstCasePos.z + halfWidth);
      float damage = ExplosionTrace.getDamageToPos(mc.world, explosionPos, worstCasePos, worstCaseBox, 12.0F, false);
      return ExplosionUtil.getAppliedDamageToEntity(mc.player, damage);
   }

   private Entity findTarget() {
      double rangeSq = (double)((Float)this.targetRange.getValue() * (Float)this.targetRange.getValue());
      Entity best = null;
      double bestDist = Double.MAX_VALUE;

      for(Entity entity : mc.world.getEntities()) {
         if (this.isValid(entity)) {
            double dist = mc.player.method_5858(entity);
            if (!(dist > rangeSq) && dist < bestDist) {
               bestDist = dist;
               best = entity;
            }
         }
      }

      return best;
   }

   public boolean isPhased(Entity entity) {
      Box bb = entity.method_5829().contract(0.001);
      int minX = MathHelper.floor(bb.minX);
      int maxX = MathHelper.floor(bb.maxX);
      int minY = MathHelper.floor(bb.minY);
      int maxY = MathHelper.floor(bb.maxY);
      int minZ = MathHelper.floor(bb.minZ);
      int maxZ = MathHelper.floor(bb.maxZ);
      BlockPos.Mutable cursor = new BlockPos.Mutable();

      for(int x = minX; x <= maxX; ++x) {
         for(int y = minY; y <= maxY; ++y) {
            for(int z = minZ; z <= maxZ; ++z) {
               cursor.set(x, y, z);
               BlockState state = mc.world.method_8320(cursor);
               if (!state.method_26215()) {
                  VoxelShape shape = state.method_26220(mc.world, cursor);
                  if (!shape.isEmpty() && shape.getBoundingBox().offset(cursor).intersects(bb)) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   public boolean isSurrounded(Entity entity) {
      Box bb = entity.method_5829();
      int minX = MathHelper.floor(bb.minX);
      int maxX = MathHelper.floor(bb.maxX - 1.0E-7);
      int minZ = MathHelper.floor(bb.minZ);
      int maxZ = MathHelper.floor(bb.maxZ - 1.0E-7);
      int feetY = MathHelper.floor(bb.minY);

      for(int bx = minX; bx <= maxX; ++bx) {
         for(int bz = minZ; bz <= maxZ; ++bz) {
            for(int y = feetY; y <= feetY + 1; ++y) {
               BlockPos cell = new BlockPos(bx, y, bz);

               for(Direction dir : HORIZONTAL) {
                  BlockPos neighbor = cell.offset(dir);
                  if ((neighbor.method_10263() < minX || neighbor.method_10263() > maxX || neighbor.method_10260() < minZ || neighbor.method_10260() > maxZ) && !this.isCrystalBaseBlock(mc.world.method_8320(neighbor))) {
                     return false;
                  }
               }
            }
         }
      }

      return true;
   }

   static {
      HORIZONTAL = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
   }

   private static record RedstoneSpot(BlockPos pos, boolean place) {
   }

   private static record Setup(Direction outDir, BlockPos pistonPos, BlockPos redstonePos, BlockPos crystalPos, BlockPos base, BlockPos head, boolean placeRedstone, boolean placeBase, float damage) {
   }
}
