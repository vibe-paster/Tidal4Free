package net.tidal.client.impl.module.world;

import java.awt.Color;
import lombok.Generated;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.ColorConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.ConfigGroup;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.ListeningToggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.ac.AntiCheatMode;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.WorldEvent;
import net.tidal.client.impl.event.entity.EntityDeathEvent;
import net.tidal.client.impl.event.network.AttackBlockEvent;
import net.tidal.client.impl.event.render.RenderWorldEvent;
import net.tidal.client.impl.inventory.ItemSlot;
import net.tidal.client.impl.inventory.SilentSwapType;
import net.tidal.client.impl.mining.MiningData;
import net.tidal.client.impl.mining.MiningPackets;
import net.tidal.client.impl.mining.MiningUtil;
import net.tidal.client.impl.module.client.AnimationsModule;
import net.tidal.client.impl.module.client.AntiCheatModule;
import net.tidal.client.impl.module.combat.AutoMineModule;
import net.tidal.client.impl.render.BoxRender;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Easing;
import net.tidal.client.impl.render.animation.Animation;
import net.tidal.client.util.entity.PlayerUtil;
import net.tidal.eventbus.annotation.EventListener;

public class SpeedMineModule extends ListeningToggleable {
   public static SpeedMineModule INSTANCE;
   Config<MiningPackets> miningPackets;
   Config<Double> twoBTwoTThreshold;
   Config<Integer> twoBTwoTFudgeTicks;
   Config<Integer> twoBTwoTBreakDelay;
   Config<Boolean> twoBTwoTDecoy;
   Config<Boolean> twoBTwoTRebreak;
   Config<Boolean> doubleMine;
   Config<RemineMode> remineMode;
   Config<Integer> instantLimit;
   Config<Integer> limitInterval;
   Config<Float> rangeConfig;
   Config<Float> speedConfig;
   Config<Boolean> multitaskConfig;
   Config<Boolean> rotateConfig;
   Config<SilentSwapType> swapType;
   Config<Boolean> autoDisable;
   Config<BoxRender> boxMode;
   Config<RenderDirection> renderDirection;
   Config<Boolean> gradientConfig;
   Config<Color> miningColor;
   Config<Color> breakingColor;
   Config<Color> gradientColorA;
   Config<Color> gradientColorB;
   Config<Float> gradientSpeed;
   Config<Boolean> bloomConfig;
   Config<Void> renderConfig;
   private boolean isManualMining;
   private MiningData mainMiningBlock;
   private MiningData packetMiningBlock;
   private MiningRenderState mainState;
   private MiningRenderState packetState;
   private MiningData pendingClear;
   private long instantStartMs;
   private int instantCount;
   private Direction twoBTwoTDirection;
   private int twoBTwoTTicks;
   private double twoBTwoTProgress;
   private int twoBTwoTSecondaryTicks;
   private boolean twoBTwoTSecondaryHolding;
   private int twoBTwoTStopCooldown;
   private long twoBTwoTLastStopMs;
   private double twoBTwoTDelayBalance;
   private static final int TWO_B_TWO_T_DECOY_Y_OFFSET = 2000;
   private static final double TWO_B_TWO_T_GRIM_MIN_EYE = 0.4;
   private static final double TWO_B_TWO_T_GRIM_MAX_EYE = 1.62;
   private static final int TWO_B_TWO_T_SECONDARY_TIMEOUT = 10;

   public SpeedMineModule() {
      super("SpeedMine", new String[]{"SpeedyGonzales"}, "Mine faster", GuiCategory.PLAYER);
      this.miningPackets = (new EnumConfig.Builder<MiningPackets>("Mode")).setValues(MiningPackets.values()).setDefaultValue(MiningPackets.NORMAL).setDescription("The mode for block click packets").build();
      this.twoBTwoTThreshold = (new NumberConfig.Builder("Threshold")).setMin(0.1).setMax((double)1.0F).setDefaultValue(0.7).setDescription("Real mining progress fraction before attempting to finish the block").setVisible(() -> this.miningPackets.getValue() == MiningPackets.TWO_B_TWO_T).build();
      this.twoBTwoTFudgeTicks = (new NumberConfig.Builder("FudgeTicks")).setMin(0).setMax(5).setDefaultValue(1).setDescription("Ticks of local progress discarded before counting toward Threshold, covering start-packet latency").setVisible(() -> this.miningPackets.getValue() == MiningPackets.TWO_B_TWO_T).build();
      this.twoBTwoTBreakDelay = (new NumberConfig.Builder("BreakDelay")).setMin(0).setMax(10).setDefaultValue(6).setDescription("Ticks to wait after finishing a block before starting the next").setVisible(() -> this.miningPackets.getValue() == MiningPackets.TWO_B_TWO_T).build();
      this.twoBTwoTDecoy = (new BooleanConfig.Builder("GrimDecoy")).setDescription("Also starts a decoy break far below the real block on every start, as a Grim-anticheat trick").setDefaultValue(true).setVisible(() -> this.miningPackets.getValue() == MiningPackets.TWO_B_TWO_T).build();
      this.twoBTwoTRebreak = (new BooleanConfig.Builder("Rebreak")).setDescription("Keeps retrying the finishing packet every tick until the block is confirmed broken").setDefaultValue(true).setVisible(() -> this.miningPackets.getValue() == MiningPackets.TWO_B_TWO_T).build();
      this.doubleMine = (new BooleanConfig.Builder("DoubleMine")).setDescription("Rotates before mining block").setDefaultValue(false).build();
      this.remineMode = (new EnumConfig.Builder<RemineMode>("Remine")).setValues(SpeedMineModule.RemineMode.values()).setDescription("The mode for remining mined blocks").setDefaultValue(SpeedMineModule.RemineMode.OFF).build();
      this.instantLimit = (new NumberConfig.Builder("Limit")).setMin(1).setMax(20).setDefaultValue(10).setDescription("Maximum mines per interval").setVisible(() -> this.remineMode.getValue() == SpeedMineModule.RemineMode.INSTANT).build();
      this.limitInterval = (new NumberConfig.Builder("Interval")).setMin(25).setMax(1000).setDefaultValue(100).setFormat("ms").setDescription("The interval for the limit").setVisible(() -> this.remineMode.getValue() == SpeedMineModule.RemineMode.INSTANT).build();
      this.rangeConfig = (new NumberConfig.Builder("Range")).setMin(1.0F).setMax(6.0F).setDefaultValue(4.0F).setFormat("m").setDescription("The max range to mine").build();
      this.speedConfig = (new NumberConfig.Builder("Speed")).setMin(0.5F).setMax(1.0F).setDefaultValue(1.0F).setDescription("The mining progress before breaking").build();
      this.multitaskConfig = (new BooleanConfig.Builder("Multitask")).setDescription("Allows using items while mining").setDefaultValue(true).build();
      this.rotateConfig = (new BooleanConfig.Builder("Rotate")).setDescription("Rotates before mining block").setDefaultValue(false).build();
      this.swapType = (new EnumConfig.Builder<SilentSwapType>("Swap")).setValues(SilentSwapType.values()).setDescription("The silent swap type").setDefaultValue(SilentSwapType.HOTBAR).build();
      this.autoDisable = (new BooleanConfig.Builder("AutoDisable")).setDescription("Disables on death to prevent double mine failing").setDefaultValue(true).build();
      this.boxMode = (new EnumConfig.Builder<BoxRender>("BoxMode")).setValues(BoxRender.values()).setDescription("Box rendering mode").setDefaultValue(BoxRender.FILL).build();
      this.renderDirection = (new EnumConfig.Builder<RenderDirection>("Direction")).setValues(SpeedMineModule.RenderDirection.values()).setDescription("Outward grows the box out from a point as progress advances; Inward starts full size and shrinks toward a point instead").setDefaultValue(SpeedMineModule.RenderDirection.OUTWARD).build();
      this.gradientConfig = (new BooleanConfig.Builder("Gradient")).setDescription("Slowly cycles the render color between two colors over time, instead of Mining/Breaking's flat colors").setDefaultValue(false).build();
      this.miningColor = (new ColorConfig.Builder("Mining")).setDescription("The color when mining a block").setVisible(() -> !(Boolean)this.gradientConfig.getValue()).setDefaultValue(Color.RED).build();
      this.breakingColor = (new ColorConfig.Builder("Breaking")).setDescription("The color when breaking a block").setVisible(() -> !(Boolean)this.gradientConfig.getValue()).setDefaultValue(Color.GREEN).build();
      this.gradientColorA = (new ColorConfig.Builder("GradientColorA")).setDescription("The first gradient color").setVisible(() -> this.gradientConfig.getValue()).setDefaultValue(Color.CYAN).build();
      this.gradientColorB = (new ColorConfig.Builder("GradientColorB")).setDescription("The second gradient color").setVisible(() -> this.gradientConfig.getValue()).setDefaultValue(Color.MAGENTA).build();
      this.gradientSpeed = (new NumberConfig.Builder("GradientSpeed")).setMin(0.1F).setMax(5.0F).setDefaultValue(1.0F).setVisible(() -> this.gradientConfig.getValue()).setDescription("How fast the render color cycles between the two gradient colors").build();
      this.bloomConfig = (new BooleanConfig.Builder("Bloom")).setDescription("Adds a radiant glow (see Animations > Bloom) around the mining box").setDefaultValue(true).build();
      this.renderConfig = (new ConfigGroup.Builder("Render")).addAll(this.boxMode, this.renderDirection, this.miningColor, this.breakingColor, this.gradientConfig, this.gradientColorA, this.gradientColorB, this.gradientSpeed, this.bloomConfig).build();
      INSTANCE = this;
   }

   public String getModuleData() {
      return this.mainMiningBlock != null ? String.valueOf(this.mainMiningBlock.isDoneMining() ? Formatting.GREEN : Formatting.WHITE) + String.format("%.1f", Math.min(this.mainMiningBlock.getBlockDamage(), 1.0F)) : super.getModuleData();
   }

   public void onDisable() {
      if (!this.checkNull()) {
         if (this.miningPackets.getValue() == MiningPackets.TWO_B_TWO_T) {
            this.clearMainTwoBTwoT();
            this.clearSecondaryTwoBTwoT();
         } else {
            this.clearMain();
         }

         this.pendingClear = null;
         this.instantStartMs = 0L;
         this.instantCount = 0;
      }
   }

   @EventListener
   public void onWorldDisconnect(WorldEvent.Disconnect event) {
      if ((Boolean)this.autoDisable.getValue()) {
         this.disable();
      }

      if (this.miningPackets.getValue() == MiningPackets.TWO_B_TWO_T) {
         this.clearMainTwoBTwoT();
         this.clearSecondaryTwoBTwoT();
      } else {
         this.clearPacket();
         this.clearMain();
      }

      this.pendingClear = null;
      this.instantStartMs = 0L;
      this.instantCount = 0;
   }

   @EventListener
   public void onEntityDeath(EntityDeathEvent event) {
      if (event.getEntity() == mc.player) {
         if ((Boolean)this.autoDisable.getValue()) {
            this.disable();
         }

         if (this.miningPackets.getValue() == MiningPackets.TWO_B_TWO_T) {
            this.clearMainTwoBTwoT();
            this.clearSecondaryTwoBTwoT();
         } else {
            this.clearPacket();
            this.clearMain();
         }

         this.pendingClear = null;
         this.instantStartMs = 0L;
         this.instantCount = 0;
      }

   }

   @EventListener(
      priority = 2147483638
   )
   public void onTickEvent(TickEvent.Pre event) {
      if (mc.player != null && mc.world != null) {
         boolean twoBTwoT = this.miningPackets.getValue() == MiningPackets.TWO_B_TWO_T;
         if (this.isEnabled()) {
            if (twoBTwoT) {
               this.tickTwoBTwoT();
            } else {
               this.tickMain();
            }
         }

         if (!twoBTwoT) {
            this.tickPacket();
         }

         if (this.isManualMining && (this.mainMiningBlock == null || this.mainMiningBlock.isDoneMining())) {
            this.isManualMining = false;
         }

      }
   }

   @EventListener
   public void onAttackBlock(AttackBlockEvent event) {
      if (!this.checkNull() && PlayerUtil.isInSurvival(mc.player)) {
         event.cancel();
         if (!this.isMining(event.getPos()) && MiningUtil.canMineBlock(event.getState())) {
            this.isManualMining = true;
            this.startMining(event.getPos(), event.getDirection());
            if (this.miningPackets.getValue() != MiningPackets.TWO_B_TWO_T) {
               mc.player.method_23667(Hand.MAIN_HAND, false);
            }

         }
      }
   }

   @EventListener
   public void onRenderWorld(RenderWorldEvent.Post event) {
      int startColor = (Boolean)this.gradientConfig.getValue() ? this.getGradientColor() : ((Color)this.miningColor.getValue()).getRGB();
      int endColor = (Boolean)this.gradientConfig.getValue() ? startColor : ((Color)this.breakingColor.getValue()).getRGB();
      if (this.mainState != null) {
         if (this.mainState.getAnimation().getFactor() < (double)0.01F) {
            this.mainState = null;
            return;
         }

         float miningSpeed = this.miningPackets.getValue() == MiningPackets.TWO_B_TWO_T ? ((Double)this.twoBTwoTThreshold.getValue()).floatValue() : (Float)this.speedConfig.getValue();
         this.mainState.data.render(event.getMatrixStack(), event.getTickDelta(), this.boxMode.getValue(), startColor, endColor, (float)Easing.SMOOTH_STEP.ease(this.mainState.getAnimation().getFactor()), miningSpeed, AnimationsModule.INSTANCE.isSpeedmineEarlyShrink(), AnimationsModule.INSTANCE.isSpeedmineEarlyGrow(), this.renderDirection.getValue() == SpeedMineModule.RenderDirection.INWARD, (Boolean)this.bloomConfig.getValue());
      }

      if (this.packetState != null) {
         if (this.packetState.getAnimation().getFactor() < (double)0.01F) {
            this.packetState = null;
            return;
         }

         this.packetState.data.render(event.getMatrixStack(), event.getTickDelta(), this.boxMode.getValue(), startColor, endColor, (float)Easing.SMOOTH_STEP.ease(this.packetState.getAnimation().getFactor()), 1.0F, AnimationsModule.INSTANCE.isSpeedmineEarlyShrink(), AnimationsModule.INSTANCE.isSpeedmineEarlyGrow(), this.renderDirection.getValue() == SpeedMineModule.RenderDirection.INWARD, (Boolean)this.bloomConfig.getValue());
      }

   }

   private int getGradientColor() {
      float factor = (float)(Math.sin((double)System.currentTimeMillis() / (double)1000.0F * (double)(Float)this.gradientSpeed.getValue()) * (double)0.5F + (double)0.5F);
      return ColorUtil.interpolateColor(factor, ((Color)this.gradientColorA.getValue()).getRGB(), ((Color)this.gradientColorB.getValue()).getRGB());
   }

   public void startMining(BlockPos blockPos, Direction direction) {
      if (this.miningPackets.getValue() == MiningPackets.TWO_B_TWO_T) {
         this.startMiningTwoBTwoT(blockPos, direction);
      } else {
         float oldDamage = -1.0F;
         if ((Boolean)this.doubleMine.getValue()) {
            if (this.pendingClear != null) {
               if (this.pendingClear.equals(this.mainMiningBlock) && this.mainMiningBlock.getBlockDamage() < (Float)this.speedConfig.getValue()) {
                  this.clearMain();
                  if (this.pendingClear.getBlockPos().equals(blockPos)) {
                     oldDamage = this.pendingClear.getBlockDamage();
                  }
               }

               this.pendingClear = null;
            }

            if (this.mainMiningBlock != null && !this.mainMiningBlock.isBlockMined() && (this.packetMiningBlock == null || this.packetMiningBlock.isBlockMined())) {
               this.packetMiningBlock = this.mainMiningBlock.copy(1.0F);
               this.packetState = new MiningRenderState(this.packetMiningBlock, new Animation(true, 300.0F));
            }
         }

         ItemSlot slot = AutoToolModule.INSTANCE.getBestTool(blockPos);
         this.mainMiningBlock = MiningData.builder().blockPos(blockPos).direction(direction).maxProgress(this.requiredProgress()).player(mc.player).miningStack(slot == null ? mc.player.method_6047() : slot.getItemStack()).build();
         if (oldDamage > 0.0F) {
            this.mainMiningBlock.setBlockDamage(oldDamage);
         }

         this.mainState = new MiningRenderState(this.mainMiningBlock, new Animation(true, 300.0F));
         ((MiningPackets)this.miningPackets.getValue()).sendStartPackets(this, this.mainMiningBlock.getBlockPos(), this.mainMiningBlock.getDirection());
         this.mainMiningBlock.setStarted(true);
      }
   }

   private boolean tryConsumeInstantBudget() {
      if (this.remineMode.getValue() != SpeedMineModule.RemineMode.INSTANT) {
         return true;
      } else {
         long now = System.currentTimeMillis();
         int windowMs = (Integer)this.limitInterval.getValue();
         if (windowMs <= 0) {
            windowMs = 100;
         }

         if (this.instantStartMs == 0L || now - this.instantStartMs >= (long)windowMs) {
            this.instantStartMs = now;
            this.instantCount = 0;
         }

         int limit = (Integer)this.instantLimit.getValue();
         if (limit < 1) {
            limit = 1;
         }

         return this.instantCount < limit;
      }
   }

   private float requiredProgress() {
      return (Float)this.speedConfig.getValue();
   }

   private boolean isMultiTasking() {
      boolean eating = PlayerUtil.isEatingOrAttemptingToEat(mc.player);
      return eating && (!(Boolean)this.multitaskConfig.getValue() || AntiCheatModule.INSTANCE.getMode() == AntiCheatMode.TWO_B_TWO_T);
   }

   private void tickMain() {
      if (this.mainMiningBlock != null) {
         if (this.mainMiningBlock.getSquaredDistanceTo() > (double)MathHelper.square((Float)this.rangeConfig.getValue())) {
            this.clearMain();
         } else {
            if (!this.mainMiningBlock.isStarted() && !this.mainMiningBlock.isAir() && this.remineMode.getValue() == SpeedMineModule.RemineMode.FAST) {
               ((MiningPackets)this.miningPackets.getValue()).sendStartPackets(this, this.mainMiningBlock.getBlockPos(), this.mainMiningBlock.getDirection());
               this.mainMiningBlock.setStarted(true);
            }

            if (this.mainMiningBlock.isStarted()) {
               boolean multiTasking = this.isMultiTasking();
               float blockDamage = this.mainMiningBlock.tickDelta(multiTasking);
               if (!(blockDamage < this.requiredProgress())) {
                  if (this.mainMiningBlock.isAir()) {
                     this.mainMiningBlock.resetTicksMining();
                     if (this.isManualMining) {
                        this.isManualMining = false;
                     }

                     if (this.remineMode.getValue() != SpeedMineModule.RemineMode.INSTANT) {
                        this.mainMiningBlock.setBlockDamage(0.0F);
                        this.mainMiningBlock.setLastDamage(0.0F);
                        this.mainMiningBlock.setStarted(false);
                        return;
                     }

                     if (!this.tryConsumeInstantBudget()) {
                        return;
                     }
                  } else if (this.mainMiningBlock.hasMinedFor(30)) {
                     this.clearMain();
                     return;
                  }

                  if (!multiTasking) {
                     ItemSlot bestTool = AutoToolModule.INSTANCE.getBestTool(this.mainMiningBlock.getBlockPos());
                     if (bestTool == null || Managers.INVENTORY.startSwap(bestTool.getSlot(), this.swapType.getValue())) {
                        ++this.instantCount;
                        ((MiningPackets)this.miningPackets.getValue()).sendStopPackets(this, this.mainMiningBlock.getBlockPos(), this.mainMiningBlock.getDirection());
                        Managers.INVENTORY.endSwap(this.swapType.getValue());
                        if (this.remineMode.getValue() == SpeedMineModule.RemineMode.OFF) {
                           this.clearMain();
                        }

                     }
                  }
               }
            }
         }
      }
   }

   private void tickPacket() {
      if (this.packetMiningBlock != null) {
         boolean multiTasking = this.isMultiTasking();
         float blockDamage = this.packetMiningBlock.tickDelta(multiTasking);
         if (!(blockDamage < (Float)this.speedConfig.getValue())) {
            if (!multiTasking) {
               if (!this.packetMiningBlock.isBlockMined() && !this.packetMiningBlock.hasMinedFor(30)) {
                  ItemSlot bestTool = AutoToolModule.INSTANCE.getBestTool(this.packetMiningBlock.getBlockPos());
                  if (bestTool == null) {
                     return;
                  }

                  Managers.INVENTORY.startMultitickSwap(bestTool.getSlot());
               } else {
                  if (this.mainMiningBlock != null && this.mainMiningBlock.getBlockDamage() < (Float)this.speedConfig.getValue()) {
                     this.pendingClear = this.mainMiningBlock;
                  }

                  this.clearPacket();
               }

            }
         }
      }
   }

   private void clearMain() {
      if (this.mainMiningBlock != null) {
         if (!this.mainMiningBlock.isDoneMining()) {
            this.mainMiningBlock.abort(this);
         }

         this.mainMiningBlock = null;
      }

      if (this.mainState != null) {
         this.mainState.getAnimation().setState(false);
      }

   }

   private void clearPacket() {
      if (this.packetMiningBlock != null) {
         Managers.INVENTORY.endMultitickSwap();
         this.packetMiningBlock = null;
      }

      if (this.packetState != null) {
         this.packetState.getAnimation().setState(false);
      }

   }

   public boolean hasFreeMine() {
      return this.mainMiningBlock == null || this.packetMiningBlock == null;
   }

   public boolean isMining(BlockPos blockPos) {
      return this.mainMiningBlock != null && this.mainMiningBlock.getBlockPos().equals(blockPos) || this.packetMiningBlock != null && this.packetMiningBlock.getBlockPos().equals(blockPos);
   }

   public boolean isUsedByAutoMine() {
      return AutoMineModule.INSTANCE.isEnabled() && this.isEnabled();
   }

   public boolean isInstantRebreakTarget(BlockPos pos) {
      if (!this.isMining(pos)) {
         return false;
      } else if (this.miningPackets.getValue() == MiningPackets.TWO_B_TWO_T) {
         return (Boolean)this.twoBTwoTRebreak.getValue();
      } else {
         return this.remineMode.getValue() == SpeedMineModule.RemineMode.INSTANT;
      }
   }

   private void startMiningTwoBTwoT(BlockPos target, Direction direction) {
      if (this.mainMiningBlock != null && this.mainMiningBlock.isStarted() && !this.mainMiningBlock.isDoneMining() && (!(Boolean)this.doubleMine.getValue() || this.packetMiningBlock != null || !this.demoteTwoBTwoT())) {
         this.clearMainTwoBTwoT();
      }

      ItemSlot slot = AutoToolModule.INSTANCE.getBestTool(target);
      this.mainMiningBlock = MiningData.builder().blockPos(target).direction(direction).maxProgress(1.0F).player(mc.player).miningStack(slot == null ? mc.player.method_6047() : slot.getItemStack()).build();
      this.mainState = new MiningRenderState(this.mainMiningBlock, new Animation(true, 300.0F));
      this.twoBTwoTDirection = direction;
      this.twoBTwoTTicks = 0;
      this.twoBTwoTProgress = (double)0.0F;
      if (this.twoBTwoTStopCooldown == 0 && this.canBeginTwoBTwoT()) {
         this.beginTwoBTwoT();
      }

   }

   private boolean demoteTwoBTwoT() {
      BlockPos pos = this.mainMiningBlock.getBlockPos();
      if (mc.world.method_8320(pos).method_26215()) {
         return false;
      } else {
         if (!this.stopBreakTwoBTwoT(pos, false)) {
            this.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, pos, this.validFaceTwoBTwoT(pos)));
         }

         this.packetMiningBlock = this.mainMiningBlock;
         this.packetState = new MiningRenderState(this.packetMiningBlock, new Animation(true, 300.0F));
         this.twoBTwoTSecondaryTicks = this.twoBTwoTTicks;
         this.twoBTwoTSecondaryHolding = false;
         return true;
      }
   }

   private boolean canBeginTwoBTwoT() {
      long delay = System.currentTimeMillis() - this.twoBTwoTLastStopMs;
      if (delay >= 275L) {
         return true;
      } else {
         double cost = (double)((300L - delay) * (long)((Boolean)this.twoBTwoTDecoy.getValue() ? 2 : 1));
         return this.twoBTwoTDelayBalance + cost <= (double)900.0F;
      }
   }

   private void trackStartsTwoBTwoT(int starts) {
      long delay = System.currentTimeMillis() - this.twoBTwoTLastStopMs;

      for(int i = 0; i < starts; ++i) {
         if (delay >= 275L) {
            this.twoBTwoTDelayBalance *= 0.9;
         } else {
            this.twoBTwoTDelayBalance += (double)(300L - delay);
         }
      }

      this.twoBTwoTDelayBalance = MathHelper.clamp(this.twoBTwoTDelayBalance, (double)-1000.0F, (double)1000.0F);
   }

   private void beginTwoBTwoT() {
      this.mainMiningBlock.setStarted(true);
      this.trackStartsTwoBTwoT((Boolean)this.twoBTwoTDecoy.getValue() ? 2 : 1);
      BlockPos pos = this.mainMiningBlock.getBlockPos();
      if (this.faceMarginTwoBTwoT(this.twoBTwoTDirection, this.targetBoxTwoBTwoT(pos)) <= (double)0.0F) {
         this.twoBTwoTDirection = this.validFaceTwoBTwoT(pos);
      }

      this.sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, pos, this.twoBTwoTDirection));
      if ((Boolean)this.twoBTwoTDecoy.getValue()) {
         BlockPos decoyPos = pos.down(2000);
         this.sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, decoyPos, this.validFaceTwoBTwoT(decoyPos)));
      }

      this.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
   }

   private void tickTwoBTwoT() {
      if (this.twoBTwoTStopCooldown > 0) {
         --this.twoBTwoTStopCooldown;
      }

      this.tickSecondaryTwoBTwoT();
      if (this.mainMiningBlock != null) {
         BlockPos pos = this.mainMiningBlock.getBlockPos();
         if (mc.player.method_33571().squaredDistanceTo(pos.toCenterPos()) > (double)MathHelper.square((Float)this.rangeConfig.getValue())) {
            this.clearMainTwoBTwoT();
         } else {
            BlockState state = mc.world.method_8320(pos);
            if (!this.mainMiningBlock.isStarted()) {
               if (!MiningUtil.canMineBlock(state)) {
                  this.clearMainTwoBTwoT();
               } else if (!this.isMultiTasking() && this.twoBTwoTStopCooldown <= 0 && this.canBeginTwoBTwoT()) {
                  this.twoBTwoTDirection = this.validFaceTwoBTwoT(pos);
                  this.beginTwoBTwoT();
               }
            } else if (!this.mainMiningBlock.isDoneMining()) {
               if (state.method_26215()) {
                  this.clearMainTwoBTwoT();
               } else {
                  float delta = this.breakDeltaTwoBTwoT(pos, state, this.currentBestStackTwoBTwoT(pos));
                  if (delta <= 0.0F) {
                     this.sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, pos, this.twoBTwoTDirection));
                     this.clearMainTwoBTwoT();
                  } else if (!this.isMultiTasking()) {
                     ++this.twoBTwoTTicks;
                     this.twoBTwoTProgress = (double)((float)Math.max(this.twoBTwoTTicks - (Integer)this.twoBTwoTFudgeTicks.getValue(), 0) * delta);
                     this.mainMiningBlock.setLastDamage(this.mainMiningBlock.getBlockDamage());
                     float newDamage = (float)Math.min(this.twoBTwoTProgress, 0.999);
                     if (this.twoBTwoTProgress >= (Double)this.twoBTwoTThreshold.getValue() && this.stopBreakTwoBTwoT(pos, true)) {
                        newDamage = 1.0F;
                     }

                     this.mainMiningBlock.setBlockDamage(newDamage);
                  }
               }
            } else if (!(Boolean)this.twoBTwoTRebreak.getValue()) {
               this.clearMainTwoBTwoT();
            } else if (!state.method_26215()) {
               if (!this.isMultiTasking()) {
                  this.stopBreakTwoBTwoT(pos, true);
               }
            }
         }
      }
   }

   private void tickSecondaryTwoBTwoT() {
      if (this.packetMiningBlock != null) {
         BlockPos pos = this.packetMiningBlock.getBlockPos();
         BlockState state = mc.world.method_8320(pos);
         if (state.method_26215()) {
            this.clearSecondaryTwoBTwoT();
         } else if (this.twoBTwoTSecondaryHolding || !this.isMultiTasking()) {
            ++this.twoBTwoTSecondaryTicks;
            ItemSlot bestTool = AutoToolModule.INSTANCE.getBestTool(pos);
            ItemStack stack = bestTool == null ? mc.player.method_6047() : bestTool.getItemStack();
            float delta = this.breakDeltaTwoBTwoT(pos, state, stack);
            if (delta <= 0.0F) {
               this.clearSecondaryTwoBTwoT();
            } else {
               int expected = MathHelper.ceil(1.0F / delta) - 1;
               this.packetMiningBlock.setLastDamage(this.packetMiningBlock.getBlockDamage());
               this.packetMiningBlock.setBlockDamage(Math.min((float)this.twoBTwoTSecondaryTicks * delta, 1.0F));
               if (this.twoBTwoTSecondaryTicks > expected + 10) {
                  this.clearSecondaryTwoBTwoT();
               } else {
                  if (this.twoBTwoTSecondaryTicks >= expected - 1 && !this.twoBTwoTSecondaryHolding && bestTool != null && Managers.INVENTORY.startMultitickSwap(bestTool.getSlot())) {
                     this.twoBTwoTSecondaryHolding = true;
                  }

               }
            }
         }
      }
   }

   private boolean stopBreakTwoBTwoT(BlockPos target, boolean cooldown) {
      if (this.twoBTwoTSecondaryHolding) {
         return false;
      } else {
         Direction direction = this.validFaceTwoBTwoT(target);
         ItemSlot bestTool = AutoToolModule.INSTANCE.getBestTool(target);
         if (bestTool != null && !Managers.INVENTORY.startSwap(bestTool.getSlot(), this.swapType.getValue())) {
            return false;
         } else {
            if (cooldown) {
               this.twoBTwoTStopCooldown = (Integer)this.twoBTwoTBreakDelay.getValue();
            }

            this.twoBTwoTLastStopMs = System.currentTimeMillis();
            this.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, target, direction));
            this.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
            if (bestTool != null) {
               Managers.INVENTORY.endSwap(this.swapType.getValue());
            }

            return true;
         }
      }
   }

   private ItemStack currentBestStackTwoBTwoT(BlockPos pos) {
      ItemSlot bestTool = AutoToolModule.INSTANCE.getBestTool(pos);
      return bestTool == null ? mc.player.method_6047() : bestTool.getItemStack();
   }

   private float breakDeltaTwoBTwoT(BlockPos pos, BlockState state, ItemStack stack) {
      float hardness = state.method_26214(mc.world, pos);
      if (hardness == -1.0F) {
         return 0.0F;
      } else {
         int i = MiningUtil.canHarvest(stack, state) ? 30 : 100;
         return MiningUtil.getBlockBreakingSpeed(mc.player, stack, state) / hardness / (float)i;
      }
   }

   private void clearMainTwoBTwoT() {
      if (this.mainMiningBlock != null && this.mainMiningBlock.isStarted() && !this.mainMiningBlock.isDoneMining()) {
         this.sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, this.mainMiningBlock.getBlockPos(), Direction.DOWN));
      }

      this.mainMiningBlock = null;
      this.twoBTwoTDirection = null;
      this.twoBTwoTTicks = 0;
      this.twoBTwoTProgress = (double)0.0F;
      if (this.mainState != null) {
         this.mainState.getAnimation().setState(false);
      }

   }

   private void clearSecondaryTwoBTwoT() {
      if (this.twoBTwoTSecondaryHolding) {
         Managers.INVENTORY.endMultitickSwap();
      }

      this.packetMiningBlock = null;
      this.twoBTwoTSecondaryTicks = 0;
      this.twoBTwoTSecondaryHolding = false;
      if (this.packetState != null) {
         this.packetState.getAnimation().setState(false);
      }

   }

   private Direction validFaceTwoBTwoT(BlockPos target) {
      Box box = this.targetBoxTwoBTwoT(target);
      Direction best = Direction.UP;
      double bestMargin = -Double.MAX_VALUE;

      for(Direction dir : Direction.values()) {
         double margin = this.faceMarginTwoBTwoT(dir, box);
         if (margin > bestMargin) {
            bestMargin = margin;
            best = dir;
         }
      }

      return best;
   }

   private double faceMarginTwoBTwoT(Direction dir, Box box) {
      Vec3d now = mc.player.method_19538();
      Vec3d prev = new Vec3d(mc.player.field_6014, mc.player.field_6036, mc.player.field_5969);
      return Math.min(this.feetMarginTwoBTwoT(dir, box, now), this.feetMarginTwoBTwoT(dir, box, prev));
   }

   private double feetMarginTwoBTwoT(Direction dir, Box box, Vec3d feet) {
      double var10000;
      switch (dir) {
         case UP -> var10000 = feet.y + 1.62 - box.maxY;
         case DOWN -> var10000 = box.minY - (feet.y + 0.4);
         case EAST -> var10000 = feet.x - box.maxX;
         case WEST -> var10000 = box.minX - feet.x;
         case SOUTH -> var10000 = feet.z - box.maxZ;
         case NORTH -> var10000 = box.minZ - feet.z;
         default -> throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   private Box targetBoxTwoBTwoT(BlockPos target) {
      VoxelShape shape = mc.world.method_8320(target).method_26218(mc.world, target);
      Box box = shape != null && !shape.isEmpty() ? shape.getBoundingBox() : VoxelShapes.fullCube().getBoundingBox();
      return box.offset(target);
   }

   @Generated
   public Config<MiningPackets> getMiningPackets() {
      return this.miningPackets;
   }

   @Generated
   public Config<Double> getTwoBTwoTThreshold() {
      return this.twoBTwoTThreshold;
   }

   @Generated
   public Config<Integer> getTwoBTwoTFudgeTicks() {
      return this.twoBTwoTFudgeTicks;
   }

   @Generated
   public Config<Integer> getTwoBTwoTBreakDelay() {
      return this.twoBTwoTBreakDelay;
   }

   @Generated
   public Config<Boolean> getTwoBTwoTDecoy() {
      return this.twoBTwoTDecoy;
   }

   @Generated
   public Config<Boolean> getTwoBTwoTRebreak() {
      return this.twoBTwoTRebreak;
   }

   @Generated
   public Config<Boolean> getDoubleMine() {
      return this.doubleMine;
   }

   @Generated
   public Config<RemineMode> getRemineMode() {
      return this.remineMode;
   }

   @Generated
   public Config<Integer> getInstantLimit() {
      return this.instantLimit;
   }

   @Generated
   public Config<Integer> getLimitInterval() {
      return this.limitInterval;
   }

   @Generated
   public Config<Float> getRangeConfig() {
      return this.rangeConfig;
   }

   @Generated
   public Config<Float> getSpeedConfig() {
      return this.speedConfig;
   }

   @Generated
   public Config<Boolean> getMultitaskConfig() {
      return this.multitaskConfig;
   }

   @Generated
   public Config<Boolean> getRotateConfig() {
      return this.rotateConfig;
   }

   @Generated
   public Config<SilentSwapType> getSwapType() {
      return this.swapType;
   }

   @Generated
   public Config<Boolean> getAutoDisable() {
      return this.autoDisable;
   }

   @Generated
   public Config<BoxRender> getBoxMode() {
      return this.boxMode;
   }

   @Generated
   public Config<RenderDirection> getRenderDirection() {
      return this.renderDirection;
   }

   @Generated
   public Config<Boolean> getGradientConfig() {
      return this.gradientConfig;
   }

   @Generated
   public Config<Color> getMiningColor() {
      return this.miningColor;
   }

   @Generated
   public Config<Color> getBreakingColor() {
      return this.breakingColor;
   }

   @Generated
   public Config<Color> getGradientColorA() {
      return this.gradientColorA;
   }

   @Generated
   public Config<Color> getGradientColorB() {
      return this.gradientColorB;
   }

   @Generated
   public Config<Float> getGradientSpeed() {
      return this.gradientSpeed;
   }

   @Generated
   public Config<Boolean> getBloomConfig() {
      return this.bloomConfig;
   }

   @Generated
   public Config<Void> getRenderConfig() {
      return this.renderConfig;
   }

   @Generated
   public boolean isManualMining() {
      return this.isManualMining;
   }

   @Generated
   public MiningData getMainMiningBlock() {
      return this.mainMiningBlock;
   }

   @Generated
   public MiningData getPacketMiningBlock() {
      return this.packetMiningBlock;
   }

   @Generated
   public MiningRenderState getMainState() {
      return this.mainState;
   }

   @Generated
   public MiningRenderState getPacketState() {
      return this.packetState;
   }

   @Generated
   public MiningData getPendingClear() {
      return this.pendingClear;
   }

   @Generated
   public long getInstantStartMs() {
      return this.instantStartMs;
   }

   @Generated
   public int getInstantCount() {
      return this.instantCount;
   }

   @Generated
   public Direction getTwoBTwoTDirection() {
      return this.twoBTwoTDirection;
   }

   @Generated
   public int getTwoBTwoTTicks() {
      return this.twoBTwoTTicks;
   }

   @Generated
   public double getTwoBTwoTProgress() {
      return this.twoBTwoTProgress;
   }

   @Generated
   public int getTwoBTwoTSecondaryTicks() {
      return this.twoBTwoTSecondaryTicks;
   }

   @Generated
   public boolean isTwoBTwoTSecondaryHolding() {
      return this.twoBTwoTSecondaryHolding;
   }

   @Generated
   public int getTwoBTwoTStopCooldown() {
      return this.twoBTwoTStopCooldown;
   }

   @Generated
   public long getTwoBTwoTLastStopMs() {
      return this.twoBTwoTLastStopMs;
   }

   @Generated
   public double getTwoBTwoTDelayBalance() {
      return this.twoBTwoTDelayBalance;
   }

   @Generated
   public void setManualMining(boolean isManualMining) {
      this.isManualMining = isManualMining;
   }

   private static class MiningRenderState {
      private final MiningData data;
      private final Animation animation;

      @Generated
      public MiningData getData() {
         return this.data;
      }

      @Generated
      public Animation getAnimation() {
         return this.animation;
      }

      @Generated
      public MiningRenderState(MiningData data, Animation animation) {
         this.data = data;
         this.animation = animation;
      }
   }

   private static enum RenderDirection {
      OUTWARD,
      INWARD;

      // $FF: synthetic method
      private static RenderDirection[] $values() {
         return new RenderDirection[]{OUTWARD, INWARD};
      }
   }

   private static enum RemineMode {
      INSTANT,
      FAST,
      OFF;

      // $FF: synthetic method
      private static RemineMode[] $values() {
         return new RemineMode[]{INSTANT, FAST, OFF};
      }
   }
}
