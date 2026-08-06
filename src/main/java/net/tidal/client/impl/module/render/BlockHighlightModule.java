package net.tidal.client.impl.module.render;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.shape.VoxelShape;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.render.RenderBlockOutlineEvent;
import net.tidal.client.impl.event.render.RenderWorldEvent;
import net.tidal.client.impl.module.client.ThemeModule;
import net.tidal.client.impl.module.impl.RenderModule;
import net.tidal.client.impl.render.BoxRender;
import net.tidal.eventbus.annotation.EventListener;

public class BlockHighlightModule extends RenderModule {
   Config<BoxRender> modeConfig;
   Config<Boolean> debugEntitiesConfig;
   Config<Boolean> bloomConfig;

   public BlockHighlightModule() {
      super("BlockHighlight", "Highlights the block the player is looking at", GuiCategory.RENDER);
      this.modeConfig = (new EnumConfig.Builder<BoxRender>("Mode")).setValues(BoxRender.values()).setDescription("Box rendering mode").setDefaultValue(BoxRender.FILL).build();
      this.debugEntitiesConfig = (new BooleanConfig.Builder("Entities")).setDescription("Render entity hitboxes for debugging").setDefaultValue(false).build();
      this.bloomConfig = (new BooleanConfig.Builder("Bloom")).setDescription("Adds a radiant glow (see Animations > Bloom) around the highlight outline").setDefaultValue(true).build();
   }

   @EventListener
   public void onRenderWorld(RenderWorldEvent.Post event) {
      if (!this.checkNull()) {
         HitResult pos = mc.crosshairTarget;
         if (pos instanceof BlockHitResult) {
            BlockHitResult result = (BlockHitResult)pos;
            BlockPos pos = result.getBlockPos();
            BlockState state = mc.world.method_8320(pos);
            VoxelShape shape = state.method_26218(mc.world, pos);
            if (!shape.isEmpty()) {
               for(Box box : shape.getBoundingBoxes()) {
                  double minX = (double)pos.method_10263() + box.minX;
                  double minY = (double)pos.method_10264() + box.minY;
                  double minZ = (double)pos.method_10260() + box.minZ;
                  double maxX = (double)pos.method_10263() + box.maxX;
                  double maxY = (double)pos.method_10264() + box.maxY;
                  double maxZ = (double)pos.method_10260() + box.maxZ;
                  Box bb = new Box(minX, minY, minZ, maxX, maxY, maxZ);
                  int color = ThemeModule.INSTANCE.getPrimaryColor().getRGB();
                  ((BoxRender)this.modeConfig.getValue()).render(event.getMatrixStack(), bb, color);
                  if ((Boolean)this.bloomConfig.getValue()) {
                     Managers.BLOOM.glowBox(event.getMatrixStack(), bb, color);
                  }
               }
            }
         } else {
            pos = mc.crosshairTarget;
            if (pos instanceof EntityHitResult) {
               EntityHitResult result = (EntityHitResult)pos;
               if ((Boolean)this.debugEntitiesConfig.getValue()) {
                  Entity entity = result.getEntity();
                  if (entity != null) {
                     ((BoxRender)this.modeConfig.getValue()).render(event.getMatrixStack(), entity.method_5829(), ThemeModule.INSTANCE.getPrimaryColor().getRGB());
                  }
               }
            }
         }

      }
   }

   @EventListener
   public void onRenderBlockOutline(RenderBlockOutlineEvent event) {
      event.cancel();
   }
}
