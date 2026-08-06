package net.tidal.client.impl.module.movement;

import net.minecraft.util.math.Box;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.math.NanoTimer;
import net.tidal.client.api.math.Timer;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.network.PlayerMoveEvent;
import net.tidal.client.impl.event.network.TickMovementEvent;
import net.tidal.client.impl.module.impl.MovementModule;
import net.tidal.eventbus.annotation.EventListener;

public class FastFallModule extends MovementModule {
   Config<FallMode> modeConfig;
   Config<Float> heightConfig;
   Config<Integer> shiftTicksConfig;
   private boolean prevOnGround;
   private boolean cancelFallMovement;
   private int fallTicks;
   private final Timer fallTimer;

   public FastFallModule() {
      super("FastFall", new String[]{"ReverseStep"}, "Falls faster", GuiCategory.MOVEMENT);
      this.modeConfig = (new EnumConfig.Builder<FallMode>("Mode")).setValues(FastFallModule.FallMode.values()).setDescription("The mode for increasing fall speed").setDefaultValue(FastFallModule.FallMode.STEP).build();
      this.heightConfig = (new NumberConfig.Builder("Height")).setMin(1.0F).setMax(10.0F).setDefaultValue(3.0F).setDescription("The fall height to activate fast fall").build();
      this.shiftTicksConfig = (new NumberConfig.Builder("Ticks")).setMin(1).setMax(5).setDefaultValue(1).setVisible(() -> this.modeConfig.getValue() == FastFallModule.FallMode.SHIFT).setDescription("The number of ticks to shift").build();
      this.fallTimer = new NanoTimer();
   }

   public void onDisable() {
      this.cancelFallMovement = false;
      this.fallTicks = 0;
   }

   @EventListener
   public void onTick(TickEvent.Pre event) {
      if (!this.checkNull()) {
         this.prevOnGround = mc.player.method_24828();
         if (this.modeConfig.getValue() == FastFallModule.FallMode.STEP) {
            if (!Managers.ANTICHEAT.hasPassedSinceSetback(1000L) || SpeedModule.INSTANCE.isEnabled() || FlightModule.INSTANCE.isEnabled() || !this.canFastFall()) {
               return;
            }

            double fallHeight = this.traceDown();
            if (fallHeight > 0.01 && fallHeight <= (double)(Float)this.heightConfig.getValue() && mc.player.method_24828()) {
               mc.player.method_18800(this.getMotionX() * 0.05, (double)-3.0F, this.getMotionZ() * 0.05);
            }
         }

      }
   }

   @EventListener
   public void onTickMovement(TickMovementEvent event) {
      if (this.modeConfig.getValue() == FastFallModule.FallMode.SHIFT) {
         if (!Managers.ANTICHEAT.hasPassedSinceSetback(1000L) || SpeedModule.INSTANCE.isEnabled() || FlightModule.INSTANCE.isEnabled() || !this.canFastFall() || !this.fallTimer.hasPassed(1000)) {
            return;
         }

         double fallHeight = this.traceDown();
         if (fallHeight > 0.01 && fallHeight <= (double)(Float)this.heightConfig.getValue() + 0.01) {
            if (mc.player.method_24828()) {
               this.setMotionXZ(this.getMotionX() * 0.05, this.getMotionZ() * 0.05);
            }

            if (this.getMotionY() < (double)0.0F && this.prevOnGround && !mc.player.method_24828()) {
               this.fallTimer.reset();
               event.cancel();
               event.setIterations((Integer)this.shiftTicksConfig.getValue());
               this.cancelFallMovement = true;
               this.fallTicks = 0;
            }
         }
      }

   }

   @EventListener
   public void onPlayerMove(PlayerMoveEvent event) {
      if (this.cancelFallMovement && this.modeConfig.getValue() == FastFallModule.FallMode.SHIFT) {
         event.setMovement(event.getMovement().multiply((double)0.0F, (double)1.0F, (double)0.0F));
         this.setMotionXZ((double)0.0F, (double)0.0F);
         ++this.fallTicks;
         if (this.fallTicks > (Integer)this.shiftTicksConfig.getValue()) {
            this.cancelFallMovement = false;
            this.fallTicks = 0;
         }
      }

   }

   private double traceDown() {
      Box bb = mc.player.method_5829();

      for(double i = (double)0.0F; i < (double)(Float)this.heightConfig.getValue() + (double)0.5F; i += 0.01) {
         if (!mc.world.method_8587(mc.player, bb.offset((double)0.0F, -i, (double)0.0F))) {
            return i;
         }
      }

      return (double)-1.0F;
   }

   private boolean canFastFall() {
      return mc.player.method_5854() == null && !mc.player.method_6128() && !mc.player.method_21754() && !mc.player.method_5771() && !mc.player.method_5799() && !mc.player.input.playerInput.jump() && !mc.player.input.playerInput.sneak();
   }

   public static enum FallMode {
      STEP,
      SHIFT;

      // $FF: synthetic method
      private static FallMode[] $values() {
         return new FallMode[]{STEP, SHIFT};
      }
   }
}
