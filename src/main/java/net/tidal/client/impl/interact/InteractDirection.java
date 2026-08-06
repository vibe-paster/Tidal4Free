package net.tidal.client.impl.interact;

import lombok.Generated;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.tidal.client.impl.module.client.InteractionsModule;

public final class InteractDirection {
   private static final InteractionsModule interactConfig;

   public static Direction getInteractDirection(BlockPos blockPos) {
      return getInteractDirection(blockPos, (Boolean)interactConfig.getStrictDirection().getValue());
   }

   public static Direction getInteractDirection(BlockPos blockPos, boolean strictDir) {
      Direction interactDirection = null;

      for(Direction direction : Direction.values()) {
         Direction opposite = direction.getOpposite();
         if (!strictDir || !isDirectionHidden(blockPos, opposite)) {
            BlockState state = MinecraftClient.getInstance().world.method_8320(blockPos.offset(direction));
            if (!state.method_26215() && state.method_26227().isEmpty() && !state.method_27852(Blocks.ANVIL) && !state.method_27852(Blocks.CHIPPED_ANVIL) && !state.method_27852(Blocks.DAMAGED_ANVIL)) {
               interactDirection = opposite;
               break;
            }
         }
      }

      return interactDirection;
   }

   public static boolean isDirectionHidden(BlockPos blockPos, Direction direction) {
      PlayerEntity player = MinecraftClient.getInstance().player;
      double x = player.method_23317();
      double y = player.method_23320();
      double z = player.method_23321();
      Box blockBox = new Box(blockPos);
      if (blockBox.contains(x, y, z)) {
         return false;
      } else {
         boolean var10000;
         switch (direction) {
            case NORTH -> var10000 = z > blockBox.minZ;
            case SOUTH -> var10000 = z < blockBox.maxZ;
            case EAST -> var10000 = x < blockBox.maxX;
            case WEST -> var10000 = x > blockBox.minX;
            case DOWN -> var10000 = y > blockBox.minY;
            case UP -> var10000 = false;
            default -> throw new MatchException((String)null, (Throwable)null);
         }

         return var10000;
      }
   }

   @Generated
   private InteractDirection() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   static {
      interactConfig = InteractionsModule.INSTANCE;
   }
}
