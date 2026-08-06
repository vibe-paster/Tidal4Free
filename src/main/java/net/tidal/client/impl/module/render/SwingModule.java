package net.tidal.client.impl.module.render;

import net.minecraft.util.Hand;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.entity.HandSwingDurationEvent;
import net.tidal.client.impl.event.network.SwingHandEvent;
import net.tidal.client.impl.event.render.item.SwingAnimFactorEvent;
import net.tidal.eventbus.annotation.EventListener;

public class SwingModule extends Toggleable {
   public static SwingModule INSTANCE;
   Config<Hand> swingHand;
   Config<Integer> swingSpeed;
   Config<Boolean> oldSwingAnim;
   private Hand prevHand;

   public SwingModule() {
      super("Swing", "Change the swing animation", GuiCategory.RENDER);
      this.swingHand = (new EnumConfig.Builder<Hand>("Hand")).setValues(Hand.values()).setDescription("The swinging hand").setDefaultValue(Hand.MAIN_HAND).build();
      this.swingSpeed = (new NumberConfig.Builder("Speed")).setMin(0).setMax(20).setDefaultValue(20).setDescription("The speed factor of swinging your hand").build();
      this.oldSwingAnim = (new BooleanConfig.Builder("OldSwingAnim")).setDescription("Uses the old hand swinging animations").setDefaultValue(false).build();
      INSTANCE = this;
   }

   public void onEnable() {
      if (mc.player != null) {
         this.prevHand = mc.player.field_6266;
      }

   }

   public void onDisable() {
      if (mc.player != null) {
         mc.player.field_6266 = this.prevHand;
      }

   }

   @EventListener
   public void onSwingHand(SwingHandEvent event) {
      mc.player.field_6266 = this.getSwingHand();
   }

   @EventListener
   public void onSwingDuration(HandSwingDurationEvent event) {
      event.cancel();
      event.setSwingDuration(Math.max(2, 20 - (Integer)this.swingSpeed.getValue()));
   }

   @EventListener
   public void onSwingAnimFactor(SwingAnimFactorEvent event) {
      if ((Boolean)this.oldSwingAnim.getValue()) {
         event.cancel();
      }

   }

   public Hand getSwingHand() {
      return this.swingHand.getValue();
   }
}
