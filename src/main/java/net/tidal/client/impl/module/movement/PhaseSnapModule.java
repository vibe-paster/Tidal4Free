package net.tidal.client.impl.module.movement;

import java.util.List;
import lombok.Generated;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.event.network.PlayerMoveEvent;
import net.tidal.client.impl.module.combat.util.PhaseUtil;
import net.tidal.client.impl.module.impl.MovementModule;
import net.tidal.client.impl.module.movement.speed.BaseSpeedFeature;
import net.tidal.client.util.world.BlockUtil;
import net.tidal.eventbus.annotation.EventListener;

public class PhaseSnapModule extends MovementModule {
   private final MovementService movementService = new MovementService();

   public PhaseSnapModule() {
      super("PhaseSnap", "Snaps you into a 4 block phase", GuiCategory.MOVEMENT);
   }

   public void onEnable() {
      if (this.checkNull()) {
         this.disable();
      } else {
         this.movementService.setGoal((Vec3d)null);
         if (!PhaseUtil.isInsideBlock(mc.player)) {
            this.sendClientChatMessage("You're not phased!");
            this.disable();
         } else {
            super.onEnable();
         }
      }
   }

   public void onDisable() {
      this.movementService.setGoal((Vec3d)null);
   }

   @EventListener
   public void onMove(PlayerMoveEvent event) {
      Vec3d goal = this.findGoal(mc.player.method_5829());
      if (goal != null) {
         this.movementService.setGoal(goal);
         if (this.movementService.checkGoal()) {
            this.disable();
         } else {
            event.cancel();
            event.setMovement(this.movementService.onMoveUpdate(this, event.getMovement()));
         }
      }
   }

   public Vec3d findGoal(Box box) {
      List<BlockPos> phasedBlocks = PhaseUtil.intersectingBlocks(box);
      if (!phasedBlocks.isEmpty() && phasedBlocks.size() <= 6) {
         Box phasedBox = BlockUtil.getBoundingBox(phasedBlocks, (double)1.0F);
         double centerX = (phasedBox.minX + phasedBox.maxX) / (double)2.0F;
         double centerZ = (phasedBox.minZ + phasedBox.maxZ) / (double)2.0F;
         return new Vec3d(centerX, mc.player.method_23318(), centerZ);
      } else {
         return null;
      }
   }

   private static final class MovementService extends BaseSpeedFeature<PhaseSnapModule> {
      private Vec3d goal;

      public MovementService() {
         super("PhaseSnap-MovementHandler");
      }

      public Vec3d onMoveUpdate(PhaseSnapModule module, Vec3d currentMove) {
         Vec3d goal = this.getGoal();
         if (goal == null) {
            return currentMove;
         } else {
            Vec3d offset = goal.subtract(mc.player.method_19538());
            double speed = this.getBaseSpeed();
            return currentMove;
         }
      }

      public boolean checkGoal() {
         Vec3d goal = this.getGoal();
         if (goal == null) {
            return true;
         } else {
            Vec3d offset = goal.subtract(mc.player.method_19538());
            double dist = Math.hypot(offset.method_10216(), offset.method_10215());
            return dist < 1.0E-4;
         }
      }

      @Generated
      public void setGoal(Vec3d goal) {
         this.goal = goal;
      }

      @Generated
      public Vec3d getGoal() {
         return this.goal;
      }
   }
}
