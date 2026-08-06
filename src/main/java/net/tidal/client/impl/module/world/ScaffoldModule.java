package net.tidal.client.impl.module.world;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction.Type;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.config.RegistryConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.network.PlayerUpdateEvent;
import net.tidal.client.impl.interact.InteractDirection;
import net.tidal.client.impl.module.impl.PlacerModule;
import net.tidal.client.util.input.InputUtil;
import net.tidal.eventbus.annotation.EventListener;

public class ScaffoldModule extends PlacerModule {
   Config<Float> placeRange = (new NumberConfig.Builder("Range")).setMin(1.0F).setMax(6.0F).setDefaultValue(4.0F).setFormat("m").setDescription("Range to place blocks").build();
   Config<Boolean> keepYConfig = (new BooleanConfig.Builder("KeepY")).setDescription("Maintains the player's y height").setDefaultValue(false).build();
   Config<Collection<Block>> blockList;
   private int groundPosY;
   private BlockPos lastPlacement;
   private Block currentScaffoldBlock;

   public ScaffoldModule() {
      super("Scaffold", new String[]{"BlockFly"}, "Places blocks under the player", GuiCategory.PLAYER);
      this.blockList = (new RegistryConfig.Builder("Blocks")).setRegistry(Registries.BLOCK).setValues(Blocks.OBSIDIAN, Blocks.DIRT).setDescription("The blocks to use for scaffolding").build();
      this.groundPosY = Integer.MIN_VALUE;
   }

   public void onDisable() {
      this.groundPosY = Integer.MIN_VALUE;
      this.lastPlacement = null;
   }

   @EventListener
   public void onPlayerUpdate(PlayerUpdateEvent.Pre event) {
      if (!this.checkNull()) {
         int slot = this.findValidBlockSlot();
         if (slot != -1) {
            int posY = (int)Math.round(mc.player.method_23318());
            if ((Boolean)this.keepYConfig.getValue() && InputUtil.isInputtingMovement()) {
               if (mc.player.method_24828() || this.groundPosY < mc.world.method_31607()) {
                  this.groundPosY = posY;
               }

               posY = this.groundPosY;
            }

            BlockPos pos = new BlockPos(mc.player.method_31477(), posY, mc.player.method_31479());
            this.createPlacementsFromPositions(this.currentScaffoldBlock, this.getScaffoldPlacements(pos.down()), (double)4.0F);
            if (!this.placements.isEmpty() && Managers.INTERACT.startPlacement(slot)) {
               for(BlockPos blockPos : this.placements) {
                  this.placeBlock(blockPos, this.currentScaffoldBlock, true, false);
                  this.lastPlacement = blockPos;
               }

               Managers.INTERACT.endPlacement();
            }
         }
      }
   }

   private int findValidBlockSlot() {
      for(int i = 0; i < PlayerInventory.getHotbarSize(); ++i) {
         ItemStack stack = mc.player.method_31548().method_5438(i);
         Item var4 = stack.getItem();
         if (var4 instanceof BlockItem blockItem) {
            if (this.isValidBlock(blockItem.getBlock())) {
               this.currentScaffoldBlock = blockItem.getBlock();
               return i;
            }
         }
      }

      return -1;
   }

   private boolean isValidBlock(Block block) {
      return !block.getDefaultState().method_45474();
   }

   private List<BlockPos> getScaffoldPlacements(BlockPos playerPos) {
      List<BlockPos> placements = new ArrayList();
      placements.add(playerPos);
      if (this.lastPlacement != null && !AirPlaceModule.INSTANCE.isEnabled()) {
         int x0 = this.lastPlacement.method_10263();
         int y0 = this.lastPlacement.method_10264();
         int z0 = this.lastPlacement.method_10260();
         int x1 = playerPos.method_10263();
         int y1 = playerPos.method_10264();
         int z1 = playerPos.method_10260();
         int dx = x1 - x0;
         int dy = y1 - y0;
         int dz = z1 - z0;
         int sx = Integer.compare(dx, 0);
         int sy = Integer.compare(dy, 0);
         int sz = Integer.compare(dz, 0);
         dx = Math.abs(dx);
         dy = Math.abs(dy);
         dz = Math.abs(dz);
         int ax = dx << 1;
         int ay = dy << 1;
         int az = dz << 1;
         int steps = 0;
         if (dx >= dy && dx >= dz) {
            int yd = ay - dx;

            for(int zd = az - dx; this.ensurePlaceableWithSupport(new BlockPos(x0, y0, z0), placements); zd += az) {
               ++steps;
               if (steps > 8 || x0 == x1 && y0 == y1 && z0 == z1) {
                  break;
               }

               if (yd >= 0) {
                  y0 += sy;
                  yd -= ax;
               }

               if (zd >= 0) {
                  z0 += sz;
                  zd -= ax;
               }

               x0 += sx;
               yd += ay;
            }
         } else if (dy >= dx && dy >= dz) {
            int xd = ax - dy;

            for(int zd = az - dy; this.ensurePlaceableWithSupport(new BlockPos(x0, y0, z0), placements); zd += az) {
               ++steps;
               if (steps > 8 || x0 == x1 && y0 == y1 && z0 == z1) {
                  break;
               }

               if (xd >= 0) {
                  x0 += sx;
                  xd -= ay;
               }

               if (zd >= 0) {
                  z0 += sz;
                  zd -= ay;
               }

               y0 += sy;
               xd += ax;
            }
         } else {
            int xd = ax - dz;

            for(int yd = ay - dz; this.ensurePlaceableWithSupport(new BlockPos(x0, y0, z0), placements); yd += ay) {
               ++steps;
               if (steps > 8 || x0 == x1 && y0 == y1 && z0 == z1) {
                  break;
               }

               if (xd >= 0) {
                  x0 += sx;
                  xd -= az;
               }

               if (yd >= 0) {
                  y0 += sy;
                  yd -= az;
               }

               z0 += sz;
               xd += ax;
            }
         }

         return placements;
      } else {
         return placements;
      }
   }

   private boolean ensurePlaceableWithSupport(BlockPos pos, List<BlockPos> out) {
      if (!mc.world.method_8320(pos).method_45474()) {
         return false;
      } else {
         Direction face = InteractDirection.getInteractDirection(pos);
         if (face != null) {
            return false;
         } else {
            BlockPos support = this.getSupportingBlock(pos);
            if (support != null) {
               double dist = mc.player.method_5707(support.toCenterPos());
               if (!out.contains(support) && dist <= (double)((Float)this.placeRange.getValue() * (Float)this.placeRange.getValue())) {
                  out.add(support);
               }
            } else {
               BlockPos down = pos.down();

               for(int depth = 0; depth++ < 3 && mc.world.method_8320(down).method_45474(); down = down.down()) {
                  double dist = mc.player.method_5707(down.toCenterPos());
                  if (!out.contains(down) && dist <= (double)((Float)this.placeRange.getValue() * (Float)this.placeRange.getValue())) {
                     out.add(down);
                  }
               }
            }

            double dist = mc.player.method_5707(pos.toCenterPos());
            if (!out.contains(pos) && dist <= (double)((Float)this.placeRange.getValue() * (Float)this.placeRange.getValue())) {
               out.add(pos);
            }

            return true;
         }
      }
   }

   private BlockPos getSupportingBlock(BlockPos pos) {
      for(Direction dir : Type.HORIZONTAL) {
         BlockPos blockPos = pos.offset(dir);
         if (InteractDirection.getInteractDirection(blockPos) != null) {
            return blockPos;
         }
      }

      return null;
   }
}
