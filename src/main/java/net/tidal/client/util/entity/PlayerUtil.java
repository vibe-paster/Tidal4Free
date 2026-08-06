package net.tidal.client.util.entity;

import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public final class PlayerUtil {
   public static boolean isInSurvival(PlayerEntity player) {
      return !player.isCreative() && !player.method_7325();
   }

   public static boolean isEatingOrAttemptingToEat(PlayerEntity player) {
      if (player.method_6115()) {
         return true;
      } else {
         return MinecraftClient.getInstance().options.useKey.isPressed() && (isFood(player.method_6047()) || isFood(player.method_6079()));
      }
   }

   private static boolean isFood(ItemStack stack) {
      return !stack.isEmpty() && stack.method_57353().contains(DataComponentTypes.FOOD);
   }

   @Generated
   private PlayerUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
