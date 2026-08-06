package net.tidal.client.mixin.network;

import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketCallbacks;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.impl.event.network.EntitySpawnEvent;
import net.tidal.client.impl.event.network.ExplosionEvent;
import net.tidal.client.impl.event.network.RotationUpdateEvent;
import net.tidal.client.impl.imixin.IClientConnection;
import net.tidal.client.impl.imixin.IClientPlayNetworkHandler;
import net.tidal.eventbus.EventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayNetworkHandler.class})
public abstract class MixinClientPlayNetworkHandler extends MixinClientCommonNetworkHandler implements IClientPlayNetworkHandler {
   @Shadow
   public abstract ClientConnection method_48296();

   @Inject(
      method = {"onPlayerPositionLook"},
      at = {@At("HEAD")}
   )
   private void hookPlayerPositionLookPre(PlayerPositionLookS2CPacket packet, CallbackInfo ci) {
      RotationUpdateEvent.Pre event = new RotationUpdateEvent.Pre();
      EventBus.INSTANCE.dispatch(event);
   }

   @Inject(
      method = {"onPlayerPositionLook"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/network/ClientConnection;send(Lnet/minecraft/network/packet/Packet;)V",
   shift = Shift.BEFORE,
   ordinal = 0
)}
   )
   private void hookPlayerPositionLookPrePacket(PlayerPositionLookS2CPacket packet, CallbackInfo ci) {
      RotationUpdateEvent.PrePacket event = new RotationUpdateEvent.PrePacket();
      EventBus.INSTANCE.dispatch(event);
   }

   @Inject(
      method = {"onPlayerPositionLook"},
      at = {@At("TAIL")}
   )
   public void hookPlayerPositionLook(PlayerPositionLookS2CPacket packet, CallbackInfo ci) {
      RotationUpdateEvent event = new RotationUpdateEvent(this.field_45588.player.method_36454(), this.field_45588.player.method_36455());
      EventBus.INSTANCE.dispatch(event);
   }

   @Inject(
      method = {"onExplosion"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/world/ClientWorld;addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)V",
   shift = Shift.AFTER
)},
      cancellable = true
   )
   private void hookExplosion(ExplosionS2CPacket packet, CallbackInfo ci) {
      ExplosionEvent event = new ExplosionEvent(packet.center(), packet.playerKnockback().isPresent() ? (Vec3d)packet.playerKnockback().get() : Vec3d.ZERO);
      EventBus.INSTANCE.dispatch(event);
      if (event.isCanceled()) {
         ci.cancel();
         Vec3d newVelo = event.getPlayerVelocity();
         if (newVelo != null) {
            this.field_45588.player.method_45319(newVelo);
         }
      }

   }

   @Inject(
      method = {"onEntitySpawn"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/network/NetworkThreadUtils;forceMainThread(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/listener/PacketListener;Lnet/minecraft/util/thread/ThreadExecutor;)V",
   shift = Shift.AFTER
)}
   )
   private void hookEntitySpawn(EntitySpawnS2CPacket packet, CallbackInfo ci) {
      EntitySpawnEvent event = new EntitySpawnEvent(new Vec3d(packet.getX(), packet.getY(), packet.getZ()), packet.getEntityId(), packet.getEntityType());
      EventBus.INSTANCE.dispatch(event);
   }

   public void sendQuietPacket(Packet<?> packet) {
      ((IClientConnection)this.method_48296()).hookSendInternal(packet, (PacketCallbacks)null, true);
   }
}
