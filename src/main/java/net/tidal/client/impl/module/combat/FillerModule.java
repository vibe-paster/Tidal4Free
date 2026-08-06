package net.tidal.client.impl.module.combat;

import java.util.Arrays;
import java.util.Collection;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Direction.Type;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.config.ToggleableConfigGroup;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.combat.hole.HoleData;
import net.tidal.client.impl.event.network.PlayerUpdateEvent;
import net.tidal.client.impl.module.combat.util.MovementExtrapolation;
import net.tidal.client.impl.module.impl.ObsidianPlacerModule;
import net.tidal.eventbus.annotation.EventListener;

public class FillerModule extends ObsidianPlacerModule {
   public static FillerModule INSTANCE;
   Config<FillMode> fillMode;
   Config<Float> targetRange;
   Config<Float> placeRange;
   Config<Integer> extrapolateTicks;
   Config<Float> smartRange;
   Config<Float> safetyRange;
   Config<Boolean> smartFill;
   Config<Boolean> doublesConfig;
   Config<Boolean> autoDisable;

   public FillerModule() {
      super("Filler", new String[]{"HoleFill"}, "Fills in blocks around you", GuiCategory.COMBAT);
      this.fillMode = (new EnumConfig.Builder<FillMode>("Mode")).setValues(FillerModule.FillMode.values()).setDescription("The area to fill").setDefaultValue(FillerModule.FillMode.HOLES).build();
      this.targetRange = (new NumberConfig.Builder("TargetRange")).setMin(1.0F).setMax(15.0F).setDefaultValue(10.0F).setFormat("m").setDescription("The range to target entities").build();
      this.placeRange = (new NumberConfig.Builder("Range")).setMin(1.0F).setMax(6.0F).setDefaultValue(4.0F).setFormat("m").setDescription("Range to place blocks").build();
      this.extrapolateTicks = (new NumberConfig.Builder("Extrapolate")).setMin(0).setDefaultValue(0).setMax(10).setFormat(" ticks").setDescription("The number of ticks ahead to predict movement").build();
      this.smartRange = (new NumberConfig.Builder("SmartRange")).setMin(0.0F).setMax(6.0F).setDefaultValue(2.0F).setFormat("m").setDescription("If hole is within this distance of a hole we will fill that hole").build();
      this.safetyRange = (new NumberConfig.Builder("SafetyRange")).setMin(0.0F).setMax(4.0F).setDefaultValue(2.0F).setFormat("m").setDescription("If you are within this distance of the hole, it will not be filled").build();
      this.smartFill = (new ToggleableConfigGroup.Builder("Smart")).addAll(this.smartRange, this.safetyRange).setDefaultValue(true).setDescription("Only fills holes that are close to players").setVisible(() -> this.fillMode.getValue() == FillerModule.FillMode.HOLES).build();
      this.doublesConfig = (new BooleanConfig.Builder("Doubles")).setDescription("Fills in double holes").setVisible(() -> this.fillMode.getValue() == FillerModule.FillMode.HOLES).setDefaultValue(false).build();
      this.autoDisable = (new BooleanConfig.Builder("AutoDisable")).setDescription("Disables after filling").setDefaultValue(false).build();
      INSTANCE = this;
   }

   @EventListener
   public void onUpdate(PlayerUpdateEvent.Pre event) {
      if (!this.checkNull()) {
         int obbySlot = this.findBestObbySlot();
         if (obbySlot != -1) {
            PlayerEntity target;
            if (Managers.TARGETING.hasTarget()) {
               target = Managers.TARGETING.getTarget();
            } else {
               target = Managers.TARGETING.getClosestTarget((Float)this.targetRange.getValue());
            }

            if (target != null) {
               Vec3d targetPos = (Integer)this.extrapolateTicks.getValue() <= 0 ? target.method_19538() : MovementExtrapolation.extrapolatePosition(mc.world, (box) -> mc.world.method_20812(target, box), target.method_18798(), target.method_5829(), (Integer)this.extrapolateTicks.getValue(), false);
               this.placements.clear();
               if (this.fillMode.getValue() == FillerModule.FillMode.HOLES) {
                  for(HoleData data : this.getFilteredHoles(targetPos)) {
                     this.placements.addAll(Arrays.asList(data.getHolePos()));
                  }
               } else {
                  BlockPos playerPos = BlockPos.ofFloored(targetPos.method_10216(), targetPos.method_10214() + 0.08, targetPos.method_10215()).down();

                  for(Direction direction : Type.HORIZONTAL) {
                     BlockPos pos = playerPos.offset(direction);
                     if (!(mc.player.method_5707(pos.toCenterPos()) > (double)MathHelper.square((Float)this.placeRange.getValue()))) {
                        this.placements.add(pos);
                     }
                  }
               }

               for(BlockPos placement : this.placements) {
                  this.runSingleBlockPlacement(placement, Blocks.OBSIDIAN, obbySlot);
               }

               if ((Boolean)this.autoDisable.getValue()) {
                  this.disable();
               }

            }
         }
      }
   }

   public Collection<HoleData> getFilteredHoles(Vec3d targetPos) {
      Collection<HoleData> latestHoleData = (Collection)Managers.HOLE.getResults();
      latestHoleData.removeIf((hole) -> hole.checkRange(mc.player.method_19538(), (Float)this.placeRange.getValue()) || hole.getHolePos().length > 1 && !(Boolean)this.doublesConfig.getValue());
      if ((Boolean)this.smartFill.getValue()) {
         latestHoleData.removeIf((hole) -> {
            if (hole.checkRange(targetPos, (Float)this.smartRange.getValue())) {
               return true;
            } else {
               return !hole.checkRange(mc.player.method_19538(), (Float)this.safetyRange.getValue());
            }
         });
         return latestHoleData;
      } else {
         return latestHoleData;
      }
   }

   public boolean shouldGetDoubles() {
      return this.isEnabled() && (Boolean)this.doublesConfig.getValue();
   }

   public static enum FillMode {
      HOLES,
      FLATTEN;

      // $FF: synthetic method
      private static FillMode[] $values() {
         return new FillMode[]{HOLES, FLATTEN};
      }
   }
}
