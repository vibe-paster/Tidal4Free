package net.tidal.client.impl.imixin;

import java.util.List;
import net.minecraft.client.gl.PostEffectPass;

@IMixin
public interface IPostEffectProcessor {
   List<PostEffectPass> getPasses();
}
