package net.tidal.client.impl.module.movement;

import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.math.NanoTimer;
import net.tidal.client.api.math.Timer;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.ListeningToggleable;
import net.tidal.client.impl.event.entity.StepHeightEvent;
import net.tidal.client.impl.event.network.PlayerUpdateEvent;
import net.tidal.client.impl.module.world.TimerModule;
import net.tidal.client.util.text.Formatter;
import net.tidal.eventbus.annotation.EventListener;

public class StepModule extends ListeningToggleable {
   Config<Float> heightConfig = (new NumberConfig.Builder("Height")).setMin(1.0F).setMax(2.5F).setDefaultValue(2.0F).setDescription("The maximum step height").build();
   Config<StepMode> stepMode;
   Config<Boolean> timerConfig;
   private final Timer stepTimer;
   private boolean cancelTimer;

   public StepModule() {
      super("Step", "Step up blocks", GuiCategory.MOVEMENT);
      this.stepMode = (new EnumConfig.Builder<StepMode>("Mode")).setValues(StepModule.StepMode.values()).setDescription("The spoofing mode when attempting to step").setDefaultValue(StepModule.StepMode.VANILLA).build();
      this.timerConfig = (new BooleanConfig.Builder("UseTimer")).setDescription("Uses timer to prevent packet spam").setVisible(() -> this.stepMode.getValue() == StepModule.StepMode.NCP).setDefaultValue(false).build();
      this.stepTimer = new NanoTimer();
   }

   public String getModuleData() {
      return Formatter.formatEnum(this.stepMode.getValue());
   }

   public void onDisable() {
      TimerModule.INSTANCE.setTimerTicks(1.0F);
      this.cancelTimer = false;
   }

   @EventListener
   public void onStepHeight(StepHeightEvent event) {
      event.cancel();
      if (!this.checkNull() && mc.player.method_24828()) {
         if (this.stepTimer.hasPassed(200)) {
            event.setStepHeight((Float)this.heightConfig.getValue());
         }

      } else {
         event.setStepHeight(0.6F);
      }
   }

   @EventListener
   public void onPlayerUpdatePre(PlayerUpdateEvent.Pre event) {
      if (this.cancelTimer) {
         TimerModule.INSTANCE.setTimerTicks(1.0F);
         this.cancelTimer = false;
      }

   }

   @EventListener
   public void onPlayerUpdatePeri(PlayerUpdateEvent.Peri event) {
      if (!this.checkNull()) {
         if (this.stepMode.getValue() == StepModule.StepMode.NCP || this.stepMode.getValue() == StepModule.StepMode.STRICT_NCP) {
            double stepHeight = mc.player.method_23318() - mc.player.field_6036;
            if (stepHeight <= (double)0.5F || stepHeight > (double)(Float)this.heightConfig.getValue()) {
               return;
            }

            double[] offs = this.getStepOffsets(stepHeight);
            if (offs == null) {
               return;
            }

            if ((Boolean)this.timerConfig.getValue()) {
               TimerModule.INSTANCE.setTimerTicks(stepHeight > (double)1.0F ? 0.15F : 0.35F);
               this.cancelTimer = true;
            }

            for(double off : offs) {
               this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(mc.player.field_6014, mc.player.field_6036 + off, mc.player.field_5969, false, mc.player.field_5976));
            }

            this.stepTimer.reset();
         }

      }
   }

   private double[] getStepOffsets(double stepHeight) {
      double[] offsets = null;
      if (this.stepMode.getValue() == StepModule.StepMode.STRICT_NCP) {
         if (stepHeight > 1.1661) {
            offsets = new double[]{0.42, 0.7532, 1.001, 1.1661, stepHeight};
         } else if (stepHeight > 1.015) {
            offsets = new double[]{0.42, 0.7532, 1.001, stepHeight};
         } else if (stepHeight > 0.6) {
            offsets = new double[]{0.42 * stepHeight, 0.7532 * stepHeight, stepHeight};
         }

         return offsets;
      } else {
         if (stepHeight > 2.019) {
            offsets = new double[]{0.425, 0.821, 0.699, 0.599, 1.022, 1.372, 1.652, 1.869, 2.019, 1.919};
         } else if (stepHeight > (double)1.5F) {
            offsets = new double[]{0.42, 0.78, 0.63, 0.51, 0.9, 1.21, 1.45, 1.43};
         } else if (stepHeight > 1.015) {
            offsets = new double[]{0.42, 0.7532, 1.01, 1.093, 1.015};
         } else if (stepHeight > 0.6) {
            offsets = new double[]{0.42 * stepHeight, 0.7532 * stepHeight};
         }

         return offsets;
      }
   }

   private static enum StepMode {
      NCP,
      STRICT_NCP,
      VANILLA;

      // $FF: synthetic method
      private static StepMode[] $values() {
         return new StepMode[]{NCP, STRICT_NCP, VANILLA};
      }
   }
}
