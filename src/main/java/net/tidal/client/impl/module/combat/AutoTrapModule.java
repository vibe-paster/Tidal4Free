package net.tidal.client.impl.module.combat;

import java.util.EnumSet;
import java.util.Map;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.ConfigGroup;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.impl.event.network.PlayerUpdateEvent;
import net.tidal.client.impl.interact.InteractDirection;
import net.tidal.client.impl.module.combat.trap.TrapLayer;
import net.tidal.client.impl.module.combat.trap.TrapModule;
import net.tidal.client.impl.module.combat.trap.TrapSpec;
import net.tidal.client.impl.module.combat.util.MovementExtrapolation;
import net.tidal.eventbus.annotation.EventListener;

public class AutoTrapModule extends TrapModule {
   Config<Float> placeRange = (new NumberConfig.Builder("Range")).setMin(1.0F).setMax(6.0F).setDefaultValue(4.0F).setFormat("m").setDescription("Range to place blocks").build();
   Config<Float> targetRange = (new NumberConfig.Builder("TargetRange")).setMin(1.0F).setMax(15.0F).setDefaultValue(10.0F).setFormat("m").setDescription("The range to target entities").build();
   Config<Integer> extrapolateTicks = (new NumberConfig.Builder("Extrapolate")).setMin(0).setDefaultValue(0).setMax(10).setFormat(" ticks").setDescription("The number of ticks ahead to predict movement").build();
   Config<Boolean> feetConfig = (new BooleanConfig.Builder("Feet")).setDescription("Traps player feet").setDefaultValue(true).build();
   Config<Boolean> bodyConfig = (new BooleanConfig.Builder("Body")).setDescription("Traps player body").setDefaultValue(true).build();
   Config<Boolean> headConfig = (new BooleanConfig.Builder("Head")).setDescription("Traps player head").setDefaultValue(false).build();
   Config<Boolean> crawlConfig = (new BooleanConfig.Builder("Crawl")).setDescription("Attempts to prevent target from standing up").setDefaultValue(false).build();
   Config<Boolean> supportConfig = (new BooleanConfig.Builder("Support")).setDescription("Supporting blocks for autotrap").setDefaultValue(true).build();
   Config<Void> targetConfig;
   Config<Boolean> instantReplace;
   Config<Boolean> autoDisable;
   private PlayerEntity trapTarget;

   public AutoTrapModule() {
      super("AutoTrap", "Traps enemies with obsidian", GuiCategory.COMBAT);
      this.targetConfig = (new ConfigGroup.Builder("Target")).addAll(this.targetRange, this.extrapolateTicks, this.feetConfig, this.bodyConfig, this.headConfig, this.crawlConfig).build();
      this.instantReplace = (new BooleanConfig.Builder("InstantReplace")).setDescription("Replaces instantly after mined").setDefaultValue(false).build();
      this.autoDisable = (new BooleanConfig.Builder("AutoDisable")).setDescription("Disables when player y-level changes").setDefaultValue(false).build();
   }

   public String getModuleData() {
      return this.trapTarget != null ? String.valueOf(this.fadeOutAnimations.size()) : super.getModuleData();
   }

   @EventListener
   public void onPlayerUpdate(PlayerUpdateEvent.Pre event) {
      if (!this.checkNull()) {
         int obbySlot = this.findBestObbySlot();
         if (obbySlot != -1) {
            if (Managers.TARGETING.hasTarget()) {
               this.trapTarget = Managers.TARGETING.getTarget();
            } else {
               this.trapTarget = Managers.TARGETING.getClosestTarget((Float)this.targetRange.getValue());
            }

            if (this.trapTarget != null) {
               Vec3d targetPos = (Integer)this.extrapolateTicks.getValue() <= 0 ? this.trapTarget.method_19538() : MovementExtrapolation.extrapolatePosition(mc.world, (box) -> mc.world.method_20812(this.trapTarget, box), this.trapTarget.method_18798(), this.trapTarget.method_5829(), (Integer)this.extrapolateTicks.getValue(), false);
               Box playerBox = this.trapTarget.method_24833(EntityPose.STANDING).offset(targetPos);
               Box boundingBox = playerBox.withMinY((double)Math.round(playerBox.minY)).shrink(0.01, 0.1, 0.01);
               TrapSpec trapSpec = TrapSpec.builder().layers(this.getLayers()).build();
               this.trapPos.calcTrap(boundingBox, trapSpec);
               this.placements.clear();

               for(Map.Entry<BlockPos, TrapLayer> entry : this.trapPos.getTrapPositionLayers().entrySet()) {
                  BlockPos blockPos = (BlockPos)entry.getKey();
                  double dist = mc.player.method_5707(blockPos.toCenterPos());
                  if (!(dist > (double)((Float)this.placeRange.getValue() * (Float)this.placeRange.getValue())) && (mc.world.method_8320(blockPos).method_45474() || (Boolean)this.instantReplace.getValue() && !(Managers.MINING.getMiningProgress(blockPos) <= 0.5F)) && Managers.INTERACT.canPlaceBlock(blockPos, this.getCurrentObbyBlock())) {
                     this.placements.add(blockPos);
                  }
               }

               if (!this.placements.isEmpty() && Managers.INTERACT.startPlacement(obbySlot)) {
                  for(BlockPos placement : this.placements) {
                     Direction direction = InteractDirection.getInteractDirection(placement);
                     if (direction == null && (Boolean)this.supportConfig.getValue()) {
                        for(Direction dir : Direction.values()) {
                           BlockPos offset = placement.offset(dir);
                           if (this.placeBlock(offset, Blocks.OBSIDIAN)) {
                              break;
                           }
                        }
                     }

                     this.placeObby(placement);
                  }

                  Managers.INTERACT.endPlacement();
               }
            }
         }
      }
   }

   @EventListener
   public void onPacketInbound(PacketEvent.Inbound event) {
      if (!this.checkNull()) {
         Packet var3 = event.getPacket();
         if (var3 instanceof BlockUpdateS2CPacket) {
            BlockUpdateS2CPacket packet = (BlockUpdateS2CPacket)var3;
            if (packet.getState().method_26215() && (Boolean)this.instantReplace.getValue()) {
               BlockPos blockPos = packet.getPos();
               if (this.trapPos.getTrapPositions().contains(blockPos)) {
                  this.runSingleObbyPlacement(blockPos);
               }
            }
         }

      }
   }

   public EnumSet<TrapLayer> getLayers() {
      EnumSet<TrapLayer> layers = EnumSet.noneOf(TrapLayer.class);
      if ((Boolean)this.feetConfig.getValue()) {
         layers.add(TrapLayer.FEET);
      }

      if ((Boolean)this.bodyConfig.getValue()) {
         layers.add(TrapLayer.BODY);
      }

      if ((Boolean)this.headConfig.getValue()) {
         layers.add(TrapLayer.CEILING);
      }

      if ((Boolean)this.crawlConfig.getValue()) {
         layers.add(TrapLayer.BODY_INTERSECT);
         layers.add(TrapLayer.FLOOR);
      }

      return layers;
   }
}
