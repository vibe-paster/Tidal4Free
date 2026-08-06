package net.tidal.client.mixin.render;

import java.util.Optional;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.util.Identifier;
import net.tidal.client.impl.imixin.ITextureBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({RenderPhase.TextureBase.class})
public abstract class MixinTextureBase implements ITextureBase {
   @Invoker("getId")
   public abstract Optional<Identifier> hookGetId();
}
