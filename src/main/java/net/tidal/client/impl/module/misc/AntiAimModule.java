package net.tidal.client.impl.module.misc;

import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.rotation.ClientRotationEvent;
import net.tidal.client.impl.rotation.Rotation;
import net.tidal.eventbus.annotation.EventListener;

public class AntiAimModule extends Toggleable {
   Config<YawMode> yawConfig;
   Config<PitchMode> pitchConfig;
   Config<Float> spinSpeedConfig;
   Config<Integer> yawAngleConfig;
   Config<Integer> pitchAngleConfig;
   Config<Integer> jitterTicksConfig;
   private Rotation current;
   private Rotation playerRotation;

   public AntiAimModule() {
      super("AntiAim", new String[]{"SpinBot"}, "Makes it harder for enemies to hit headshots", GuiCategory.MISCELLANEOUS);
      this.yawConfig = (new EnumConfig.Builder<YawMode>("Yaw")).setValues(AntiAimModule.YawMode.values()).setDescription("The rotation spin mode for yaw").setDefaultValue(AntiAimModule.YawMode.SPIN).build();
      this.pitchConfig = (new EnumConfig.Builder<PitchMode>("Pitch")).setValues(AntiAimModule.PitchMode.values()).setDescription("The rotation spin mode for pitch").setDefaultValue(AntiAimModule.PitchMode.NONE).build();
      this.spinSpeedConfig = (new NumberConfig.Builder("SpinSpeed")).setMin(1.0F).setMax(50.0F).setDefaultValue(15.0F).setDescription("The rotation spin speed").setVisible(() -> this.yawConfig.getValue() == AntiAimModule.YawMode.SPIN).build();
      this.yawAngleConfig = (new NumberConfig.Builder("YawAngle")).setMin(-180).setMax(180).setDefaultValue(0).setFormat("deg").setDescription("The rotation spin yaw angle").setVisible(() -> this.yawConfig.getValue() == AntiAimModule.YawMode.STATIC || this.yawConfig.getValue() == AntiAimModule.YawMode.JITTER).build();
      this.pitchAngleConfig = (new NumberConfig.Builder("PitchAngle")).setMin(-90).setMax(90).setDefaultValue(0).setFormat("deg").setDescription("The rotation spin pitch angle").setVisible(() -> this.pitchConfig.getValue() == AntiAimModule.PitchMode.STATIC || this.pitchConfig.getValue() == AntiAimModule.PitchMode.JITTER).build();
      this.jitterTicksConfig = (new NumberConfig.Builder("JitterTicks")).setMin(1).setMax(20).setDefaultValue(2).setDescription("The ticks between each random rotation").setVisible(() -> this.yawConfig.getValue() == AntiAimModule.YawMode.JITTER).build();
   }

   public void onEnable() {
      if (!this.checkNull()) {
         this.playerRotation = new Rotation(mc.player);
         this.current = this.playerRotation;
      }

   }

   @EventListener(
      priority = Integer.MIN_VALUE
   )
   public void onRotation(ClientRotationEvent event) {
      if (!event.isCanceled()) {
         if (!mc.options.attackKey.isPressed() && !mc.options.useKey.isPressed()) {
            this.current = new Rotation(this.getYaw(), this.getPitch());
            event.cancel();
            event.setRotation(this.current);
         }
      }
   }

   public float getYaw() {
      float var10000;
      switch (((YawMode)this.yawConfig.getValue()).ordinal()) {
         case 0:
            var10000 = mc.player.method_36454();
            break;
         case 1:
            var10000 = mc.player.method_36454() + (float)(Integer)this.yawAngleConfig.getValue();
            break;
         case 2:
            var10000 = this.playerRotation == null ? 0.0F : this.playerRotation.getYaw();
            break;
         case 3:
            if (this.current == null) {
               var10000 = 0.0F;
            } else {
               float spin = this.current.getYaw() + (Float)this.spinSpeedConfig.getValue();
               var10000 = spin > 360.0F ? spin - 360.0F : spin;
            }
            break;
         case 4:
            var10000 = mc.player.method_36454() + (float)(mc.player.field_6012 % (Integer)this.jitterTicksConfig.getValue() == 0 ? (Integer)this.yawAngleConfig.getValue() : -(Integer)this.yawAngleConfig.getValue());
            break;
         default:
            throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   public float getPitch() {
      float var10000;
      switch (((PitchMode)this.pitchConfig.getValue()).ordinal()) {
         case 0:
            var10000 = mc.player.method_36455();
            break;
         case 1:
            var10000 = (float)(Integer)this.pitchAngleConfig.getValue();
            break;
         case 2:
            var10000 = this.playerRotation == null ? 0.0F : this.playerRotation.getPitch();
            break;
         case 3:
            var10000 = -90.0F;
            break;
         case 4:
            var10000 = 90.0F;
            break;
         case 5:
            if (this.current == null) {
               var10000 = 0.0F;
            } else {
               float jitter = this.current.getPitch() + 30.0F;
               var10000 = jitter > 90.0F ? -90.0F : (jitter < -90.0F ? 90.0F : jitter);
            }
            break;
         default:
            throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   public static enum YawMode {
      NONE,
      STATIC,
      ZERO,
      SPIN,
      JITTER;

      // $FF: synthetic method
      private static YawMode[] $values() {
         return new YawMode[]{NONE, STATIC, ZERO, SPIN, JITTER};
      }
   }

   public static enum PitchMode {
      NONE,
      STATIC,
      ZERO,
      UP,
      DOWN,
      JITTER;

      // $FF: synthetic method
      private static PitchMode[] $values() {
         return new PitchMode[]{NONE, STATIC, ZERO, UP, DOWN, JITTER};
      }
   }
}
