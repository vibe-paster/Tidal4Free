package net.tidal.client.mixin.network;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketCallbacks;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BundleS2CPacket;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.impl.imixin.IClientConnection;
import net.tidal.eventbus.EventBus;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientConnection.class})
public abstract class MixinClientConnection implements IClientConnection {
   @Shadow
   private volatile @Nullable PacketListener field_11652;
   @Shadow
   private Channel field_11651;
   @Shadow
   private int field_11658;

   @Shadow
   private static <T extends PacketListener> void method_10759(Packet<T> packet, PacketListener listener) {
   }

   @Invoker("sendInternal")
   public abstract void hookSendInternal(Packet<?> var1, @Nullable PacketCallbacks var2, boolean var3);

   @Inject(
      method = {"sendImmediately"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void hookSendImmediately(Packet<?> packet, PacketCallbacks callbacks, boolean flush, CallbackInfo ci) {
      PacketEvent.Outbound packetOutboundEvent = new PacketEvent.Outbound(packet);
      EventBus.INSTANCE.dispatch(packetOutboundEvent);
      if (packetOutboundEvent.isCanceled()) {
         ci.cancel();
      }

   }

   @Inject(
      method = {"sendImmediately"},
      at = {@At("TAIL")}
   )
   private void hookSendImmediately$1(Packet<?> packet, PacketCallbacks callbacks, boolean flush, CallbackInfo ci) {
      PacketEvent.OutboundPost packetOutboundEvent = new PacketEvent.OutboundPost(packet);
      EventBus.INSTANCE.dispatch(packetOutboundEvent);
   }

   @Inject(
      method = {"channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/packet/Packet;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void hookChannelRead0(ChannelHandlerContext channelHandlerContext, Packet<?> packet, CallbackInfo ci) {
      if (this.field_11651.isOpen()) {
         PacketListener ownedPacketListener = this.field_11652;
         if (packet != null && ownedPacketListener != null && ownedPacketListener.accepts(packet)) {
            if (packet instanceof BundleS2CPacket) {
               BundleS2CPacket bundlePacket = (BundleS2CPacket)packet;
               List<Packet<? super ClientPlayPacketListener>> filtered = new LinkedList();

               for(Packet<? super ClientPlayPacketListener> packet1 : bundlePacket.method_48324()) {
                  PacketEvent.Inbound packetInboundEvent = new PacketEvent.Inbound(this.field_11652, packet1, true);
                  EventBus.INSTANCE.dispatch(packetInboundEvent);
                  if (!packetInboundEvent.isCanceled()) {
                     filtered.add(packet1);
                  }
               }

               ci.cancel();

               try {
                  if (!filtered.isEmpty()) {
                     method_10759(new BundleS2CPacket(filtered), this.field_11652);
                     ++this.field_11658;
                  }
               } catch (Exception var10) {
               }

            } else {
               PacketEvent.Inbound packetInboundEvent = new PacketEvent.Inbound(this.field_11652, packet, false);
               EventBus.INSTANCE.dispatch(packetInboundEvent);
               if (packetInboundEvent.isCanceled()) {
                  ci.cancel();
               }

            }
         }
      }
   }

   @Inject(
      method = {"channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/packet/Packet;)V"},
      at = {@At("TAIL")}
   )
   public void hookChannelRead0Post(ChannelHandlerContext channelHandlerContext, Packet<?> packet, CallbackInfo ci) {
      PacketEvent.InboundPost packetInboundEvent = new PacketEvent.InboundPost(packet);
      EventBus.INSTANCE.dispatch(packetInboundEvent);
   }
}
