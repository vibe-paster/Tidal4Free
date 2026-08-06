package net.tidal.client.mixin.render.item;

import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.item.ItemRenderer;
import net.tidal.client.impl.imixin.IItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({ItemRenderer.class})
public abstract class MixinItemRenderer implements IItemRenderer {
   @Accessor("itemModelManager")
   public abstract ItemModelManager getItemModelManager();
}
