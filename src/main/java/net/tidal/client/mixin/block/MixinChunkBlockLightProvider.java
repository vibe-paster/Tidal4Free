package net.tidal.client.mixin.block;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.block.BlockState;
import net.minecraft.world.chunk.light.ChunkBlockLightProvider;
import net.tidal.client.impl.event.render.LuminanceEvent;
import net.tidal.eventbus.EventBus;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({ChunkBlockLightProvider.class})
public abstract class MixinChunkBlockLightProvider {
   @WrapMethod(
      method = {"getLightSourceLuminance"}
   )
   private int getLightSourceLuminanceHook(long blockPos, BlockState blockState, Operation<Integer> original) {
      LuminanceEvent event = new LuminanceEvent();
      EventBus.INSTANCE.dispatch(event);
      return event.isCanceled() ? event.getLuminance() : (Integer)original.call(new Object[]{blockPos, blockState});
   }
}
