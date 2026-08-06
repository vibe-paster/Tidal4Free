package net.tidal.client.mixin.render.entity;

import net.minecraft.entity.LimbAnimator;
import net.tidal.client.impl.imixin.ILimbAnimator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({LimbAnimator.class})
public abstract class MixinLimbAnimator implements ILimbAnimator {
   @Accessor("pos")
   public abstract void setPos(float var1);
}
