package net.tidal.client.impl.module.world;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.imixin.IClientPlayerInteractionManager;
import net.tidal.client.impl.inventory.ItemSlot;
import net.tidal.client.util.entity.PlayerUtil;
import net.tidal.client.util.item.EnchantUtil;
import net.tidal.client.util.item.ItemUtil;
import net.tidal.eventbus.annotation.EventListener;

public class AutoToolModule extends Toggleable {
   public static AutoToolModule INSTANCE;
   Config<Boolean> swapBack = (new BooleanConfig.Builder("SwapBack")).setDescription("Swaps back to your previously held item").setDefaultValue(false).build();
   private int prevSlot = -1;

   public AutoToolModule() {
      super("AutoTool", "Automatically switches to a tool before mining", GuiCategory.PLAYER);
      INSTANCE = this;
   }

   @EventListener
   public void onTickPre(TickEvent.Pre event) {
      if (!this.checkNull() && mc.interactionManager != null && PlayerUtil.isInSurvival(mc.player)) {
         if (mc.interactionManager.isBreakingBlock()) {
            ItemSlot blockSlot = this.getBestTool(((IClientPlayerInteractionManager)mc.interactionManager).getCurrentBreakingPos());
            int holding = mc.player.method_31548().selectedSlot;
            if (blockSlot != null && blockSlot.getSlot() != holding) {
               this.prevSlot = holding;
               mc.player.method_31548().setSelectedSlot(blockSlot.getSlot());
            }
         } else if ((Boolean)this.swapBack.getValue() && this.prevSlot != -1) {
            mc.player.method_31548().setSelectedSlot(this.prevSlot);
            this.prevSlot = -1;
         }

      }
   }

   public ItemSlot getBestTool(BlockPos breakingPos) {
      BlockState state = mc.world.method_8320(breakingPos);
      if (state.method_27852(Blocks.COBWEB)) {
         for(int i = 0; i < 9; ++i) {
            ItemStack stack = mc.player.method_31548().method_5438(i);
            if (!stack.isEmpty() && ItemUtil.isSword(stack.getItem())) {
               return new ItemSlot(i, stack);
            }
         }
      }

      int slot = -1;
      ItemStack toolStack = null;
      float bestTool = 0.0F;

      for(int i = 0; i < 9; ++i) {
         ItemStack stack = mc.player.method_31548().method_5438(i);
         if (!stack.isEmpty() && ItemUtil.isTool(stack.getItem())) {
            float speed = stack.getMiningSpeedMultiplier(state);
            int efficiency = EnchantUtil.getLevel(Enchantments.EFFICIENCY, stack);
            if (efficiency > 0) {
               speed += (float)(efficiency * efficiency) + 1.0F;
            }

            if (speed > bestTool) {
               bestTool = speed;
               toolStack = stack.copy();
               slot = i;
            }
         }
      }

      if (slot != -1 && toolStack != null) {
         return new ItemSlot(slot, toolStack);
      } else {
         return null;
      }
   }
}
