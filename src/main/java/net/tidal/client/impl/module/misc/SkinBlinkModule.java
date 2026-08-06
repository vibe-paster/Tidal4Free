package net.tidal.client.impl.module.misc;

import java.util.Set;
import net.minecraft.entity.player.PlayerModelPart;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.math.NanoTimer;
import net.tidal.client.api.math.Timer;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.imixin.IGameOptions;
import net.tidal.eventbus.annotation.EventListener;

public class SkinBlinkModule extends Toggleable {
   Config<Integer> blinkDelay = (new NumberConfig.Builder("Delay")).setMin(100).setMax(2000).setDefaultValue(1000).setFormat("ms").setDescription("The delay between toggling parts").build();
   private final Timer blinkTimer = new NanoTimer();
   private Set<PlayerModelPart> enabledPlayerModelParts;

   public SkinBlinkModule() {
      super("SkinBlink", "Toggles skin model parts", GuiCategory.MISCELLANEOUS);
   }

   public void onEnable() {
      if (mc.options != null) {
         this.enabledPlayerModelParts = ((IGameOptions)mc.options).getPlayerModelParts();
      }
   }

   public void onDisable() {
      if (this.enabledPlayerModelParts != null && mc.options != null && mc.player != null) {
         for(PlayerModelPart modelPart : PlayerModelPart.values()) {
            mc.options.setPlayerModelPart(modelPart, this.enabledPlayerModelParts.contains(modelPart));
         }

         mc.player.networkHandler.syncOptions(mc.options.getSyncedOptions());
      }
   }

   @EventListener
   public void onTick(TickEvent.Post event) {
      if (!this.checkNull()) {
         if (this.blinkTimer.hasPassed((Number)this.blinkDelay.getValue())) {
            Set<PlayerModelPart> currentModelParts = ((IGameOptions)mc.options).getPlayerModelParts();

            for(PlayerModelPart modelPart : PlayerModelPart.values()) {
               mc.options.setPlayerModelPart(modelPart, !currentModelParts.contains(modelPart));
            }

            mc.player.networkHandler.syncOptions(mc.options.getSyncedOptions());
            this.blinkTimer.reset();
         }

      }
   }
}
