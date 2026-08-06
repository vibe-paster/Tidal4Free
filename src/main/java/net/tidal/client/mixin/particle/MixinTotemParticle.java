package net.tidal.client.mixin.particle;

import java.awt.Color;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.particle.TotemParticle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;
import net.tidal.client.impl.event.particle.TotemParticleEvent;
import net.tidal.eventbus.EventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({TotemParticle.class})
public abstract class MixinTotemParticle extends MixinParticle {
   @Inject(
      method = {"<init>"},
      at = {@At("TAIL")}
   )
   private void hookInit(ClientWorld world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteProvider spriteProvider, CallbackInfo ci) {
      TotemParticleEvent totemParticleEvent = new TotemParticleEvent();
      EventBus.INSTANCE.dispatch(totemParticleEvent);
      if (totemParticleEvent.isCanceled()) {
         Color color = totemParticleEvent.getColor();
         if (this.field_3840.nextInt(4) == 0) {
            float r2 = (float)color.getRed() * 0.8F / 255.0F;
            float g2 = (float)color.getGreen() * 0.8F / 255.0F;
            float b2 = (float)color.getBlue() * 0.8F / 255.0F;
            this.method_3084(r2, g2, b2);
         } else {
            float r1 = MathHelper.clamp((float)color.getRed() / 255.0F + this.field_3840.nextFloat() * 0.1F, 0.0F, 1.0F);
            float g1 = MathHelper.clamp((float)color.getGreen() / 255.0F + this.field_3840.nextFloat() * 0.1F, 0.0F, 1.0F);
            float b1 = MathHelper.clamp((float)color.getBlue() / 255.0F + this.field_3840.nextFloat() * 0.1F, 0.0F, 1.0F);
            this.method_3084(r1, g1, b1);
         }
      }

   }
}
