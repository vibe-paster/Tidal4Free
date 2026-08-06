package net.tidal.client.impl.module.combat;

import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.BlockPos;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.event.network.PlayerUpdateEvent;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.client.impl.module.combat.util.PhaseUtil;
import net.tidal.client.impl.module.impl.ObsidianPlacerModule;
import net.tidal.client.util.entity.EntityUtil;
import net.tidal.eventbus.annotation.EventListener;

public class SelfFillerModule extends ObsidianPlacerModule {
   Config<BlockMode> blockMode;
   Config<Boolean> autoDisable;
   private double prevY;

   public SelfFillerModule() {
      super("SelfFiller", new String[]{"SelfFill", "BlockLag", "Burrow"}, "Fill the players feet", GuiCategory.COMBAT);
      this.blockMode = (new EnumConfig.Builder<BlockMode>("Block")).setValues(SelfFillerModule.BlockMode.values()).setDescription("The block to use for filling").setDefaultValue(SelfFillerModule.BlockMode.OBSIDIAN).build();
      this.autoDisable = (new BooleanConfig.Builder("AutoDisable")).setDescription("Automatically disables after filling").setDefaultValue(true).build();
   }

   public void onEnable() {
      if (!this.checkNull()) {
         this.prevY = mc.player.method_23318();
      }

   }

   @EventListener
   public void onPlayerUpdate(PlayerUpdateEvent.Pre event) {
      if (!this.checkNull()) {
         double dy = Math.abs(mc.player.method_23318() - this.prevY);
         if (!(dy > (double)0.5F) && mc.player.method_24828()) {
            if (PhaseUtil.isInsideBlock(mc.player)) {
               if ((Boolean)this.autoDisable.getValue()) {
                  this.disable();
               }

            } else {
               BlockPos blockPos = EntityUtil.getRoundedBlockPos(mc.player);
               if (this.blockMode.getValue() == SelfFillerModule.BlockMode.WEB) {
                  int slot = InventoryUtil.getHotbarItem(Items.COBWEB).getSlot();
                  if (slot == -1) {
                     return;
                  }

                  this.runSingleBlockPlacement(blockPos, Blocks.COBWEB, slot);
               } else {
                  if (mc.isInSingleplayer()) {
                     this.fakePlace(blockPos, this.getCurrentObbyBlock().getDefaultState());
                     if ((Boolean)this.autoDisable.getValue()) {
                        this.disable();
                     }

                     return;
                  }

                  int slot = this.blockMode.getValue() == SelfFillerModule.BlockMode.ENDER_CHEST ? InventoryUtil.getHotbarItem(Items.ENDER_CHEST).getSlot() : InventoryUtil.getHotbarItem(Items.OBSIDIAN).getSlot();
                  if (slot == -1) {
                     this.disable();
                     return;
                  }

                  if (!mc.world.method_18026(mc.player.method_5829().offset((double)0.0F, 2.34, (double)0.0F))) {
                     this.disable();
                     return;
                  }

                  double x = mc.player.method_23317();
                  double y = mc.player.method_23318();
                  double z = mc.player.method_23321();
                  this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y + 0.42, z, true, false));
                  this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y + (double)0.75F, z, true, false));
                  this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y + 1.01, z, true, false));
                  this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y + 1.16, z, true, false));
                  mc.player.method_5814(x, y + 1.16, z);
                  if (this.blockMode.getValue() == SelfFillerModule.BlockMode.ENDER_CHEST) {
                     this.runSingleBlockPlacement(blockPos, Blocks.ENDER_CHEST, slot);
                  } else {
                     this.runSingleBlockPlacement(blockPos, Blocks.OBSIDIAN, slot);
                  }

                  mc.player.method_5814(x, y, z);
                  this.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y + 2.34, z, false, false));
               }

               if ((Boolean)this.autoDisable.getValue()) {
                  this.disable();
               }

            }
         } else {
            this.disable();
         }
      }
   }

   public static enum BlockMode {
      OBSIDIAN,
      ENDER_CHEST,
      WEB;

      // $FF: synthetic method
      private static BlockMode[] $values() {
         return new BlockMode[]{OBSIDIAN, ENDER_CHEST, WEB};
      }
   }
}
