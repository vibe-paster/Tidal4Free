package net.tidal.client.impl.imixin;

import net.minecraft.network.PacketCallbacks;
import net.minecraft.network.packet.Packet;
import org.jetbrains.annotations.Nullable;

@IMixin
public interface IClientConnection {
   void hookSendInternal(Packet<?> var1, @Nullable PacketCallbacks var2, boolean var3);
}
