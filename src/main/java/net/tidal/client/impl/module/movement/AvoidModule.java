package net.tidal.client.impl.module.movement;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShapes;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.entity.ClimbEvent;
import net.tidal.client.impl.event.world.BlockCollisionEvent;
import net.tidal.client.util.entity.EntityUtil;
import net.tidal.client.util.world.ChunkUtil;
import net.tidal.eventbus.annotation.EventListener;

public class AvoidModule extends Toggleable {
   Config<Boolean> antiVoid = (new BooleanConfig.Builder("Void")).setDescription("Prevents falling into the void").setDefaultValue(false).build();
   Config<Boolean> avoidFire = (new BooleanConfig.Builder("Fire")).setDescription("Avoids colliding with fire").setDefaultValue(false).build();
   Config<Boolean> avoidCacti = (new BooleanConfig.Builder("Cactus")).setDescription("Avoids colliding with cactus blocks").setDefaultValue(false).build();
   Config<Boolean> avoidBerryBush = (new BooleanConfig.Builder("BerryBush")).setDescription("Avoids colliding with berry bush blocks").setDefaultValue(false).build();
   Config<Boolean> avoidLadders = (new BooleanConfig.Builder("Ladders")).setDescription("Avoids climbing ladders").setDefaultValue(false).build();
   Config<Boolean> avoidVines = (new BooleanConfig.Builder("Vines")).setDescription("Avoids climbing vines").setDefaultValue(false).build();
   Config<Boolean> avoidScaffolding = (new BooleanConfig.Builder("Scaffolding")).setDescription("Avoids climbing scaffolding").setDefaultValue(false).build();
   Config<Boolean> avoidUnloaded = (new BooleanConfig.Builder("Unloaded")).setDescription("Avoids colliding with unloaded chunks").setDefaultValue(false).build();

   public AvoidModule() {
      super("Avoid", "Prevents collisions with harmful blocks", GuiCategory.MOVEMENT);
   }

   @EventListener
   public void onBlockCollide(BlockCollisionEvent event) {
      if (!mc.player.method_7325()) {
         BlockState state = event.getState();
         if (state.method_27852(Blocks.CACTUS) && (Boolean)this.avoidCacti.getValue() || state.method_27852(Blocks.SWEET_BERRY_BUSH) && (Boolean)this.avoidBerryBush.getValue() || !ChunkUtil.isLoaded(event.getBlockPos()) && (Boolean)this.avoidUnloaded.getValue() || (state.method_27852(Blocks.FIRE) || state.method_27852(Blocks.SOUL_FIRE)) && mc.player.method_23318() == (double)event.getBlockPos().method_10264() && (Boolean)this.avoidFire.getValue()) {
            event.cancel();
            event.setCollisionShape(VoxelShapes.fullCube());
         }

         if ((Boolean)this.antiVoid.getValue()) {
            BlockPos belowPos = EntityUtil.getRoundedBlockPos(mc.player).down();
            if (!event.getBlockPos().equals(belowPos)) {
               return;
            }

            if (belowPos.method_10264() < mc.world.method_31607()) {
               event.cancel();
               event.setCollisionShape(VoxelShapes.fullCube());
            }
         }

      }
   }

   @EventListener
   public void onClimb(ClimbEvent event) {
      if (event.getBlock() == Blocks.LADDER && (Boolean)this.avoidLadders.getValue() || event.getBlock() == Blocks.VINE && (Boolean)this.avoidVines.getValue() || event.getBlock() == Blocks.SCAFFOLDING && (Boolean)this.avoidScaffolding.getValue()) {
         event.cancel();
      }

   }
}
