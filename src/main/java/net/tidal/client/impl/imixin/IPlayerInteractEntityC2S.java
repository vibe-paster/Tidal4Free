package net.tidal.client.impl.imixin;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;

@IMixin
public interface IPlayerInteractEntityC2S {
   Entity getEntity(ClientWorld var1);

   PlayerInteractEntityC2SPacket.InteractType getInteractType();
}
