package net.tidal.client.impl.module.world;

import lombok.Generated;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.ListeningToggleable;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.WorldEvent;
import net.tidal.client.impl.event.render.RenderTickCounterEvent;
import net.tidal.eventbus.annotation.EventListener;

public class TimerModule extends ListeningToggleable {
   public static TimerModule INSTANCE;
   Config<TickMode> modeConfig;
   Config<Float> ticksConfig;
   Config<Integer> boostConfig;
   private int boostTicks;
   private float timerTicks;
   private float prevTimerTicks;

   public TimerModule() {
      super("Timer", "Change the game tick speed", GuiCategory.PLAYER);
      this.modeConfig = (new EnumConfig.Builder<TickMode>("Mode")).setValues(TimerModule.TickMode.values()).setDescription("The mode to speed up ticks").setDefaultValue(TimerModule.TickMode.ALWAYS).build();
      this.ticksConfig = (new NumberConfig.Builder("Ticks")).setMin(0.1F).setMax(50.0F).setDefaultValue(1.5F).setDescription("The game ticks speed").build();
      this.boostConfig = (new NumberConfig.Builder("Boost")).setMin(5).setMax(60).setDefaultValue(20).setFormat(" ticks").setVisible(() -> this.modeConfig.getValue() == TimerModule.TickMode.PULSE).setDescription("The max ticks to boost").build();
      this.timerTicks = 1.0F;
      this.prevTimerTicks = 1.0F;
      INSTANCE = this;
   }

   public String getModuleData() {
      String ticks = DECIMAL_TRIMMED.format((double)this.timerTicks);
      return this.modeConfig.getValue() == TimerModule.TickMode.PULSE ? this.boostTicks + ", " + ticks : ticks;
   }

   public void onEnable() {
      if (this.modeConfig.getValue() == TimerModule.TickMode.ALWAYS) {
         this.timerTicks = (Float)this.ticksConfig.getValue();
      }

   }

   public void onDisable() {
      this.timerTicks = 1.0F;
      this.prevTimerTicks = 1.0F;
      this.boostTicks = 0;
   }

   @EventListener
   public void onWorldJoin(WorldEvent.Join event) {
      this.timerTicks = 1.0F;
   }

   @EventListener
   public void onTickPost(TickEvent.Post event) {
      if (!this.checkNull()) {
         if (this.modeConfig.getValue() == TimerModule.TickMode.PULSE) {
            if (!(mc.player.method_18798().horizontalLengthSquared() > 1.0E-7) && mc.player.method_24828()) {
               if (this.boostTicks < (Integer)this.boostConfig.getValue()) {
                  ++this.boostTicks;
               }

               this.timerTicks = this.prevTimerTicks;
            } else {
               float ticksBoosted = Math.max((Float)this.ticksConfig.getValue(), 2.0F) - 1.0F;
               if (this.boostTicks > 0) {
                  this.boostTicks = Math.max(this.boostTicks - (int)ticksBoosted, 0);
                  if (this.timerTicks < (Float)this.ticksConfig.getValue()) {
                     this.prevTimerTicks = this.timerTicks;
                     this.timerTicks = (Float)this.ticksConfig.getValue();
                  }
               } else {
                  this.timerTicks = this.prevTimerTicks;
               }
            }
         } else {
            this.timerTicks = (Float)this.ticksConfig.getValue();
         }

      }
   }

   @EventListener
   public void onTickCounter(RenderTickCounterEvent event) {
      event.cancel();
      event.setTicks(this.timerTicks);
   }

   public void setTimerTicks(float timerTicks) {
      this.timerTicks = timerTicks;
      this.prevTimerTicks = timerTicks;
   }

   @Generated
   public float getTimerTicks() {
      return this.timerTicks;
   }

   public static enum TickMode {
      ALWAYS,
      PULSE;

      // $FF: synthetic method
      private static TickMode[] $values() {
         return new TickMode[]{ALWAYS, PULSE};
      }
   }
}
