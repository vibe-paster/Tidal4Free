package net.tidal.client.impl.module.render;

import java.awt.Color;
import net.minecraft.block.Blocks;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.ColorConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.render.RenderWorldEvent;
import net.tidal.client.impl.module.combat.util.PhaseUtil;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.eventbus.annotation.EventListener;

public class PhaseESPModule extends Toggleable {
   public static PhaseESPModule INSTANCE;
   Config<Color> safeColor = (new ColorConfig.Builder("Safe")).setGlobalColor().setTransparency(true).setDefaultValue(new Color(255, 255, 255, 115)).setDescription("Color for spots that are permanently safe (bedrock here and below)").build();
   Config<Color> semiSafeColor = (new ColorConfig.Builder("SemiSafe")).setGlobalColor().setTransparency(true).setDefaultValue(new Color(255, 255, 255, 115)).setDescription("Color for spots that are blast-resistant but not permanent (not bedrock)").build();
   Config<Color> unsafeColor = (new ColorConfig.Builder("Unsafe")).setGlobalColor().setTransparency(true).setDefaultValue(new Color(255, 255, 255, 115)).setDescription("Color for spots that don't meet the safety bar at all").build();
   Config<Boolean> outlineConfig = (new BooleanConfig.Builder("Outline")).setDescription("Draws an outline around each highlighted block").setDefaultValue(true).build();

   public PhaseESPModule() {
      super("PhaseESP", "Highlights how safe the block at your feet would be to phase into", GuiCategory.RENDER);
      INSTANCE = this;
   }

   @EventListener
   public void onRenderWorld(RenderWorldEvent.Post event) {
      if (!this.checkNull() && !PhaseUtil.isInsideBlock(mc.player) && !mc.player.method_20232()) {
         Box scanBox = mc.player.method_5829().withMaxY(mc.player.method_5829().minY).expand(0.01, (double)0.0F, 0.01);

         for(BlockPos pos : BlockPos.stream(scanBox).map(BlockPos::toImmutable).toList()) {
            if (this.isCandidate(pos)) {
               this.render(event.getMatrixStack(), pos, this.getColorConfig(this.getSafety(pos)));
            }
         }

      }
   }

   private void render(MatrixStack matrixStack, BlockPos pos, Config<Color> colorConfig) {
      Color color = colorConfig.getValue();
      Box box = new Box(pos);
      Managers.RENDER.renderBox(matrixStack, box, ColorUtil.withTransparency(color.getRGB(), (float)color.getAlpha() / 255.0F));
      if ((Boolean)this.outlineConfig.getValue()) {
         Managers.RENDER.renderBoundingBox(matrixStack, box, ColorUtil.withTransparency(color.getRGB(), 1.0F));
      }

   }

   private Config<Color> getColorConfig(BlockSafety safety) {
      Config var10000;
      switch (safety.ordinal()) {
         case 0 -> var10000 = this.safeColor;
         case 1 -> var10000 = this.semiSafeColor;
         case 2 -> var10000 = this.unsafeColor;
         default -> throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   private boolean isCandidate(BlockPos pos) {
      return mc.world.method_8320(pos).method_26204().getBlastResistance() >= 600.0F && !mc.world.method_8320(pos).method_45474();
   }

   private BlockSafety getSafety(BlockPos pos) {
      BlockPos below = pos.down();
      boolean thisResistant = mc.world.method_8320(pos).method_26204().getBlastResistance() >= 600.0F;
      boolean belowResistant = mc.world.method_8320(below).method_26204().getBlastResistance() >= 600.0F;
      if (thisResistant && belowResistant) {
         boolean thisBedrock = mc.world.method_8320(pos).method_27852(Blocks.BEDROCK);
         boolean belowBedrock = mc.world.method_8320(below).method_27852(Blocks.BEDROCK);
         return thisBedrock && belowBedrock ? PhaseESPModule.BlockSafety.SAFE : PhaseESPModule.BlockSafety.SEMI_SAFE;
      } else {
         return PhaseESPModule.BlockSafety.UNSAFE;
      }
   }

   private static enum BlockSafety {
      SAFE,
      SEMI_SAFE,
      UNSAFE;

      // $FF: synthetic method
      private static BlockSafety[] $values() {
         return new BlockSafety[]{SAFE, SEMI_SAFE, UNSAFE};
      }
   }
}
