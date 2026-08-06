package net.tidal.client.impl.module.combat;

import it.unimi.dsi.fastutil.ints.IntListIterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import lombok.Generated;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.EndCrystalItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitiesDestroyS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.ExperienceOrbSpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.ItemPickupAnimationS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.ConfigBuilder;
import net.tidal.client.api.config.ConfigGroup;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.config.ToggleableConfigGroup;
import net.tidal.client.api.math.NanoTimer;
import net.tidal.client.api.math.Timer;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.ac.AntiCheatMode;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.network.EntitySpawnEvent;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.impl.event.render.RenderWorldEvent;
import net.tidal.client.impl.interact.PlaceInteraction;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.client.impl.inventory.SilentSwapType;
import net.tidal.client.impl.inventory.SwapHandler;
import net.tidal.client.impl.mining.MiningData;
import net.tidal.client.impl.module.client.AnimationsModule;
import net.tidal.client.impl.module.client.AntiCheatModule;
import net.tidal.client.impl.module.client.ThemeModule;
import net.tidal.client.impl.module.combat.crystal.CrystalCalcManager;
import net.tidal.client.impl.module.combat.crystal.CrystalData;
import net.tidal.client.impl.module.combat.crystal.CrystalOptimizer;
import net.tidal.client.impl.module.combat.util.DamageUtil;
import net.tidal.client.impl.module.impl.ObsidianPlacerModule;
import net.tidal.client.impl.module.world.SpeedMineModule;
import net.tidal.client.impl.network.NetworkUtil;
import net.tidal.client.impl.render.BoxRender;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Easing;
import net.tidal.client.impl.render.animation.Animation;
import net.tidal.client.impl.render.animation.Smoother;
import net.tidal.client.impl.rotation.ClientRotationEvent;
import net.tidal.client.impl.rotation.RotateMode;
import net.tidal.client.impl.rotation.Rotation;
import net.tidal.client.impl.rotation.RotationUtil;
import net.tidal.client.impl.world.EntityState;
import net.tidal.client.impl.world.LivingEntityState;
import net.tidal.client.impl.world.explosion.ExplosionUtil;
import net.tidal.client.util.math.PerSecond;
import net.tidal.client.util.math.QueueAverage;
import net.tidal.client.util.world.WorldUtil;
import net.tidal.eventbus.annotation.EventListener;

public class AutoCrystalModule extends ObsidianPlacerModule {
   public static AutoCrystalModule INSTANCE;
   Config<Boolean> multitaskConfig = (new BooleanConfig.Builder("Multitask")).setDescription("Allows using items while interacting").setDefaultValue(true).build();
   Config<Boolean> swingConfig = (new BooleanConfig.Builder("Swing")).setDescription("Swings the hand when attacking").setDefaultValue(true).build();
   Config<Float> targetRange = (new NumberConfig.Builder("TargetRange")).setMin(1.0F).setMax(15.0F).setDefaultValue(10.0F).setFormat("m").setDescription("The range to target entities").build();
   Config<Integer> extrapolateTicks = (new NumberConfig.Builder("Extrapolate")).setMin(0).setDefaultValue(0).setMax(10).setFormat(" ticks").setDescription("The number of ticks ahead to predict movement").build();
   Config<Boolean> targetNakeds;
   Config<Void> targetConfig;
   Config<Float> breakRange;
   Config<Float> breakTrace;
   Config<Integer> breakDelay;
   Config<Integer> ticksExisted;
   Config<Void> breakConfig;
   Config<Float> placeRange;
   Config<Float> placeTrace;
   Config<Integer> placeLimit;
   Config<Boolean> placeLimitGroup;
   Config<Boolean> protocolPlace;
   Config<Boolean> basePlace;
   Config<Boolean> placeBloom;
   Config<Void> placeConfig;
   Config<Integer> baseDelayConfig;
   Config<Boolean> baseDelayGroup;
   Config<Boolean> sequentialBreak;
   Config<Boolean> sequentialPlace;
   Config<Boolean> predictAttack;
   Config<Void> sequentialConfig;
   Config<Timing> predictPlace;
   Config<Boolean> cevBreak;
   Config<Boolean> targetItems;
   Config<Integer> prePlace;
   Config<Void> antiSurroundConfig;
   Config<Float> minDamage;
   Config<Float> maxSelfDamage;
   Config<Boolean> overrideConfig;
   Config<Float> armorMultiplier;
   Config<Float> damageMultiplier;
   Config<Boolean> ignoreTerrain;
   Config<Void> damageConfig;
   Config<Float> damageSyncMinRate;
   Config<Boolean> damageSyncGroup;
   Config<RotateMode> rotateConfig;
   Config<Boolean> autoSwap;
   Config<Boolean> swapBack;
   Config<Boolean> silentSwap;
   Config<Boolean> antiWeakness;
   Config<SilentSwapType> silentType;
   Config<Void> swapConfig;
   private final CrystalCalcManager crystalCalc;
   private static final Box FULL_CRYSTAL_BB = new Box((double)-0.5F, (double)0.0F, (double)-0.5F, (double)0.5F, (double)2.0F, (double)0.5F);
   private static final Box HALF_CRYSTAL_BB = new Box((double)-0.5F, (double)0.0F, (double)-0.5F, (double)0.5F, (double)1.0F, (double)0.5F);
   private final CrystalOptimizer optimizer;
   private CrystalData<EntityState> currentAttack;
   private CrystalData<BlockPos> currentPlace;
   private final SwapHandler autoSwapHandler;
   private final Timer attackTimer;
   private final Timer attackSpeedTimer;
   private final Timer baseDelayTimer;
   private final Timer placeDelayTimer;
   private final ConcurrentMap<Integer, Long> attackPackets;
   private final ConcurrentMap<PlaceInteraction, Long> placePackets;
   private final AtomicInteger crystalsPlaced;
   private boolean silentRotated;
   private final QueueAverage breakTime;
   private final PerSecond cps;
   private final ConcurrentMap<BlockPos, CrystalData<BlockPos>> fadeAnimations;
   private final Smoother trackX;
   private final Smoother trackY;
   private final Smoother trackZ;
   private final Animation trackAnim;
   private Vec3d lastTrackedCenter;
   private boolean trackingInitialized;
   private long highestId;

   public AutoCrystalModule() {
      super("AutoCrystal", new String[]{"CrystalAura"}, "Best CA on the market", GuiCategory.COMBAT);
      ConfigBuilder var10001 = (new BooleanConfig.Builder("Nakeds")).setDescription("Targets nakeds");
      Config var10002 = this.targetPlayers;
      Objects.requireNonNull(var10002);
      this.targetNakeds = var10001.setVisible(var10002::getValue).setDefaultValue(true).build();
      this.targetConfig = (new ConfigGroup.Builder("Target")).addAll(this.targetRange, this.extrapolateTicks, this.targetPlayers, this.targetNakeds, this.targetHostiles, this.targetPassives).build();
      this.breakRange = (new NumberConfig.Builder("BreakRange")).setMin(1.0F).setMax(6.0F).setDefaultValue(4.0F).setFormat("m").setDescription("The range to break crystals").build();
      this.breakTrace = (new NumberConfig.Builder("BreakTrace")).setMin(0.0F).setMax(6.0F).setDefaultValue(3.0F).setFormat("m").setDescription("The range to break crystals through walls").build();
      this.breakDelay = (new NumberConfig.Builder("BreakDelay")).setMin(0).setMax(1000).setDefaultValue(100).setFormat("ms").setDescription("The delay between breaking crystals").build();
      this.ticksExisted = (new NumberConfig.Builder("MinExisted")).setMin(0).setMax(10).setDefaultValue(0).setFormat(" ticks").setDescription("The minimum ticks existed before breaking crystals").build();
      this.breakConfig = (new ConfigGroup.Builder("Break")).addAll(this.breakRange, this.breakTrace, this.breakDelay, this.ticksExisted).build();
      this.placeRange = (new NumberConfig.Builder("PlaceRange")).setMin(1.0F).setMax(6.0F).setDefaultValue(4.0F).setFormat("m").setDescription("The range to place crystals").build();
      this.placeTrace = (new NumberConfig.Builder("PlaceTrace")).setMin(0.0F).setMax(6.0F).setDefaultValue(3.0F).setFormat("m").setDescription("The range to place crystals through walls").build();
      this.placeLimit = (new NumberConfig.Builder("Limit")).setMin(1).setMax(10).setDefaultValue(2).setDescription("The limit of crystal placements per tick").build();
      this.placeLimitGroup = (new ToggleableConfigGroup.Builder("PlaceLimit")).addAll(this.placeLimit).setDefaultValue(true).setDescription("Caps crystal placements per tick - disable for no limit").build();
      this.protocolPlace = (new BooleanConfig.Builder("Protocol")).setDescription("Prevents placements in 1x1 areas").setDefaultValue(false).build();
      this.basePlace = (new BooleanConfig.Builder("Support")).setDescription("Places an obsidian block if there is none").setDefaultValue(false).build();
      this.placeBloom = (new BooleanConfig.Builder("Bloom")).setDescription("Adds a radiant glow (see Animations > Bloom) around the placement preview box").setDefaultValue(true).build();
      this.placeConfig = (new ConfigGroup.Builder("Place")).addAll(this.placeRange, this.placeTrace, this.placeLimitGroup, this.protocolPlace, this.basePlace, this.placeBloom).build();
      this.baseDelayConfig = (new NumberConfig.Builder("PlacementDelay")).setMin(0).setMax(2000).setDefaultValue(200).setFormat("ms").setDescription("The delay between proactive obsidian base placements").build();
      this.baseDelayGroup = (new ToggleableConfigGroup.Builder("BasePlace")).addAll(this.baseDelayConfig).setDefaultValue(false).setDescription("Proactively places obsidian in the ideal spot for a future crystal placement, ahead of actually needing it").build();
      this.sequentialBreak = (new BooleanConfig.Builder("InstantBreak")).setDescription("Breaks immediately after a placement").setDefaultValue(false).build();
      this.sequentialPlace = (new BooleanConfig.Builder("InstantPlace")).setDescription("Places immediately after breaking a crystal").setDefaultValue(false).build();
      this.predictAttack = (new BooleanConfig.Builder("PredictAttack")).setDescription("Attempts to predict the next attack (works better on low ping)").setDefaultValue(false).build();
      this.sequentialConfig = (new ConfigGroup.Builder("Sequential")).addAll(this.sequentialBreak, this.sequentialPlace, this.predictAttack).build();
      this.predictPlace = (new EnumConfig.Builder<Timing>("PredictPlace")).setValues(AutoCrystalModule.Timing.values()).setDescription("Attempts to predict the next place").setDefaultValue(AutoCrystalModule.Timing.OFF).build();
      this.cevBreak = (new BooleanConfig.Builder("CevBreak")).setDescription("Targets crystal placements above the target").setDefaultValue(false).build();
      this.targetItems = (new BooleanConfig.Builder("TargetItems")).setDescription("Targets dropped items blocking placements").setDefaultValue(false).build();
      this.prePlace = (new NumberConfig.Builder("PrePlace")).setMin(0).setMax(10).setDefaultValue(5).setFormat(" ticks").setDescription("Ticks before predicting placement").setVisible(() -> this.targetItems.getValue()).build();
      this.antiSurroundConfig = (new ConfigGroup.Builder("SurroundBreak")).addAll(this.predictPlace, this.cevBreak, this.targetItems, this.prePlace).build();
      this.minDamage = (new NumberConfig.Builder("MinDamage")).setMin(2.0F).setMax(10.0F).setDefaultValue(4.0F).setDescription("The minimum damage to consider crystals").build();
      this.maxSelfDamage = (new NumberConfig.Builder("MaxSelfDamage")).setMin(2.0F).setMax(20.0F).setDefaultValue(12.0F).setDescription("The maximum damage a crystal can do to the player").build();
      this.overrideConfig = (new BooleanConfig.Builder("Override")).setDescription("Allows overriding minimum damage (e.g. allows crystal spam)").setDefaultValue(true).build();
      this.armorMultiplier = (new NumberConfig.Builder("ArmorMultiplier")).setMin(1.0F).setMax(5.0F).setDefaultValue(1.0F).setFormat("x").setVisible(() -> this.overrideConfig.getValue()).setDescription("The minimum armor damage to consider spamming crystals").build();
      this.damageMultiplier = (new NumberConfig.Builder("DamageMultiplier")).setMin(1.0F).setMax(5.0F).setDefaultValue(1.0F).setFormat("x").setVisible(() -> this.overrideConfig.getValue()).setDescription("Place if we can kill target in this many crystals").build();
      this.ignoreTerrain = (new BooleanConfig.Builder("IgnoreTerrain")).setDescription("Ignores blast-resistant<600 terrain (dirt, stone, etc.) during damage calculations - obsidian/bedrock-tier blocks still block regardless").setDefaultValue(true).build();
      this.damageConfig = (new ConfigGroup.Builder("Damage")).addAll(this.minDamage, this.maxSelfDamage, this.overrideConfig, this.armorMultiplier, this.damageMultiplier, this.ignoreTerrain).build();
      this.damageSyncMinRate = (new NumberConfig.Builder("MinRate")).setMin(0.5F).setMax(10.0F).setDefaultValue(2.5F).setFormat("/s").setDescription("The slowest placement rate used for minimal-damage placements").build();
      this.damageSyncGroup = (new ToggleableConfigGroup.Builder("DamageSync")).addAll(this.damageSyncMinRate).setDefaultValue(false).setDescription("Paces placement speed by how lethal each placement is - full speed when it could kill, throttled down to MinRate when it'd barely scratch them").build();
      this.rotateConfig = (new EnumConfig.Builder<RotateMode>("Rotate")).setValues(RotateMode.values()).setDescription("Rotates to before interacting").setDefaultValue(RotateMode.OFF).build();
      this.autoSwap = (new BooleanConfig.Builder("AutoSwap")).setDescription("Automatically swaps to crystals before placing").setDefaultValue(false).build();
      this.swapBack = (new BooleanConfig.Builder("SwapBack")).setVisibilityDependant(true).setDescription("Swaps back to your previously held slot").setVisible(() -> this.autoSwap.getValue()).setDefaultValue(false).build();
      this.silentSwap = (new BooleanConfig.Builder("SilentSwap")).setVisibilityDependant(true).setDescription("Silently swaps to crystals before placing").setVisible(() -> this.autoSwap.getValue()).setDefaultValue(false).build();
      this.antiWeakness = (new BooleanConfig.Builder("AntiWeakness")).setVisibilityDependant(true).setDescription("Swaps to sword before attacking crystals").setVisible(() -> (Boolean)this.autoSwap.getValue() && (Boolean)this.silentSwap.getValue()).setDefaultValue(false).build();
      this.silentType = (new EnumConfig.Builder<SilentSwapType>("Swap")).setValues(SilentSwapType.values()).setDescription("The silent swap type").setVisible(() -> (Boolean)this.autoSwap.getValue() && (Boolean)this.silentSwap.getValue()).setDefaultValue(SilentSwapType.HOTBAR).build();
      this.swapConfig = (new ConfigGroup.Builder("Swap")).addAll(this.autoSwap, this.silentSwap, this.antiWeakness, this.silentType).build();
      this.optimizer = new CrystalOptimizer();
      this.autoSwapHandler = new SwapHandler();
      this.attackTimer = new NanoTimer();
      this.attackSpeedTimer = new NanoTimer();
      this.baseDelayTimer = new NanoTimer();
      this.placeDelayTimer = new NanoTimer();
      this.attackPackets = new ConcurrentHashMap();
      this.placePackets = new ConcurrentHashMap();
      this.crystalsPlaced = new AtomicInteger();
      this.breakTime = new QueueAverage(20, 1000L);
      this.cps = new PerSecond();
      this.fadeAnimations = new ConcurrentHashMap();
      this.trackX = new Smoother();
      this.trackY = new Smoother();
      this.trackZ = new Smoother();
      this.trackAnim = new Animation(false, 250.0F);
      this.crystalCalc = new CrystalCalcManager(this);
      INSTANCE = this;
   }

   public void onDisable() {
      super.onDisable();
      this.currentAttack = null;
      this.currentPlace = null;
      this.attackPackets.clear();
      this.placePackets.clear();
      this.silentRotated = false;
   }

   public String getModuleData() {
      return !this.isRunning() ? super.getModuleData() : String.format("%sms, %s", DECIMAL.format(this.breakTime.average()), this.cps.getPerSecond());
   }

   @EventListener(
      priority = 2147483642
   )
   public void onTick(TickEvent.Pre event) {
      if (!this.checkNull() && !mc.player.method_7325()) {
         this.tickPendingPlacement();
         List<CrystalData<BlockPos>> latestCrystalBases = this.crystalCalc.getBaseResults();
         List<CrystalData<EntityState>> latestCrystalEntities = this.crystalCalc.getEntityResults();
         this.currentAttack = this.<EntityState>getBestCrystal(latestCrystalEntities);
         List<CrystalData<BlockPos>> placements = this.crystalCalc.getBasePlacements();
         this.currentPlace = this.<BlockPos>getBestCrystal((Boolean)this.basePlace.getValue() && placements.isEmpty() ? latestCrystalBases : placements);
         this.runProactiveBasePlace(latestCrystalBases, placements);
      } else {
         this.crystalCalc.cancelRun();
         this.currentAttack = null;
         this.currentPlace = null;
      }
   }

   private void runProactiveBasePlace(List<CrystalData<BlockPos>> baseCandidates, List<CrystalData<BlockPos>> readyPlacements) {
      if ((Boolean)this.baseDelayGroup.getValue() && readyPlacements.isEmpty()) {
         if (this.baseDelayTimer.hasPassed((Number)this.baseDelayConfig.getValue())) {
            List<CrystalData<BlockPos>> placeable = baseCandidates.stream().filter((data) -> this.canEverPlaceBase((BlockPos)data.getValue())).toList();
            CrystalData<BlockPos> best = this.<BlockPos>getBestCrystal(placeable);
            if (best != null) {
               LivingEntityState target = best.getTarget();
               if (target == null || !(mc.player.method_5707(target.getPos()) > (double)MathHelper.square((Float)this.placeRange.getValue() * 2.0F))) {
                  BlockPos pos = best.getValue();
                  if (!this.canUseOnBlock(pos)) {
                     boolean placed = AntiCheatModule.INSTANCE.getMode() == AntiCheatMode.NCP ? this.requestStagedObbyPlacement(pos) : this.runSingleObbyPlacement(pos);
                     if (placed) {
                        this.baseDelayTimer.reset();
                     }

                  }
               }
            }
         }
      }
   }

   private boolean canEverPlaceBase(BlockPos pos) {
      BlockPos p2 = pos.up();
      if ((Boolean)this.protocolPlace.getValue() && !mc.world.method_8320(p2.up()).method_26215()) {
         return false;
      } else {
         BlockState state2 = mc.world.method_8320(p2);
         return state2.method_26215() || state2.method_27852(Blocks.FIRE);
      }
   }

   @EventListener
   public void onTickPost(TickEvent.Post event) {
      if (!this.checkNull()) {
         this.crystalsPlaced.set(0);
         this.crystalCalc.runCalc();
      }
   }

   @EventListener(
      priority = 2147483642
   )
   public void onClientRotation(ClientRotationEvent event) {
      if (!this.checkNull() && !event.isCanceled() && !mc.player.method_7325()) {
         float[] pendingRot = this.getPendingRotation();
         if (pendingRot != null) {
            event.cancel();
            event.setYaw(pendingRot[0]);
            event.setPitch(pendingRot[1]);
            this.markPendingRotationSent();
         } else {
            float[] rotations = null;
            this.silentRotated = false;
            Hand hand = this.getCrystalHand();
            if (this.currentAttack != null) {
               rotations = this.runAttack(this.currentAttack, hand);
            }

            if (this.currentPlace != null) {
               rotations = this.runPlace(this.currentPlace, hand);
            } else if (SpeedMineModule.INSTANCE.isUsedByAutoMine() && this.predictPlace.getValue() != AutoCrystalModule.Timing.OFF) {
               MiningData currentMine = SpeedMineModule.INSTANCE.getMainMiningBlock();
               CrystalData.Immediate<BlockPos> prePlaceData = this.validateMiningData(currentMine);
               if (prePlaceData != null) {
                  this.currentPlace = prePlaceData;
                  rotations = this.runPlaceInternal(prePlaceData, hand);
               }
            }

            if (this.silentRotated) {
               Managers.ROTATION.resetSilentRotation();
            } else {
               if (rotations != null && this.rotateConfig.getValue() == RotateMode.NORMAL) {
                  event.cancel();
                  event.setYaw(rotations[0]);
                  event.setPitch(rotations[1]);
               }

            }
         }
      }
   }

   @EventListener
   public void onEntitySpawn(EntitySpawnEvent event) {
      if (!this.checkNull() && event.getType() == EntityType.END_CRYSTAL) {
         Vec3d crystalPos = event.getPos();
         BlockPos crystalBase = BlockPos.ofFloored(crystalPos.offset(Direction.DOWN, (double)1.0F));
         if (this.placePackets.keySet().removeIf((d) -> d.getPos().equals(crystalBase))) {
            Hand hand = this.getCrystalHand();
            if ((Boolean)this.sequentialBreak.getValue()) {
               this.attackCrystal(event.getEntityId(), hand);
               this.attackTimer.reset();
            }

            if (this.currentPlace != null && (Boolean)this.sequentialPlace.getValue()) {
               this.placeCrystal(this.currentPlace.getValue(), this.currentPlace.getCrystalVec(), hand);
            }

            if ((Boolean)this.predictAttack.getValue()) {
               int nextAttackId = (int)(this.highestId + 1L);
               Entity entity = mc.world.method_8469(nextAttackId);
               if (entity == null) {
                  this.attackCrystal(nextAttackId, hand);
               }
            }

         }
      }
   }

   @EventListener
   public void onPacketInbound(PacketEvent.Inbound event) {
      Packet var3 = event.getPacket();
      if (var3 instanceof EntitiesDestroyS2CPacket packet) {
         IntListIterator var13 = packet.getEntityIds().iterator();

         while(var13.hasNext()) {
            int id = (Integer)var13.next();
            Long time = (Long)this.attackPackets.remove(id);
            if (time != null) {
               this.cps.count();
               this.breakTime.add((double)(System.currentTimeMillis() - time));
            }
         }
      }

      var3 = event.getPacket();
      if (var3 instanceof ExperienceOrbSpawnS2CPacket packet) {
         if ((long)packet.getEntityId() > this.highestId) {
            this.highestId = (long)packet.getEntityId();
         }
      }

      var3 = event.getPacket();
      if (var3 instanceof EntitySpawnS2CPacket packet) {
         if ((long)packet.getEntityId() > this.highestId) {
            this.highestId = (long)packet.getEntityId();
         }
      }

      if (!this.checkNull() && this.predictPlace.getValue() == AutoCrystalModule.Timing.INSTANT && this.currentPlace == null) {
         MiningData currentMine = SpeedMineModule.INSTANCE.getMainMiningBlock();
         if (currentMine != null) {
            Hand hand = this.getCrystalHand();
            if (AutoMineModule.INSTANCE.isEnabled() && SpeedMineModule.INSTANCE.isEnabled()) {
               Packet prePlace = event.getPacket();
               if (prePlace instanceof BlockUpdateS2CPacket) {
                  BlockUpdateS2CPacket packet = (BlockUpdateS2CPacket)prePlace;
                  if (packet.getState().method_26215()) {
                     CrystalData.Immediate<BlockPos> prePlace = this.validateMiningData(currentMine);
                     if (prePlace == null) {
                        return;
                     }

                     if (packet.getPos().equals(((BlockPos)prePlace.getValue()).up())) {
                        this.runPlaceInternal(prePlace, hand);
                     }
                  }
               }

               prePlace = event.getPacket();
               if (prePlace instanceof EntitiesDestroyS2CPacket) {
                  EntitiesDestroyS2CPacket packet = (EntitiesDestroyS2CPacket)prePlace;
                  IntListIterator var23 = packet.getEntityIds().iterator();

                  while(var23.hasNext()) {
                     int id = (Integer)var23.next();
                     Entity entity = mc.world.method_8469(id);
                     if (entity instanceof ItemEntity) {
                        BlockPos pos = entity.method_24515();
                        CrystalData.Immediate<BlockPos> prePlace = this.validateMiningData(currentMine);
                        if (prePlace != null && pos.equals(((BlockPos)prePlace.getValue()).up())) {
                           this.runPlaceInternal(prePlace, hand);
                           return;
                        }
                     }
                  }
               }

               prePlace = event.getPacket();
               if (prePlace instanceof ItemPickupAnimationS2CPacket) {
                  ItemPickupAnimationS2CPacket packet = (ItemPickupAnimationS2CPacket)prePlace;
                  Entity entity = mc.world.method_8469(packet.getEntityId());
                  if (entity instanceof ItemEntity) {
                     BlockPos pos = entity.method_24515();
                     CrystalData.Immediate<BlockPos> prePlace = this.validateMiningData(currentMine);
                     if (prePlace == null) {
                        return;
                     }

                     if (pos.equals(((BlockPos)prePlace.getValue()).up())) {
                        this.runPlaceInternal(prePlace, hand);
                     }
                  }
               }

            }
         }
      }
   }

   @EventListener
   public void onRenderWorld(RenderWorldEvent.Post event) {
      if (AnimationsModule.INSTANCE.isAutoCrystalSmoothTracking()) {
         this.renderSmoothTracking(event);
      } else if (!AnimationsModule.INSTANCE.isAutoCrystalFade()) {
         this.fadeAnimations.clear();
         if (this.currentPlace != null) {
            this.renderPlacement(event, ((BlockPos)this.currentPlace.getValue()).toCenterPos(), this.currentPlace, 1.0F);
         }

      } else {
         if (this.currentPlace != null) {
            this.fadeAnimations.put(this.currentPlace.getValue(), this.currentPlace);
         }

         for(Map.Entry<BlockPos, CrystalData<BlockPos>> entry : this.fadeAnimations.entrySet()) {
            BlockPos placePos = (BlockPos)entry.getKey();
            CrystalData<BlockPos> placeData = (CrystalData)entry.getValue();
            Animation anim = placeData.getAnimation();
            if (anim.getFactor() <= 0.01) {
               this.fadeAnimations.remove(placePos);
            } else {
               double animFactor = Easing.SMOOTH_STEP.ease(anim.getFactor());
               if (this.currentPlace == null || !((BlockPos)this.currentPlace.getValue()).equals(placePos)) {
                  anim.setState(false);
               }

               this.renderPlacement(event, placePos.toCenterPos(), placeData, (float)animFactor);
            }
         }

      }
   }

   private void renderSmoothTracking(RenderWorldEvent.Post event) {
      boolean fade = AnimationsModule.INSTANCE.isAutoCrystalFade();
      boolean hasTarget = this.currentPlace != null;
      if (hasTarget) {
         this.lastTrackedCenter = ((BlockPos)this.currentPlace.getValue()).toCenterPos();
      }

      this.trackAnim.setState(hasTarget);
      if (this.lastTrackedCenter != null && (hasTarget || fade && !(this.trackAnim.getFactor() <= 0.01))) {
         if (!this.trackingInitialized) {
            this.trackX.setSmoothedValue(this.lastTrackedCenter.x);
            this.trackY.setSmoothedValue(this.lastTrackedCenter.y);
            this.trackZ.setSmoothedValue(this.lastTrackedCenter.z);
            this.trackingInitialized = true;
         }

         double delta = (double)event.getTickDelta() * 0.05;
         double speed = AnimationsModule.INSTANCE.getAutoCrystalTrackingSpeed();
         Vec3d center = new Vec3d(this.trackX.smooth(this.lastTrackedCenter.x, speed, delta), this.trackY.smooth(this.lastTrackedCenter.y, speed, delta), this.trackZ.smooth(this.lastTrackedCenter.z, speed, delta));
         float alpha = fade ? (float)Easing.SMOOTH_STEP.ease(this.trackAnim.getFactor()) : 1.0F;
         this.renderPlacement(event, center, hasTarget ? this.currentPlace : null, alpha);
      } else {
         this.trackingInitialized = false;
      }
   }

   private void renderPlacement(RenderWorldEvent.Post event, Vec3d center, CrystalData<BlockPos> placeData, float alpha) {
      Box box = Box.of(center, (double)1.0F, (double)1.0F, (double)1.0F);
      int color = ThemeModule.INSTANCE.getPrimaryColor().getRGB();
      BoxRender.FILL.render(event.getMatrixStack(), box, color, alpha);
      if ((Boolean)this.placeBloom.getValue()) {
         Managers.BLOOM.glowBox(event.getMatrixStack(), box, color);
      }

      if (placeData != null) {
         String dataNametag = DECIMAL.format(placeData.getDamageToTarget());
         if (placeData instanceof CrystalData.Immediate) {
            CrystalData.Immediate<?> immediate = (CrystalData.Immediate)placeData;
            String dataTag = immediate.getTag();
            dataNametag = dataTag != null ? dataTag : dataNametag + "x";
         }

         Managers.RENDER.renderNametag(event.getMatrixStack(), center, 0.003F, dataNametag, ColorUtil.withTransparency(-1, alpha));
      }
   }

   private float[] runAttack(CrystalData<EntityState> attack, Hand hand) {
      EntityState crystalState = attack.getValue();
      Vec3d crystalVec = crystalState.getPos().add((double)0.0F, (double)0.5F, (double)0.0F);
      float[] rotations = RotationUtil.getRotationsTo(mc.player.method_33571(), crystalVec);
      if (this.rotateConfig.getValue() == RotateMode.SILENT && !this.silentRotated) {
         Managers.ROTATION.setSilentRotation(new Rotation(rotations[0], rotations[1]));
         this.silentRotated = true;
      }

      if ((Integer)this.breakDelay.getValue() == 0 || this.attackTimer.hasPassed((Number)this.breakDelay.getValue())) {
         this.attackCrystal(crystalState.getId(), hand);
         this.attackTimer.reset();
      }

      return rotations;
   }

   private float[] runPlace(CrystalData<BlockPos> placement, Hand hand) {
      BlockPos crystalPos = placement.getValue();
      if ((Boolean)this.basePlace.getValue() && !this.canUseOnBlock(crystalPos)) {
         if (AntiCheatModule.INSTANCE.getMode() == AntiCheatMode.NCP) {
            this.requestStagedObbyPlacement(crystalPos);
            this.currentPlace = null;
            return null;
         }

         if (!this.runSingleObbyPlacement(crystalPos)) {
            this.currentPlace = null;
            return null;
         }
      }

      return this.runPlaceInternal(placement, hand);
   }

   private float[] runPlaceInternal(CrystalData<BlockPos> placement, Hand hand) {
      BlockPos crystalPos = placement.getValue();
      Vec3d crystalVec = crystalPos.toBottomCenterPos().add((double)0.0F, (double)1.5F, (double)0.0F);
      float[] rotations = RotationUtil.getRotationsTo(mc.player.method_33571(), crystalVec);
      if (this.rotateConfig.getValue() == RotateMode.SILENT && !this.silentRotated) {
         Managers.ROTATION.setSilentRotation(new Rotation(rotations[0], rotations[1]));
         this.silentRotated = true;
      }

      if (!(Boolean)this.damageSyncGroup.getValue() || this.isDamageSyncReady(placement)) {
         this.placeCrystal(crystalPos, crystalVec, hand);
         if ((Boolean)this.damageSyncGroup.getValue()) {
            this.placeDelayTimer.reset();
         }
      }

      return rotations;
   }

   private boolean isDamageSyncReady(CrystalData<BlockPos> placement) {
      LivingEntityState state = placement.getTarget();
      Entity entity = state == null ? null : state.getEntity();
      if (entity instanceof LivingEntity target) {
         float health = DamageUtil.getHealth(target);
         float urgency = health <= 0.0F ? 1.0F : MathHelper.clamp((float)(placement.getDamageToTarget() / (double)health), 0.0F, 1.0F);
         float minRateDelayMs = 1000.0F / (Float)this.damageSyncMinRate.getValue();
         long delayMs = (long)(minRateDelayMs * (1.0F - urgency));
         return delayMs <= 0L || this.placeDelayTimer.hasPassed(delayMs);
      } else {
         return true;
      }
   }

   private void attackCrystal(int crystalId, Hand hand) {
      StatusEffectInstance weakness = mc.player.method_6112(StatusEffects.WEAKNESS);
      StatusEffectInstance strength = mc.player.method_6112(StatusEffects.STRENGTH);
      boolean canBreakCrystal = weakness == null || strength != null && strength.getAmplifier() >= weakness.getAmplifier();
      if (!canBreakCrystal && (Boolean)this.antiWeakness.getValue()) {
         int slot = this.getAntiWeaknessSlot();
         if (slot == -1 || !Managers.INVENTORY.startSwap(slot, this.silentType.getValue())) {
            return;
         }
      }

      this.sendAttackPacketsInternal(crystalId, (Boolean)this.swingConfig.getValue(), hand);
      this.optimizer.setDead(crystalId);
      if (!canBreakCrystal) {
         Managers.INVENTORY.endSwap(this.silentType.getValue());
      }

      this.attackPackets.put(crystalId, System.currentTimeMillis());
   }

   private void placeCrystal(BlockPos blockPos, Vec3d crystalVec, Hand hand) {
      boolean offhand = hand == Hand.OFF_HAND;
      int slot = offhand ? -1 : InventoryUtil.getItemSlot(Items.END_CRYSTAL, this.silentType.getValue());
      if (offhand || slot != -1) {
         if (!(Boolean)this.placeLimitGroup.getValue() || this.crystalsPlaced.get() <= (Integer)this.placeLimit.getValue()) {
            if (this.currentAttack == null && crystalVec != null) {
               Box placeArea = FULL_CRYSTAL_BB.offset(crystalVec);
               List<EndCrystalEntity> blocking = WorldUtil.<EndCrystalEntity>collectEntitiesInBox(EndCrystalEntity.class, placeArea, (e) -> ExplosionUtil.crystalDamageToEntity(mc.world, mc.player, crystalVec) <= (double)(Float)this.maxSelfDamage.getValue());
               if (!blocking.isEmpty()) {
                  this.attackCrystal(((EndCrystalEntity)blocking.getFirst()).method_5628(), hand);
                  this.attackTimer.reset();
               }
            }

            Box baseBox = new Box(blockPos);
            Vec3d eyePos = mc.player.method_33571();
            Vec3d cut = new Vec3d(MathHelper.clamp(eyePos.method_10216(), baseBox.minX, baseBox.maxX), MathHelper.clamp(eyePos.method_10214(), baseBox.minY, baseBox.maxY), MathHelper.clamp(eyePos.method_10215(), baseBox.minZ, baseBox.maxZ));
            Direction placeDir = this.getPlaceDirection(blockPos, baseBox, eyePos, cut);
            BlockHitResult result = new BlockHitResult(cut, placeDir, blockPos, baseBox.contains(eyePos));
            if (!offhand) {
               if ((Boolean)this.silentSwap.getValue()) {
                  if (!Managers.INVENTORY.startSwap(slot, this.silentType.getValue())) {
                     return;
                  }
               } else if ((Boolean)this.autoSwap.getValue()) {
                  this.autoSwapHandler.handleSwaps();
                  if (this.autoSwapHandler.canAutoSwap()) {
                     Managers.INVENTORY.setSelectedSlot(slot);
                  }
               }
            }

            PlaceInteraction placeInteraction = PlaceInteraction.builder().pos(blockPos).direction(placeDir).build();
            if (Managers.INVENTORY.isHolding(Items.END_CRYSTAL, hand)) {
               this.sendSequencedPacket((id) -> new PlayerInteractBlockC2SPacket(hand, result, id));
               if ((Boolean)this.swingConfig.getValue()) {
                  mc.player.method_6104(hand);
               } else {
                  this.sendPacket(new HandSwingC2SPacket(hand));
               }
            }

            if (!offhand && (Boolean)this.silentSwap.getValue()) {
               Managers.INVENTORY.endSwap(this.silentType.getValue());
            }

            this.placePackets.put(placeInteraction, System.currentTimeMillis());
            this.crystalsPlaced.incrementAndGet();
         }
      }
   }

   private Direction getPlaceDirection(BlockPos blockPos, Box box, Vec3d eyePos, Vec3d cut) {
      if (eyePos.y >= box.maxY) {
         return Direction.UP;
      } else {
         return blockPos.method_10264() >= mc.world.method_31600() ? Direction.DOWN : Direction.getFacing(eyePos.x - cut.x, eyePos.y - cut.y, eyePos.z - cut.z);
      }
   }

   private <T> CrystalData<T> getBestCrystal(List<CrystalData<T>> crystals) {
      CrystalData<T> bestCrystal = this.getBestCrystal(crystals, false);
      return bestCrystal != null && !(bestCrystal.getDamageToTarget() < (double)(Float)this.minDamage.getValue()) ? bestCrystal : this.getBestCrystal(crystals, true);
   }

   public <T extends CrystalData<?>> T getBestCrystal(List<T> crystals, boolean onlyImmediate) {
      if (crystals.isEmpty()) {
         return null;
      } else {
         T bestCrystal = null;
         double bestDamage = (double)0.0F;

         for(T data : crystals) {
            if (!onlyImmediate || data instanceof CrystalData.Immediate) {
               CrystalData<?> candidate = this.validateCrystalData(data, bestDamage);
               if (candidate != null) {
                  bestDamage = candidate.getDamageToTarget();
                  bestCrystal = data;
               }
            }
         }

         return bestCrystal;
      }
   }

   private <T> CrystalData<T> validateCrystalData(CrystalData<T> data, double currentBest) {
      LivingEntityState state = data.getTarget();
      if (state != null && !state.isDead()) {
         Entity entity = state.getEntity();
         if (entity instanceof LivingEntity) {
            LivingEntity target = (LivingEntity)entity;
            if (!target.isDead()) {
               if (!(data.getValue() instanceof BlockPos) || !PistonCrystalModule.INSTANCE.isEnabled() || !PistonCrystalModule.INSTANCE.isPhased(target) && !PistonCrystalModule.INSTANCE.isSurrounded(target)) {
                  float baseDamage = (float)data.getDamageToTarget();
                  float baseSelfDamage = (float)data.getDamageToPlayer();
                  if (!(baseDamage <= 0.0F) && !(baseSelfDamage > (Float)this.maxSelfDamage.getValue())) {
                     float selfDamage = ExplosionUtil.getAppliedDamageToEntity(mc.player, baseSelfDamage);
                     if (!(selfDamage > (Float)this.maxSelfDamage.getValue()) && !(DamageUtil.getHealth(mc.player) - selfDamage < 0.5F)) {
                        float targetDamage = ExplosionUtil.getAppliedDamageToEntity(target, baseDamage);
                        if ((double)targetDamage > currentBest) {
                           data.setDamageToTarget((double)targetDamage);
                           data.setDamageToPlayer((double)selfDamage);
                           return data;
                        }

                        return null;
                     }

                     return null;
                  }

                  return null;
               }

               return null;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private CrystalData.Immediate<BlockPos> validateMiningData(MiningData currentMine) {
      if (currentMine != null && currentMine.isDoneMining()) {
         PlayerEntity target = Managers.TARGETING.getTarget();
         if (target == null) {
            return null;
         } else {
            BlockPos minePos = currentMine.getBlockPos();
            BlockPos placePos = minePos.down();
            double dist = mc.player.method_5707(placePos.toCenterPos());
            if (dist > (double)MathHelper.square((Float)this.placeRange.getValue())) {
               return null;
            } else {
               BlockState state = mc.world.method_8320(placePos);
               if (!state.method_27852(Blocks.OBSIDIAN) && !state.method_27852(Blocks.BEDROCK)) {
                  return null;
               } else if (this.hasEntityBlockingCrystal(this.getCrystalBox(minePos), true)) {
                  return null;
               } else {
                  float selfDamage = (float)ExplosionUtil.crystalDamageToEntity(mc.world, mc.player, minePos.toBottomCenterPos(), true, Set.of(minePos));
                  if (!(selfDamage > (Float)this.maxSelfDamage.getValue()) && !(DamageUtil.getHealth(mc.player) - selfDamage < 0.5F)) {
                     float damage = (float)ExplosionUtil.crystalDamageToEntity(mc.world, target, minePos.toBottomCenterPos(), true, Set.of(minePos));
                     if (damage < (Float)this.minDamage.getValue()) {
                        return null;
                     } else {
                        LivingEntityState targetState = new LivingEntityState(target);
                        Vec3d crystalVec = minePos.toBottomCenterPos();
                        return new CrystalData.Immediate<BlockPos>("AS", placePos, crystalVec, targetState, damage, selfDamage);
                     }
                  } else {
                     return null;
                  }
               }
            }
         }
      } else {
         return null;
      }
   }

   public boolean canUseOnBlock(BlockPos blockPos) {
      return this.canUseOnBlock(mc.world, blockPos) && !this.hasEntityBlockingCrystal(this.getCrystalBox(blockPos.up()), false);
   }

   public boolean canUseOnBlock(BlockView blockView, BlockPos pos) {
      BlockState state = blockView.getBlockState(pos);
      if (!state.method_27852(Blocks.OBSIDIAN) && !state.method_27852(Blocks.BEDROCK)) {
         return false;
      } else {
         BlockPos p2 = pos.up();
         BlockState state2 = blockView.getBlockState(p2);
         if ((Boolean)this.protocolPlace.getValue() && !blockView.getBlockState(p2.up()).method_26215()) {
            return false;
         } else {
            return state2.method_26215() || state2.method_27852(Blocks.FIRE);
         }
      }
   }

   public boolean hasEntityBlockingCrystal(Box box, boolean ignoreItems) {
      for(Entity entity : WorldUtil.collectEntitiesInBox(box)) {
         if (!this.canIgnoreEntity(entity.getType(), ignoreItems)) {
            return true;
         }
      }

      return false;
   }

   public boolean canIgnoreEntity(EntityType<?> entity, boolean ignoreItems) {
      return entity == EntityType.EXPERIENCE_ORB || entity == EntityType.END_CRYSTAL || ignoreItems && entity == EntityType.ITEM;
   }

   public Box getCrystalBox(BlockPos blockPos) {
      Box crystalBB = NetworkUtil.getServerIp().contains("crystalpvp.cc") ? HALF_CRYSTAL_BB : FULL_CRYSTAL_BB;
      return crystalBB.offset(blockPos.toBottomCenterPos());
   }

   private Hand getCrystalHand() {
      ItemStack offhand = mc.player.method_6079();
      return offhand.getItem() instanceof EndCrystalItem ? Hand.OFF_HAND : Hand.MAIN_HAND;
   }

   private int getAntiWeaknessSlot() {
      return InventoryUtil.getItemSlot((Function)((itemStack) -> itemStack.getItem().getTranslationKey().contains("sword") || itemStack.getItem().getTranslationKey().contains("axe"))).getSlot();
   }

   public boolean checkNull() {
      return super.checkNull() || mc.player.method_6115() && !(Boolean)this.multitaskConfig.getValue();
   }

   public boolean isRunning() {
      return this.isEnabled() && (this.currentAttack != null || this.currentPlace != null);
   }

   @Generated
   public Config<Boolean> getMultitaskConfig() {
      return this.multitaskConfig;
   }

   @Generated
   public Config<Boolean> getSwingConfig() {
      return this.swingConfig;
   }

   @Generated
   public Config<Float> getTargetRange() {
      return this.targetRange;
   }

   @Generated
   public Config<Integer> getExtrapolateTicks() {
      return this.extrapolateTicks;
   }

   @Generated
   public Config<Boolean> getTargetNakeds() {
      return this.targetNakeds;
   }

   @Generated
   public Config<Void> getTargetConfig() {
      return this.targetConfig;
   }

   @Generated
   public Config<Float> getBreakRange() {
      return this.breakRange;
   }

   @Generated
   public Config<Float> getBreakTrace() {
      return this.breakTrace;
   }

   @Generated
   public Config<Integer> getBreakDelay() {
      return this.breakDelay;
   }

   @Generated
   public Config<Integer> getTicksExisted() {
      return this.ticksExisted;
   }

   @Generated
   public Config<Void> getBreakConfig() {
      return this.breakConfig;
   }

   @Generated
   public Config<Float> getPlaceRange() {
      return this.placeRange;
   }

   @Generated
   public Config<Float> getPlaceTrace() {
      return this.placeTrace;
   }

   @Generated
   public Config<Integer> getPlaceLimit() {
      return this.placeLimit;
   }

   @Generated
   public Config<Boolean> getPlaceLimitGroup() {
      return this.placeLimitGroup;
   }

   @Generated
   public Config<Boolean> getProtocolPlace() {
      return this.protocolPlace;
   }

   @Generated
   public Config<Boolean> getBasePlace() {
      return this.basePlace;
   }

   @Generated
   public Config<Boolean> getPlaceBloom() {
      return this.placeBloom;
   }

   @Generated
   public Config<Void> getPlaceConfig() {
      return this.placeConfig;
   }

   @Generated
   public Config<Integer> getBaseDelayConfig() {
      return this.baseDelayConfig;
   }

   @Generated
   public Config<Boolean> getBaseDelayGroup() {
      return this.baseDelayGroup;
   }

   @Generated
   public Config<Boolean> getSequentialBreak() {
      return this.sequentialBreak;
   }

   @Generated
   public Config<Boolean> getSequentialPlace() {
      return this.sequentialPlace;
   }

   @Generated
   public Config<Boolean> getPredictAttack() {
      return this.predictAttack;
   }

   @Generated
   public Config<Void> getSequentialConfig() {
      return this.sequentialConfig;
   }

   @Generated
   public Config<Timing> getPredictPlace() {
      return this.predictPlace;
   }

   @Generated
   public Config<Boolean> getCevBreak() {
      return this.cevBreak;
   }

   @Generated
   public Config<Boolean> getTargetItems() {
      return this.targetItems;
   }

   @Generated
   public Config<Integer> getPrePlace() {
      return this.prePlace;
   }

   @Generated
   public Config<Void> getAntiSurroundConfig() {
      return this.antiSurroundConfig;
   }

   @Generated
   public Config<Float> getMinDamage() {
      return this.minDamage;
   }

   @Generated
   public Config<Float> getMaxSelfDamage() {
      return this.maxSelfDamage;
   }

   @Generated
   public Config<Boolean> getOverrideConfig() {
      return this.overrideConfig;
   }

   @Generated
   public Config<Float> getArmorMultiplier() {
      return this.armorMultiplier;
   }

   @Generated
   public Config<Float> getDamageMultiplier() {
      return this.damageMultiplier;
   }

   @Generated
   public Config<Boolean> getIgnoreTerrain() {
      return this.ignoreTerrain;
   }

   @Generated
   public Config<Void> getDamageConfig() {
      return this.damageConfig;
   }

   @Generated
   public Config<Float> getDamageSyncMinRate() {
      return this.damageSyncMinRate;
   }

   @Generated
   public Config<Boolean> getDamageSyncGroup() {
      return this.damageSyncGroup;
   }

   @Generated
   public Config<RotateMode> getRotateConfig() {
      return this.rotateConfig;
   }

   @Generated
   public Config<Boolean> getAutoSwap() {
      return this.autoSwap;
   }

   @Generated
   public Config<Boolean> getSwapBack() {
      return this.swapBack;
   }

   @Generated
   public Config<Boolean> getSilentSwap() {
      return this.silentSwap;
   }

   @Generated
   public Config<Boolean> getAntiWeakness() {
      return this.antiWeakness;
   }

   @Generated
   public Config<SilentSwapType> getSilentType() {
      return this.silentType;
   }

   @Generated
   public Config<Void> getSwapConfig() {
      return this.swapConfig;
   }

   @Generated
   public CrystalCalcManager getCrystalCalc() {
      return this.crystalCalc;
   }

   @Generated
   public CrystalOptimizer getOptimizer() {
      return this.optimizer;
   }

   @Generated
   public CrystalData<EntityState> getCurrentAttack() {
      return this.currentAttack;
   }

   @Generated
   public CrystalData<BlockPos> getCurrentPlace() {
      return this.currentPlace;
   }

   @Generated
   public SwapHandler getAutoSwapHandler() {
      return this.autoSwapHandler;
   }

   @Generated
   public Timer getAttackTimer() {
      return this.attackTimer;
   }

   @Generated
   public Timer getAttackSpeedTimer() {
      return this.attackSpeedTimer;
   }

   @Generated
   public Timer getBaseDelayTimer() {
      return this.baseDelayTimer;
   }

   @Generated
   public Timer getPlaceDelayTimer() {
      return this.placeDelayTimer;
   }

   @Generated
   public ConcurrentMap<Integer, Long> getAttackPackets() {
      return this.attackPackets;
   }

   @Generated
   public ConcurrentMap<PlaceInteraction, Long> getPlacePackets() {
      return this.placePackets;
   }

   @Generated
   public AtomicInteger getCrystalsPlaced() {
      return this.crystalsPlaced;
   }

   @Generated
   public boolean isSilentRotated() {
      return this.silentRotated;
   }

   @Generated
   public QueueAverage getBreakTime() {
      return this.breakTime;
   }

   @Generated
   public PerSecond getCps() {
      return this.cps;
   }

   @Generated
   public ConcurrentMap<BlockPos, CrystalData<BlockPos>> getFadeAnimations() {
      return this.fadeAnimations;
   }

   @Generated
   public Smoother getTrackX() {
      return this.trackX;
   }

   @Generated
   public Smoother getTrackY() {
      return this.trackY;
   }

   @Generated
   public Smoother getTrackZ() {
      return this.trackZ;
   }

   @Generated
   public Animation getTrackAnim() {
      return this.trackAnim;
   }

   @Generated
   public Vec3d getLastTrackedCenter() {
      return this.lastTrackedCenter;
   }

   @Generated
   public boolean isTrackingInitialized() {
      return this.trackingInitialized;
   }

   @Generated
   public long getHighestId() {
      return this.highestId;
   }

   private static enum Timing {
      TICK,
      INSTANT,
      OFF;

      // $FF: synthetic method
      private static Timing[] $values() {
         return new Timing[]{TICK, INSTANT, OFF};
      }
   }
}
