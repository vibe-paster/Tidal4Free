package net.tidal.client.mixin.network.packet.c2s;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.tidal.client.impl.imixin.IPlayerInteractEntityC2S;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({PlayerInteractEntityC2SPacket.class})
public abstract class MixinPlayerInteractC2SPacket implements IPlayerInteractEntityC2S {
   @Shadow
   @Final
   private PlayerInteractEntityC2SPacket.InteractTypeHandler field_12871;
   @Shadow
   @Final
   private int field_12870;

   public Entity getEntity(ClientWorld world) {
      return world.method_8469(this.field_12870);
   }

   public PlayerInteractEntityC2SPacket.InteractType getInteractType() {
      return this.field_12871.getType();
   }
}
