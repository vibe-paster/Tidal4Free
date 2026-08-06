package net.tidal.client.impl.module.movement;

import lombok.Generated;
import net.minecraft.entity.MovementType;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.network.PlayerMoveEvent;
import net.tidal.client.impl.module.impl.MovementModule;
import net.tidal.client.impl.module.movement.speed.BaseSpeedFeature;
import net.tidal.client.impl.module.movement.speed.SpeedMode;
import net.tidal.client.impl.module.movement.speed.Strafe;
import net.tidal.client.util.input.InputUtil;
import net.tidal.eventbus.annotation.EventListener;

public class SpeedModule extends MovementModule {
   public static SpeedModule INSTANCE;
   Config<SpeedMode> modeConfig;
   Config<Float> speedConfig;
   Config<Boolean> fastConfig;
   Config<Boolean> useTimerConfig;
   Config<Boolean> inWaterConfig;

   public SpeedModule() {
      super("Speed", new String[]{"Strafe"}, "Move faster", GuiCategory.MOVEMENT);
      this.modeConfig = (new EnumConfig.Builder<SpeedMode>("Mode")).setValues(SpeedMode.values()).setDescription("The mode for accelerating the player").setDefaultValue(SpeedMode.VANILLA).build();
      this.speedConfig = (new NumberConfig.Builder("Speed")).setMin(0.1F).setMax(5.0F).setDefaultValue(0.5F).setVisible(() -> this.modeConfig.getValue() == SpeedMode.VANILLA).setDescription("Movement speed").build();
      this.fastConfig = (new BooleanConfig.Builder("Fast")).setDescription("Falls to the ground faster").setVisible(() -> this.modeConfig.getValue() == SpeedMode.STRAFE_STRICT).setDefaultValue(false).build();
      this.useTimerConfig = (new BooleanConfig.Builder("UseTimer")).setDescription("Uses timer to move faster").setVisible(() -> ((SpeedMode)this.modeConfig.getValue()).getFeature() instanceof Strafe).setDefaultValue(false).build();
      this.inWaterConfig = (new BooleanConfig.Builder("InWater")).setDescription("Applies speed when in water/lava").setDefaultValue(false).build();
      INSTANCE = this;
   }

   public String getModuleData() {
      return ((SpeedMode)this.modeConfig.getValue()).getFeature().getName();
   }

   public void onDisable() {
      ((SpeedMode)this.modeConfig.getValue()).getFeature().reset();
   }

   @EventListener
   public void onTick(TickEvent.Post event) {
      if (!this.checkNull()) {
         ((SpeedMode)this.modeConfig.getValue()).getFeature().onDistanceTraveled();
      }

   }

   @EventListener(
      priority = -1001
   )
   public void onPlayerMove(PlayerMoveEvent event) {
      if (!this.checkNull() && event.getType() == MovementType.SELF) {
         BaseSpeedFeature<SpeedModule> speedFeature = ((SpeedMode)this.modeConfig.getValue()).getFeature();
         if (!this.canApplySpeed()) {
            speedFeature.reset();
         } else {
            event.cancel();
            event.setMovement(speedFeature.onMoveUpdate(this, event.getMovement()));
         }
      }
   }

   private boolean canApplySpeed() {
      return Managers.ANTICHEAT.hasPassedSinceSetback(100L) && InputUtil.isInputtingMovement() && !mc.player.method_31549().flying && mc.player.method_5854() == null && !mc.player.method_6128() && !mc.player.method_21754() && mc.player.field_6017 <= 2.0F && (!mc.player.method_5771() && !mc.player.method_5799() || (Boolean)this.inWaterConfig.getValue());
   }

   @Generated
   public Config<SpeedMode> getModeConfig() {
      return this.modeConfig;
   }

   @Generated
   public Config<Float> getSpeedConfig() {
      return this.speedConfig;
   }

   @Generated
   public Config<Boolean> getFastConfig() {
      return this.fastConfig;
   }

   @Generated
   public Config<Boolean> getUseTimerConfig() {
      return this.useTimerConfig;
   }

   @Generated
   public Config<Boolean> getInWaterConfig() {
      return this.inWaterConfig;
   }
}
