package net.tidal.client.mixin.gl;

import java.util.List;
import net.minecraft.client.gl.PostEffectPass;
import net.minecraft.client.gl.PostEffectProcessor;
import net.tidal.client.impl.imixin.IPostEffectProcessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({PostEffectProcessor.class})
public abstract class MixinPostEffectProcessor implements IPostEffectProcessor {
   @Accessor("passes")
   public abstract List<PostEffectPass> getPasses();
}
