package net.tidal.client.util.world;

import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;

public final class ChunkUtil {
   public static boolean isLoaded(BlockPos pos) {
      int x = ChunkSectionPos.getSectionCoord(pos.method_10263());
      int z = ChunkSectionPos.getSectionCoord(pos.method_10260());
      return MinecraftClient.getInstance().world.getChunkManager().method_12123(x, z);
   }

   @Generated
   private ChunkUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
