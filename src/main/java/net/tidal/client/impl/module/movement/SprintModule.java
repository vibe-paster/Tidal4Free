package net.tidal.client.impl.module.movement;

import net.minecraft.entity.effect.StatusEffects;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.entity.PlayerJumpEvent;
import net.tidal.client.impl.event.network.StopSprintingEvent;
import net.tidal.client.impl.module.combat.util.PhaseUtil;
import net.tidal.client.impl.module.impl.MovementModule;
import net.tidal.client.impl.module.render.FreecamModule;
import net.tidal.client.impl.rotation.ClientRotationEvent;
import net.tidal.client.util.input.InputUtil;
import net.tidal.client.util.text.Formatter;
import net.tidal.eventbus.annotation.EventListener;

public class SprintModule extends MovementModule {
   Config<SprintMode> modeConfig;
   Config<Boolean> rotateConfig;
   Config<Boolean> jumpFixConfig;

   public SprintModule() {
      super("Sprint", "Automatically sprints", GuiCategory.MOVEMENT);
      this.modeConfig = (new EnumConfig.Builder<SprintMode>("Mode")).setValues(SprintModule.SprintMode.values()).setDescription("The Sprinting mode. Rage allows for multi-directional sprinting").setDefaultValue(SprintModule.SprintMode.LEGIT).build();
      this.rotateConfig = (new BooleanConfig.Builder("Rotate")).setDescription("Rotates before sprinting horizontally/backwards").setVisible(() -> ((SprintMode)this.modeConfig.getValue()).equals(SprintModule.SprintMode.RAGE)).setDefaultValue(false).build();
      this.jumpFixConfig = (new BooleanConfig.Builder("JumpFix")).setDescription("Fixes jumping slowdown in Rage sprint").setVisible(() -> ((SprintMode)this.modeConfig.getValue()).equals(SprintModule.SprintMode.RAGE)).setDefaultValue(false).build();
   }

   public String getModuleData() {
      return Formatter.formatEnum(this.modeConfig.getValue());
   }

   @EventListener
   public void onTickPre(TickEvent.Post event) {
      if (!this.checkNull()) {
         if (this.canSprint() && this.checkCollisions()) {
            switch (((SprintMode)this.modeConfig.getValue()).ordinal()) {
               case 0:
                  if (mc.player.input.hasForwardMovement()) {
                     mc.player.method_5728(true);
                  }
                  break;
               case 1:
                  float sprintYaw = InputUtil.getYawFromInput(mc.player.method_36454());
                  if ((Boolean)this.rotateConfig.getValue() && !Managers.ROTATION.isFacingYaw(sprintYaw)) {
                     mc.player.method_5728(false);
                     return;
                  }

                  mc.player.method_5728(true);
            }

         } else {
            mc.player.method_5728(false);
         }
      }
   }

   @EventListener
   public void onClientRotation(ClientRotationEvent event) {
      if (this.modeConfig.getValue() == SprintModule.SprintMode.RAGE && (Boolean)this.rotateConfig.getValue() && this.canSprint()) {
         if (!event.isCanceled() && !FreecamModule.INSTANCE.isEnabled()) {
            float sprintYaw = InputUtil.getYawFromInput(mc.player.method_36454());
            event.cancel();
            event.setYaw(sprintYaw);
         }
      }
   }

   @EventListener
   public void onStopSprinting(StopSprintingEvent event) {
      if (this.canSprint() && this.checkCollisions() && this.modeConfig.getValue() == SprintModule.SprintMode.RAGE) {
         event.cancel();
      }

   }

   @EventListener
   public void onJumpYaw(PlayerJumpEvent.Yaw event) {
      if ((Boolean)this.jumpFixConfig.getValue() && this.modeConfig.getValue() == SprintModule.SprintMode.RAGE) {
         float yaw = event.getYaw();
         float forward = Math.signum(mc.player.input.getMovementInput().y);
         float strafe = 90.0F * Math.signum(mc.player.input.getMovementInput().x);
         if (forward != 0.0F) {
            strafe *= forward * 0.5F;
         }

         yaw -= strafe;
         if (forward < 0.0F) {
            yaw -= 180.0F;
         }

         event.receiveCanceled();
         event.setYaw(yaw);
      }

   }

   private boolean canSprint() {
      return InputUtil.isInputtingMovement() && !PhaseUtil.isInsideWeb(mc.player) && !mc.player.method_5715() && mc.player.method_5854() == null && !mc.player.method_6128() && !mc.player.method_5799() && !mc.player.method_5771() && !mc.player.method_21754() && !mc.player.method_6059(StatusEffects.BLINDNESS) && (float)mc.player.method_7344().getFoodLevel() > 6.0F;
   }

   private boolean checkCollisions() {
      return !mc.player.field_5976 || mc.player.field_34927;
   }

   private static enum SprintMode {
      LEGIT,
      RAGE;

      // $FF: synthetic method
      private static SprintMode[] $values() {
         return new SprintMode[]{LEGIT, RAGE};
      }
   }
}
