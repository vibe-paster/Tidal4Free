package net.tidal.client.impl.module.render;

import java.awt.Color;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.ColorConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.render.RenderWorldEvent;
import net.tidal.client.impl.mining.MiningData;
import net.tidal.client.impl.module.impl.RenderModule;
import net.tidal.client.impl.render.BoxRender;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Easing;
import net.tidal.client.impl.render.animation.Animation;
import net.tidal.eventbus.annotation.EventListener;

public class MineESPModule extends RenderModule {
   Config<BoxRender> boxMode;
   Config<Float> rangeConfig;
   Config<Color> miningColor;
   Config<Color> breakingColor;
   Config<Boolean> showText;
   private final ConcurrentMap<MiningData, Animation> fadeOutAnimations;

   public MineESPModule() {
      super("MineESP", "Highlights blocks being mined around you", GuiCategory.RENDER);
      this.boxMode = (new EnumConfig.Builder<BoxRender>("Mode")).setValues(BoxRender.values()).setDescription("Box rendering mode").setDefaultValue(BoxRender.FILL).build();
      this.rangeConfig = (new NumberConfig.Builder("Range")).setMin(1.0F).setMax(12.0F).setDefaultValue(6.0F).setFormat("m").setDescription("The range to scan for mined blocks").build();
      this.miningColor = (new ColorConfig.Builder("Mining")).setDescription("The color when mining a block").setDefaultValue(Color.MAGENTA.darker()).build();
      this.breakingColor = (new ColorConfig.Builder("Breaking")).setDescription("The color when breaking a block").setDefaultValue(Color.MAGENTA.brighter()).build();
      this.showText = (new BooleanConfig.Builder("Text")).setDescription("Shows the block name, miner, and mining percent above each highlighted block").setDefaultValue(true).build();
      this.fadeOutAnimations = new ConcurrentHashMap();
   }

   @EventListener
   public void onRenderWorld(RenderWorldEvent.Post event) {
      if (!this.checkNull()) {
         for(Map.Entry<MiningData, Animation> animations : this.fadeOutAnimations.entrySet()) {
            if (((Animation)animations.getValue()).getFactor() <= 0.01) {
               this.fadeOutAnimations.remove(animations.getKey());
            } else {
               ((Animation)animations.getValue()).setState(false);
               MiningData data = (MiningData)animations.getKey();
               float alpha = (float)Easing.SMOOTH_STEP.ease(((Animation)animations.getValue()).getFactor());
               data.render(event.getMatrixStack(), event.getTickDelta(), this.boxMode.getValue(), ((Color)this.miningColor.getValue()).getRGB(), ((Color)this.breakingColor.getValue()).getRGB(), alpha, 1.0F);
               if ((Boolean)this.showText.getValue()) {
                  this.renderMiningText(event.getMatrixStack(), data, alpha);
               }
            }
         }

         for(MiningData data : Managers.MINING.getMiningBlocks()) {
            float rangeSq = (Float)this.rangeConfig.getValue() * (Float)this.rangeConfig.getValue();
            if (!(mc.player.method_5707(data.getBlockPos().toCenterPos()) > (double)rangeSq)) {
               this.fadeOutAnimations.put(data, new Animation(true, 300.0F));
            }
         }

      }
   }

   private void renderMiningText(MatrixStack matrices, MiningData data, float alpha) {
      Vec3d center = data.getBlockPos().toCenterPos();
      String blockName = data.getBlockState().method_26204().getName().getString();
      String var10000 = data.getPlayer().getGameProfile().getName();
      String minerLine = var10000 + " " + (int)(data.getProgress() * 100.0F) + "%";
      int color = ColorUtil.withTransparency(Color.WHITE, alpha);
      Managers.RENDER.renderNametag(matrices, center.add((double)0.0F, 0.12, (double)0.0F), 0.003F, blockName, color);
      Managers.RENDER.renderNametag(matrices, center.subtract((double)0.0F, 0.12, (double)0.0F), 0.003F, minerLine, color);
   }
}
