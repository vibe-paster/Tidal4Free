package net.tidal.client.impl.imixin;

import java.util.Set;
import net.minecraft.entity.player.PlayerModelPart;

@IMixin
public interface IGameOptions {
   Set<PlayerModelPart> getPlayerModelParts();
}
