package net.tidal.client.impl.mining;

import lombok.Generated;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.tidal.client.util.item.EnchantUtil;

public final class MiningUtil {
   public static boolean isUnbreakable(BlockState state) {
      return state.method_26204().method_36555() == -1.0F;
   }

   public static boolean isEmpty(BlockState state) {
      return state.method_26215() || !state.method_26227().isEmpty();
   }

   public static boolean canMineBlock(BlockState state) {
      return !isUnbreakable(state) && !isEmpty(state);
   }

   public static boolean canHarvest(ItemStack miningStack, BlockState state) {
      return !state.method_29291() || miningStack.isSuitableFor(state);
   }

   public static float getBlockBreakingSpeed(PlayerEntity player, ItemStack miningStack, BlockState block) {
      float f = miningStack.getMiningSpeedMultiplier(block);
      if (f > 1.0F) {
         int lvl = EnchantUtil.getLevel(Enchantments.EFFICIENCY, miningStack);
         f += (float)lvl * (float)lvl;
      }

      if (StatusEffectUtil.hasHaste(player)) {
         f *= 1.0F + (float)(StatusEffectUtil.getHasteAmplifier(player) + 1) * 0.2F;
      }

      if (player.method_6059(StatusEffects.MINING_FATIGUE)) {
         float var10000;
         switch (player.method_6112(StatusEffects.MINING_FATIGUE).getAmplifier()) {
            case 0 -> var10000 = 0.3F;
            case 1 -> var10000 = 0.09F;
            case 2 -> var10000 = 0.0027F;
            default -> var10000 = 8.1E-4F;
         }

         float g = var10000;
         f *= g;
      }

      f *= (float)player.method_45325(EntityAttributes.BLOCK_BREAK_SPEED);
      if (!player.method_24828()) {
         f /= 5.0F;
      }

      return f;
   }

   @Generated
   private MiningUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
