package net.tidal.client.impl.module.movement;

import net.minecraft.entity.MovementType;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.event.network.PlayerMoveEvent;
import net.tidal.client.impl.module.impl.MovementModule;
import net.tidal.client.util.input.InputUtil;
import net.tidal.eventbus.annotation.EventListener;

public class NoAccelModule extends MovementModule {
   Config<Boolean> airConfig = (new BooleanConfig.Builder("Air")).setDescription("Allows instant acceleration in the air").setDefaultValue(false).build();
   Config<Boolean> waterConfig = (new BooleanConfig.Builder("Water")).setDescription("Allows instant acceleration in water").setDefaultValue(false).build();
   Config<Boolean> fallingConfig = (new BooleanConfig.Builder("Falling")).setDescription("Allows instant acceleration while falling").setDefaultValue(false).build();

   public NoAccelModule() {
      super("NoAccel", "Always sprint at max speed", GuiCategory.MOVEMENT);
   }

   @EventListener
   public void onPlayerMove(PlayerMoveEvent event) {
      if (!this.checkNull() && event.getType() == MovementType.SELF) {
         if ((mc.player.method_24828() || (Boolean)this.airConfig.getValue()) && (mc.player.method_24828() || !(mc.player.method_18798().y < (double)0.0F) || (Boolean)this.fallingConfig.getValue()) && (!mc.player.method_5799() || (Boolean)this.waterConfig.getValue()) && InputUtil.isInputtingMovement()) {
            double speedEffect = (double)1.0F;
            double slowEffect = (double)1.0F;
            if (mc.player.method_6059(StatusEffects.SPEED)) {
               double amplifier = (double)mc.player.method_6112(StatusEffects.SPEED).getAmplifier();
               speedEffect = (double)1.0F + 0.2 * (amplifier + (double)1.0F);
            }

            if (mc.player.method_6059(StatusEffects.SLOWNESS)) {
               double amplifier = (double)mc.player.method_6112(StatusEffects.SLOWNESS).getAmplifier();
               slowEffect = (double)1.0F + 0.2 * (amplifier + (double)1.0F);
            }

            double base = (double)0.2873F * speedEffect / slowEffect;
            Vec2f motion = this.strafe((float)base);
            event.cancel();
            event.setMovement(new Vec3d((double)motion.x, event.getMovement().y, (double)motion.y));
         }
      }
   }
}
