package net.tidal.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.world.ClientWorld;
import net.tidal.client.Tidal;
import net.tidal.client.impl.event.LoadingEvent;
import net.tidal.client.impl.event.OpenScreenEvent;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.WorldEvent;
import net.tidal.client.impl.imixin.IMinecraftClient;
import net.tidal.eventbus.EventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({MinecraftClient.class})
public abstract class MixinMinecraftClient implements IMinecraftClient {
   @Unique
   private long startTime;

   @Accessor("itemUseCooldown")
   public abstract int getItemUseCooldown();

   @Accessor("itemUseCooldown")
   public abstract void setItemUseCooldown(int var1);

   @Invoker("doItemUse")
   public abstract void hookDoItemUse();

   @Inject(
      method = {"onInitFinished"},
      at = {@At("RETURN")}
   )
   private void hookOnInitFinished(MinecraftClient.LoadingContext loadingContext, CallbackInfoReturnable<Runnable> cir) {
      Tidal.postInit();
      LoadingEvent.Finished finished = new LoadingEvent.Finished();
      EventBus.INSTANCE.dispatch(finished);
   }

   @Inject(
      method = {"joinWorld"},
      at = {@At("TAIL")}
   )
   private void hookJoinWorld(ClientWorld world, DownloadingTerrainScreen.WorldEntryReason worldEntryReason, CallbackInfo ci) {
      WorldEvent.Join worldEvent = new WorldEvent.Join();
      EventBus.INSTANCE.dispatch(worldEvent);
   }

   @Inject(
      method = {"disconnect(Lnet/minecraft/client/gui/screen/Screen;Z)V"},
      at = {@At("TAIL")}
   )
   private void hookDisconnect(Screen disconnectionScreen, boolean transferring, CallbackInfo ci) {
      WorldEvent.Disconnect worldEvent = new WorldEvent.Disconnect();
      EventBus.INSTANCE.dispatch(worldEvent);
   }

   @Inject(
      method = {"tick"},
      at = {@At("HEAD")}
   )
   private void hookTickPre(CallbackInfo ci) {
      TickEvent.Pre tickEvent = new TickEvent.Pre();
      EventBus.INSTANCE.dispatch(tickEvent);
   }

   @Inject(
      method = {"tick"},
      at = {@At("TAIL")}
   )
   private void hookTickPost(CallbackInfo ci) {
      TickEvent.Post tickEvent = new TickEvent.Post();
      EventBus.INSTANCE.dispatch(tickEvent);
   }

   @Inject(
      method = {"setScreen"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void hookSetScreen(Screen screen, CallbackInfo ci) {
      OpenScreenEvent screenOpenEvent = new OpenScreenEvent(screen);
      EventBus.INSTANCE.dispatch(screenOpenEvent);
      if (screenOpenEvent.isCanceled()) {
         ci.cancel();
      }

   }

   @Inject(
      method = {"render"},
      at = {@At("HEAD")}
   )
   public void hookRender(boolean tick, CallbackInfo ci) {
      this.startTime = System.nanoTime();
   }
}
