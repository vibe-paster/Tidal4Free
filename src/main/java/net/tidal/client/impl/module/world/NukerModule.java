package net.tidal.client.impl.module.world;

import java.util.Collection;
import lombok.Generated;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.config.RegistryConfig;
import net.tidal.client.api.math.NanoTimer;
import net.tidal.client.api.math.Timer;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.block.AsyncBlockScanner;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.module.combat.AutoMineModule;
import net.tidal.client.impl.module.world.nuker.NukeCalcManager;
import net.tidal.client.impl.module.world.nuker.NukeScanner;
import net.tidal.eventbus.annotation.EventListener;

public class NukerModule extends Toggleable {
   public static NukerModule INSTANCE;
   Config<NukeMode> mode;
   Config<ScanMode> scanMode;
   Config<Collection<Block>> blocks;
   Config<Integer> delay;
   Config<Float> range;
   private final NukeCalcManager calculation;
   private final Timer timer;

   public NukerModule() {
      super("Nuker", "Clears nearby blocks", GuiCategory.PLAYER);
      this.mode = (new EnumConfig.Builder<NukeMode>("Mode")).setValues(NukerModule.NukeMode.values()).setDefaultValue(NukerModule.NukeMode.BLOCKS).setDescription("Nuking mode").build();
      this.scanMode = (new EnumConfig.Builder<ScanMode>("Scan")).setValues(NukerModule.ScanMode.values()).setDefaultValue(NukerModule.ScanMode.SPHERE).setDescription("Scanning mode").build();
      this.blocks = (new RegistryConfig.Builder("Blocks")).setValues().setRegistry(Registries.BLOCK).setDescription("What blocks to nuke").build();
      this.delay = (new NumberConfig.Builder("Delay")).setMin(0).setDefaultValue(250).setMax(1000).setDescription("The delay between each nuking scan").build();
      this.range = (new NumberConfig.Builder("Range")).setMin(0.0F).setDefaultValue(4.0F).setMax(6.0F).setFormat("m").setDescription("The range to nuke blocks").build();
      this.calculation = new NukeCalcManager(new NukeScanner(this));
      this.timer = new NanoTimer();
      INSTANCE = this;
   }

   @EventListener
   public void onTick(TickEvent.Post event) {
      if (!this.checkNull()) {
         if (this.timer.hasPassed((Number)this.delay.getValue())) {
            this.calculation.runCalc(this.scanMode.getValue());
            this.timer.reset();
         } else {
            Collection<BlockPos> result = (Collection)this.calculation.getResults();
            if (result != null && !result.isEmpty()) {
               AutoMineModule autoMine = AutoMineModule.INSTANCE;
               SpeedMineModule speedMine = SpeedMineModule.INSTANCE;
               autoMine.onEnable();
               if (AutoMineModule.speedMine.hasFreeMine() && ((Boolean)speedMine.getDoubleMine().getValue() || speedMine.getMainMiningBlock() == null || speedMine.getMainMiningBlock().isDoneMining())) {
                  for(BlockPos pos : result) {
                     if (autoMine.canStartMining(pos)) {
                        autoMine.startAutoMine(pos);
                        break;
                     }
                  }

                  this.calculation.getScanner().getResult().clear();
               }
            }
         }
      }
   }

   public float getRange() {
      return (Float)this.range.getValue();
   }

   public boolean isValid(BlockPos pos, BlockState state) {
      SpeedMineModule speedMine = SpeedMineModule.INSTANCE;
      if (speedMine.isMining(pos)) {
         return false;
      } else if (this.mode.getValue() == NukerModule.NukeMode.SHULKERS) {
         BlockEntity entity = this.calculation.getScanner().method_8321(pos);
         return entity instanceof ShulkerBoxBlockEntity;
      } else {
         return ((Collection)this.blocks.getValue()).contains(state.method_26204());
      }
   }

   @Generated
   public Config<NukeMode> getMode() {
      return this.mode;
   }

   @Generated
   public Config<ScanMode> getScanMode() {
      return this.scanMode;
   }

   @Generated
   public Config<Collection<Block>> getBlocks() {
      return this.blocks;
   }

   @Generated
   public Config<Integer> getDelay() {
      return this.delay;
   }

   @Generated
   public NukeCalcManager getCalculation() {
      return this.calculation;
   }

   @Generated
   public Timer getTimer() {
      return this.timer;
   }

   // $FF: synthetic method
   static MinecraftClient access$000() {
      return mc;
   }

   // $FF: synthetic method
   static MinecraftClient access$100() {
      return mc;
   }

   public static enum ScanMode permits null, null {
      SPHERE {
         public void scan(AsyncBlockScanner scanner, ClientWorld world) {
            scanner.createSphere(world, NukerModule.access$000().player.method_24515());
         }
      },
      CUBE {
         public void scan(AsyncBlockScanner scanner, ClientWorld world) {
            scanner.createCube(world, NukerModule.access$100().player.method_24515());
         }
      };

      public abstract void scan(AsyncBlockScanner var1, ClientWorld var2);

      // $FF: synthetic method
      private static ScanMode[] $values() {
         return new ScanMode[]{SPHERE, CUBE};
      }
   }

   private static enum NukeMode {
      BLOCKS,
      SHULKERS;

      // $FF: synthetic method
      private static NukeMode[] $values() {
         return new NukeMode[]{BLOCKS, SHULKERS};
      }
   }
}
