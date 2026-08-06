package net.tidal.client.impl.module.movement;

import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.LlamaEntity;
import net.minecraft.util.math.MathHelper;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.MouseEvent;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.eventbus.annotation.EventListener;

public class YawModule extends Toggleable {
   Config<Boolean> lockYaw = (new BooleanConfig.Builder("Lock")).setDescription("Locks your yaw").setDefaultValue(false).build();

   public YawModule() {
      super("Yaw", "Fixes your yaw to a direction", GuiCategory.MOVEMENT);
   }

   @EventListener
   public void onTick(TickEvent.Pre event) {
      if (!this.checkNull()) {
         float yaw = (float)Math.round(mc.player.method_36454() / 45.0F) * 45.0F;
         Entity vehicle = mc.player.method_5854();
         if (vehicle != null) {
            vehicle.setYaw(yaw);
            if (vehicle instanceof LlamaEntity) {
               LlamaEntity llama = (LlamaEntity)vehicle;
               llama.method_5847(yaw);
            }

         } else {
            mc.player.method_36456(yaw);
            mc.player.method_5847(yaw);
         }
      }
   }

   @EventListener
   public void onMouseUpdate(MouseEvent event) {
      if ((Boolean)this.lockYaw.getValue()) {
         event.cancel();
         float f = (float)event.getCursorDeltaY() * 0.15F;
         mc.player.method_36457(MathHelper.clamp(mc.player.method_36455() + f, -90.0F, 90.0F));
      }

   }
}
