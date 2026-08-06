package net.tidal.client.mixin.render;

import net.minecraft.client.render.RenderLayer;
import net.tidal.client.impl.imixin.IMultiPhase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({RenderLayer.MultiPhase.class})
public abstract class MixinMultiPhase implements IMultiPhase {
   @Invoker("getPhases")
   public abstract RenderLayer.MultiPhaseParameters hookGetPhases();
}
