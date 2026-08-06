package net.tidal.client.impl.imixin;

import java.util.Optional;
import net.minecraft.util.math.Vec3d;

@IMixin
public interface IExplosionS2CPacket {
   void setPlayerKnockback(Optional<Vec3d> var1);
}
