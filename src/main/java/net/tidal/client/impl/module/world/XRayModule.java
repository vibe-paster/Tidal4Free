package net.tidal.client.impl.module.world;

import java.util.Collection;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.RegistryConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.event.render.RenderBlockEvent;
import net.tidal.client.impl.module.impl.RenderModule;
import net.tidal.eventbus.annotation.EventListener;

public class XRayModule extends RenderModule {
   public static XRayModule INSTANCE;
   Config<Boolean> softReload = (new BooleanConfig.Builder("SoftReload")).setDescription("Reloads without refreshing renders").setDefaultValue(false).build();
   Config<Collection<Block>> xrayBlocks;

   public XRayModule() {
      super("XRay", "See through blocks", GuiCategory.PLAYER);
      this.xrayBlocks = (new RegistryConfig.Builder("Blocks")).setRegistry(Registries.BLOCK).setValues(Blocks.EMERALD_ORE, Blocks.DIAMOND_ORE, Blocks.IRON_ORE, Blocks.GOLD_ORE, Blocks.COAL_ORE, Blocks.LAPIS_ORE, Blocks.REDSTONE_ORE, Blocks.COPPER_ORE, Blocks.DEEPSLATE_EMERALD_ORE, Blocks.DEEPSLATE_DIAMOND_ORE, Blocks.DEEPSLATE_IRON_ORE, Blocks.DEEPSLATE_GOLD_ORE, Blocks.DEEPSLATE_COAL_ORE, Blocks.DEEPSLATE_LAPIS_ORE, Blocks.DEEPSLATE_REDSTONE_ORE, Blocks.DEEPSLATE_COPPER_ORE, Blocks.TNT, Blocks.FURNACE, Blocks.NETHERITE_BLOCK, Blocks.EMERALD_BLOCK, Blocks.DIAMOND_BLOCK, Blocks.IRON_BLOCK, Blocks.GOLD_BLOCK, Blocks.COPPER_BLOCK, Blocks.BEACON, Blocks.SPAWNER, Blocks.ANCIENT_DEBRIS, Blocks.NETHER_GOLD_ORE).setDescription("Blocks whitelist for xray").build();
      INSTANCE = this;
      this.xrayBlocks.addObserver((v) -> this.reload((Boolean)this.softReload.getValue()));
   }

   public void onToggle() {
      this.reload((Boolean)this.softReload.getValue());
   }

   @EventListener
   public void onRenderBlock(RenderBlockEvent event) {
      if (this.shouldCancelBlockRender(event.getState().method_26204())) {
         event.cancel();
      }

   }

   public boolean shouldCancelBlockRender(Block block) {
      return !((Collection)this.xrayBlocks.getValue()).contains(block);
   }
}
