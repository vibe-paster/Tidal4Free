package net.tidal.client.mixin.render;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.item.ItemRenderState;
import net.tidal.client.impl.imixin.ILayerRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({ItemRenderState.LayerRenderState.class})
public abstract class MixinLayerRenderState implements ILayerRenderState {
   @Accessor("renderLayer")
   public abstract void setRenderLayer(RenderLayer var1);
}
