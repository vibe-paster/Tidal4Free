package net.tidal.client.impl.module.impl;

import lombok.Generated;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.inventory.InventoryUtil;

public class ObsidianPlacerModule extends PlacerModule {
   private Block currentObbyBlock;

   public ObsidianPlacerModule(String name, String description, GuiCategory category) {
      super(name, description, category);
      this.currentObbyBlock = Blocks.OBSIDIAN;
   }

   public ObsidianPlacerModule(String name, String[] nameAliases, String description, GuiCategory category) {
      super(name, nameAliases, description, category);
      this.currentObbyBlock = Blocks.OBSIDIAN;
   }

   protected void placeObby(BlockPos placePos) {
      this.placeBlock(placePos, this.currentObbyBlock);
   }

   protected boolean runSingleObbyPlacement(BlockPos placePos) {
      int obbySlot = this.findBestObbySlot();
      return this.runSingleBlockPlacement(placePos, this.currentObbyBlock, obbySlot);
   }

   protected boolean requestStagedObbyPlacement(BlockPos placePos) {
      int obbySlot = this.findBestObbySlot();
      return this.requestStagedBlockPlacement(placePos, this.currentObbyBlock, obbySlot);
   }

   protected boolean runSingleObbyPlacementDirect(BlockPos placePos) {
      int obbySlot = this.findBestObbySlot();
      return this.runSingleBlockPlacementDirect(placePos, this.currentObbyBlock, obbySlot);
   }

   protected boolean runSingleObbyPlacementOffhandDirect(BlockPos placePos) {
      int obbySlot = this.findBestObbySlot();
      return this.runSingleBlockPlacementOffhandDirect(placePos, this.currentObbyBlock, obbySlot);
   }

   protected int findBestObbySlot() {
      int slot = InventoryUtil.getHotbarItem(Items.OBSIDIAN).getSlot();
      if (slot == -1) {
         this.currentObbyBlock = Blocks.ENDER_CHEST;
         return InventoryUtil.getHotbarItem(Items.ENDER_CHEST).getSlot();
      } else {
         this.currentObbyBlock = Blocks.OBSIDIAN;
         return slot;
      }
   }

   @Generated
   public Block getCurrentObbyBlock() {
      return this.currentObbyBlock;
   }
}
