package net.tidal.client.impl.module.movement;

import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.network.PlayerMoveEvent;
import net.tidal.eventbus.annotation.EventListener;

public class SafeWalkModule extends Toggleable {
   Config<Boolean> grimConfig = (new BooleanConfig.Builder("Grim")).setDescription("Allows you to clip at ledges on grim").setDefaultValue(false).build();
   private boolean sneakOverride;

   public SafeWalkModule() {
      super("SafeWalk", "Prevents walking off edges", GuiCategory.MOVEMENT);
   }

   @EventListener
   public void onMove(PlayerMoveEvent event) {
      if (mc.player.method_24828()) {
         Vec3d move = event.getMovement();
         double x = move.x;
         double y = move.y;
         double z = move.z;
         double d = 0.05;

         while(x != (double)0.0F && this.isSpaceEmpty(x, (double)-1.0F, (double)0.0F)) {
            if (x < d && x >= -d) {
               x = (double)0.0F;
            } else if (x > (double)0.0F) {
               x -= d;
            } else {
               x += d;
            }
         }

         while(z != (double)0.0F && this.isSpaceEmpty((double)0.0F, (double)-1.0F, z)) {
            if (z < d && z >= -d) {
               z = (double)0.0F;
            } else if (z > (double)0.0F) {
               z -= d;
            } else {
               z += d;
            }
         }

         while(x != (double)0.0F && z != (double)0.0F && this.isSpaceEmpty(x, (double)-1.0F, z)) {
            x = x < d && x >= -d ? (double)0.0F : (x > (double)0.0F ? x - d : x + d);
            if (z < d && z >= -d) {
               z = (double)0.0F;
            } else if (z > (double)0.0F) {
               z -= d;
            } else {
               z += d;
            }
         }

         if (!(Boolean)this.grimConfig.getValue()) {
            event.cancel();
            event.setMovement(new Vec3d(x, y, z));
         } else {
            Vec3d velocity = mc.player.method_18798();
            double deltaX = velocity.method_10216() - move.x;
            double deltaZ = velocity.method_10215() - move.z;
            this.sneakOverride = Math.abs(deltaX) > 9.0E-4 || Math.abs(deltaZ) > 9.0E-4;
            mc.options.sneakKey.setPressed(this.sneakOverride);
         }
      }
   }

   private boolean isSpaceEmpty(double offsetX, double offsetY, double offsetZ) {
      return !mc.world.method_39454(mc.player, mc.player.method_5829().offset(offsetX, offsetY, offsetZ));
   }
}
