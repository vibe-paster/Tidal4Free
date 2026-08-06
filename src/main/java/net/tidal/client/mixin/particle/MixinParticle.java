package net.tidal.client.mixin.particle;

import net.minecraft.client.particle.Particle;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({Particle.class})
public abstract class MixinParticle {
   @Shadow
   @Final
   protected Random field_3840;

   @Shadow
   public abstract void method_3084(float var1, float var2, float var3);
}
