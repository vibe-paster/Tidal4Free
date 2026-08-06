package net.tidal.client.mixin.render.item;

import net.minecraft.client.render.item.ItemRenderState;
import net.tidal.client.impl.imixin.IItemRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({ItemRenderState.class})
public abstract class MixinItemRenderState implements IItemRenderState {
   @Accessor("layerCount")
   public abstract int getLayerCount();

   @Accessor("layers")
   public abstract ItemRenderState.LayerRenderState[] getLayers();
}
