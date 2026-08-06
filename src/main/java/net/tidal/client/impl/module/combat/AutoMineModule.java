package net.tidal.client.impl.module.combat;

import java.util.EnumSet;
import java.util.Map;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.ConfigGroup;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.config.ToggleableConfigGroup;
import net.tidal.client.api.math.NanoTimer;
import net.tidal.client.api.math.Timer;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.mining.MiningData;
import net.tidal.client.impl.mining.MiningUtil;
import net.tidal.client.impl.module.combat.trap.TrapLayer;
import net.tidal.client.impl.module.combat.trap.TrapModule;
import net.tidal.client.impl.module.combat.trap.TrapSpec;
import net.tidal.client.impl.module.world.SpeedMineModule;
import net.tidal.client.util.entity.EntityUtil;
import net.tidal.client.util.entity.PlayerUtil;
import net.tidal.eventbus.annotation.EventListener;

public class AutoMineModule extends TrapModule {
   public static AutoMineModule INSTANCE;
   public static SpeedMineModule speedMine;
   Config<Float> rangeConfig = (new NumberConfig.Builder("TargetRange")).setMin(1.0F).setMax(10.0F).setDefaultValue(6.0F).setFormat("m").setDescription("The max range to target players").build();
   Config<Integer> delayConfig = (new NumberConfig.Builder("Delay")).setMin(100).setMax(500).setDefaultValue(200).setFormat("ms").setDescription("The delay between mines").build();
   Config<Boolean> fallBackConfig = (new BooleanConfig.Builder("Fallback")).setDescription("Fallbacks to positions mined by friends").setDefaultValue(true).build();
   Config<Boolean> friendSyncConfig;
   Config<Boolean> antiCrawl;
   Config<Boolean> feetConfig;
   Config<Boolean> bodyConfig;
   Config<Boolean> headConfig;
   Config<Boolean> floorConfig;
   Config<Boolean> avoidSelf;
   Config<Void> targetingConfig;
   private final Timer mineTimer;
   private final TrapSpec trapSpec;

   public AutoMineModule() {
      super("AutoMine", "Mines blocks around enemies", GuiCategory.COMBAT);
      this.friendSyncConfig = (new ToggleableConfigGroup.Builder("FriendSync")).add(this.fallBackConfig).setDescription("Attempts to avoid positions where players you have added as a friend is mining.").setDefaultValue(false).build();
      this.antiCrawl = (new BooleanConfig.Builder("AntiCrawl")).setDescription("Attempts to mine blocks to prevent player crawl").setDefaultValue(true).build();
      this.feetConfig = (new BooleanConfig.Builder("Feet")).setDescription("Mines out target feet blocks").setDefaultValue(true).build();
      this.bodyConfig = (new BooleanConfig.Builder("Head")).setDescription("Mines out target body blocks").setDefaultValue(false).build();
      this.headConfig = (new BooleanConfig.Builder("Ceiling")).setDescription("Mines out above target head blocks").setDefaultValue(false).build();
      this.floorConfig = (new BooleanConfig.Builder("Floor")).setDescription("Mines out target floor blocks").setDefaultValue(false).build();
      this.avoidSelf = (new BooleanConfig.Builder("AvoidSelf")).setDescription("Avoids mining out blocks we are near").setDefaultValue(false).build();
      this.targetingConfig = (new ConfigGroup.Builder("Targeting")).addAll(this.feetConfig, this.bodyConfig, this.headConfig, this.floorConfig, this.avoidSelf).build();
      this.mineTimer = new NanoTimer();
      this.trapSpec = TrapSpec.builder().layers(EnumSet.of(TrapLayer.FEET, TrapLayer.BODY, TrapLayer.CEILING, TrapLayer.FLOOR, TrapLayer.FEET_INTERSECT, TrapLayer.BODY_INTERSECT)).build();
      INSTANCE = this;
   }

   public void onEnable() {
      speedMine = SpeedMineModule.INSTANCE;
   }

   @EventListener(
      priority = 2147483637
   )
   public void onTick(TickEvent.Pre event) {
      if (!this.checkNull() && speedMine.isEnabled() && PlayerUtil.isInSurvival(mc.player)) {
         if (speedMine.isManualMining()) {
            this.mineTimer.reset();
         } else {
            PlayerEntity target = Managers.TARGETING.setClosestTarget((Float)this.rangeConfig.getValue());
            if (target != null) {
               BlockPos targetPos = EntityUtil.getRoundedBlockPos(target);
               Box boundingBox = target.method_5829();
               long roundedY = Math.round(boundingBox.minY);
               Box bb = boundingBox.withMinY((double)roundedY).shrink(0.01, 0.1, 0.01);
               MiningData mainMining = speedMine.getMainMiningBlock();
               MiningData packetMining = speedMine.getPacketMiningBlock();
               boolean doubleMineOpportunity = (Boolean)speedMine.getDoubleMine().getValue() && mainMining != null != (packetMining != null);
               if (doubleMineOpportunity || this.mineTimer.hasPassed((Number)this.delayConfig.getValue())) {
                  Map.Entry<BlockPos, TrapLayer> autoMine = this.getNextAutoMine(targetPos, bb);
                  if (autoMine == null) {
                     return;
                  }

                  BlockPos minePos = (BlockPos)autoMine.getKey();
                  if (this.canStartMining(minePos)) {
                     this.startAutoMine(minePos);
                     this.mineTimer.reset();
                  }
               }

            }
         }
      } else {
         Managers.TARGETING.clearTarget();
      }
   }

   public void startAutoMine(BlockPos blockPos) {
      BlockState state = mc.world.method_8320(blockPos);
      if (MiningUtil.canMineBlock(state) && !speedMine.isMining(blockPos)) {
         MiningData main = speedMine.getMainMiningBlock();
         MiningData pendingClear = speedMine.getPendingClear();
         if (pendingClear != null && pendingClear.equals(main) && !main.isDoneMining()) {
            speedMine.startMining(main.getBlockPos(), Direction.UP);
         }

         speedMine.startMining(blockPos, Direction.UP);
      }
   }

   public Map.Entry<BlockPos, TrapLayer> getNextAutoMine(BlockPos targetPos, Box boundingBox) {
      this.trapPos.calcTrap(boundingBox, this.trapSpec);
      boolean shouldTargetHead = mc.world.method_8320(targetPos).method_27852(Blocks.BEDROCK);
      float crystalRange = (Float)AutoCrystalModule.INSTANCE.getPlaceRange().getValue();
      Map.Entry<BlockPos, TrapLayer> bestMine = null;
      Map.Entry<BlockPos, TrapLayer> fallBack = null;
      boolean inRange = false;

      for(Map.Entry<BlockPos, TrapLayer> trapLayer : this.trapPos.entriesSortedByLayer(TrapLayer.FEET_INTERSECT, TrapLayer.FLOOR, TrapLayer.BODY_INTERSECT, TrapLayer.FEET, TrapLayer.BODY, TrapLayer.CEILING)) {
         BlockPos blockPos = (BlockPos)trapLayer.getKey();
         TrapLayer layer = (TrapLayer)trapLayer.getValue();
         BlockState state = mc.world.method_8320(blockPos);
         if (!MiningUtil.isUnbreakable(state) && !PistonCrystalModule.INSTANCE.isPositionReserved(blockPos)) {
            double dist = mc.player.method_5707(blockPos.toCenterPos());
            if (!(dist > (double)MathHelper.square((Float)speedMine.getRangeConfig().getValue()))) {
               if (shouldTargetHead) {
                  if (!speedMine.isMining(blockPos) && !MiningUtil.isEmpty(state) && (layer == TrapLayer.FLOOR && (Boolean)this.floorConfig.getValue() || layer == TrapLayer.BODY_INTERSECT && (Boolean)this.bodyConfig.getValue())) {
                     return trapLayer;
                  }

                  if (layer == TrapLayer.BODY && (Boolean)this.bodyConfig.getValue() && (!MiningUtil.isEmpty(state) || this.isInstantRebreakTarget(blockPos))) {
                     if (!inRange) {
                        bestMine = trapLayer;
                     }

                     Vec3d crystalVec = blockPos.toBottomCenterPos().add((double)0.0F, (double)1.0F, (double)0.0F);
                     double distance = mc.player.method_33571().squaredDistanceTo(crystalVec);
                     if (distance <= (double)(crystalRange * crystalRange)) {
                        inRange = true;
                     }
                  }
               } else if ((Boolean)this.feetConfig.getValue()) {
                  if (layer == TrapLayer.FEET_INTERSECT && !MiningUtil.isEmpty(state) && !speedMine.isMining(blockPos)) {
                     if (!this.checkFriendSync(blockPos)) {
                        return trapLayer;
                     }

                     fallBack = trapLayer;
                  }

                  if (layer == TrapLayer.FEET && (!MiningUtil.isEmpty(state) || this.isInstantRebreakTarget(blockPos))) {
                     BlockState state2 = mc.world.method_8320(blockPos.down());
                     if (state2.method_27852(Blocks.OBSIDIAN) || state2.method_27852(Blocks.BEDROCK)) {
                        if (this.checkFriendSync(blockPos)) {
                           fallBack = trapLayer;
                        } else {
                           if (!inRange) {
                              bestMine = trapLayer;
                           }

                           Vec3d crystalVec = blockPos.toBottomCenterPos().add((double)0.0F, (double)1.0F, (double)0.0F);
                           double distance = mc.player.method_33571().squaredDistanceTo(crystalVec);
                           if (distance <= (double)(crystalRange * crystalRange)) {
                              inRange = true;
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      if (bestMine == null && (Boolean)this.friendSyncConfig.getValue() && (Boolean)this.fallBackConfig.getValue() && fallBack != null) {
         return fallBack;
      } else {
         return bestMine;
      }
   }

   private boolean isInstantRebreakTarget(BlockPos blockPos) {
      return speedMine.isInstantRebreakTarget(blockPos);
   }

   public boolean checkFriendSync(BlockPos pos) {
      if (!(Boolean)this.friendSyncConfig.getValue()) {
         return false;
      } else {
         MiningData data = Managers.MINING.getData(pos);
         if (data == null) {
            return false;
         } else {
            PlayerEntity player = data.getPlayer();
            return Managers.SOCIAL.isFriend((Entity)player);
         }
      }
   }

   public boolean canStartMining(BlockPos currentMine) {
      MiningData main = speedMine.getMainMiningBlock();
      MiningData packet = speedMine.getPacketMiningBlock();
      if (main != null && packet != null) {
         BlockPos mainPos = main.getBlockPos();
         BlockPos packetPos = packet.getBlockPos();
         if (!mainPos.equals(currentMine) && !packetPos.equals(currentMine)) {
            return main.isDoneMining() && (packet.isBlockMined() || packet.hasMinedFor(30));
         } else {
            return false;
         }
      } else if (main != null) {
         BlockPos mainPos = main.getBlockPos();
         return !mainPos.equals(currentMine) ? true : main.isBlockMined();
      } else {
         return packet == null;
      }
   }

   public EnumSet<TrapLayer> getLayers() {
      return this.trapSpec.getLayers();
   }
}
