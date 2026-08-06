package net.tidal.client.mixin.network.packet.c2s;

import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.tidal.client.impl.imixin.IPlayerMoveC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({PlayerMoveC2SPacket.class})
public abstract class MixinPlayerMoveC2SPacket implements IPlayerMoveC2SPacket {
   @Accessor("onGround")
   @Mutable
   public abstract void setOnGround(boolean var1);

   @Accessor("x")
   @Mutable
   public abstract void setX(double var1);

   @Accessor("y")
   @Mutable
   public abstract void setY(double var1);

   @Accessor("z")
   @Mutable
   public abstract void setZ(double var1);

   @Accessor("yaw")
   @Mutable
   public abstract void setYaw(float var1);

   @Accessor("pitch")
   @Mutable
   public abstract void setPitch(float var1);
}
