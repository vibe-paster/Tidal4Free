package net.tidal.client.mixin.input;

import net.minecraft.client.input.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({Input.class})
public class MixinInput {
   @Shadow
   public float field_3907;
   @Shadow
   public float field_3905;
}
