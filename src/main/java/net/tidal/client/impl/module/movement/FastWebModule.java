package net.tidal.client.impl.module.movement;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.block.Blocks;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.entity.SlowMovementEvent;
import net.tidal.eventbus.annotation.EventListener;

public class FastWebModule extends Toggleable {
   Config<Mode> modeConfig;
   Config<Float> grimRange;
   Config<Float> horizontalFactor;
   Config<Float> verticalFactor;

   public FastWebModule() {
      super("FastWeb", "Move through webs faster", GuiCategory.MOVEMENT);
      this.modeConfig = (new EnumConfig.Builder<Mode>("Mode")).setValues(FastWebModule.Mode.values()).setDescription("The mode for speeding up movement").setDefaultValue(FastWebModule.Mode.NORMAL).build();
      this.grimRange = (new NumberConfig.Builder("Range")).setMin(0.0F).setDefaultValue(1.0F).setMax(3.0F).setFormat("m").setVisible(() -> this.modeConfig.getValue() == FastWebModule.Mode.GRIM).setDescription("The grim web range").build();
      this.horizontalFactor = (new NumberConfig.Builder("H-Factor")).setMin(0.0F).setDefaultValue(1.0F).setMax(1.0F).setDescription("The horizontal move speed").build();
      this.verticalFactor = (new NumberConfig.Builder("V-Factor")).setMin(0.0F).setDefaultValue(1.0F).setMax(1.0F).setDescription("The vertical move speed").build();
   }

   @EventListener
   public void onTickPre(TickEvent.Pre event) {
      if (!this.checkNull() && this.modeConfig.getValue() == FastWebModule.Mode.GRIM) {
         Box bb = mc.player.method_5829().expand((double)(Float)this.grimRange.getValue());

         for(BlockPos pos : (Set)BlockPos.stream(bb).map(BlockPos::toImmutable).filter((p) -> mc.world.method_8320(p).method_26204() == Blocks.COBWEB).collect(Collectors.toCollection(HashSet::new))) {
            this.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, pos, Direction.DOWN));
         }

      }
   }

   @EventListener
   public void onSlowMovement(SlowMovementEvent event) {
      if (event.getBlockState().method_26204() == Blocks.COBWEB) {
         event.cancel();
         event.setMultiplier((Float)this.horizontalFactor.getValue() == 1.0F && (Float)this.verticalFactor.getValue() == 1.0F ? Vec3d.ZERO : new Vec3d((double)(Float)this.horizontalFactor.getValue(), (double)(Float)this.verticalFactor.getValue(), (double)(Float)this.horizontalFactor.getValue()));
      }
   }

   private static enum Mode {
      NORMAL,
      GRIM;

      // $FF: synthetic method
      private static Mode[] $values() {
         return new Mode[]{NORMAL, GRIM};
      }
   }
}
