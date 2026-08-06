package net.tidal.client.impl.imixin;

import java.util.Optional;
import net.minecraft.util.Identifier;

@IMixin
public interface ITextureBase {
   Optional<Identifier> hookGetId();
}
