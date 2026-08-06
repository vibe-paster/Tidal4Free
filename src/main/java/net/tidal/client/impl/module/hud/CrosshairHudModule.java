package net.tidal.client.impl.module.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.world.GameMode;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.gui.hud.HudOverlayEvent;
import net.tidal.client.impl.module.client.ThemeModule;
import net.tidal.client.impl.module.impl.hud.HudModule;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Easing;
import net.tidal.client.impl.render.animation.Animation;
import net.tidal.client.util.input.InputUtil;
import net.tidal.eventbus.annotation.EventListener;

public class CrosshairHudModule extends HudModule {
   Config<Float> lengthConfig = (new NumberConfig.Builder("Length")).setMin(0.0F).setMax(2.5F).setDefaultValue(1.0F).setDescription("The crosshair length").build();
   Config<Float> thicknessConfig = (new NumberConfig.Builder("Thickness")).setMin(0.1F).setMax(2.0F).setDefaultValue(0.5F).setDescription("The crosshair thickness").build();
   Config<Integer> gapConfig = (new NumberConfig.Builder("Gap")).setMin(1).setMax(5).setDefaultValue(2).setDescription("The gap between the lines").build();
   Config<Boolean> dynamicConfig = (new BooleanConfig.Builder("Dynamic")).setDescription("Indicates when the player is moving").setDefaultValue(false).build();
   Config<Boolean> outlineConfig = (new BooleanConfig.Builder("Outline")).setDescription("Outlines the crosshair").setDefaultValue(true).build();
   Config<Float> outlineThicknessConfig = (new NumberConfig.Builder("OutlineThickness")).setMin(0.1F).setMax(1.0F).setDefaultValue(0.5F).setDescription("The width of the outline").setVisible(() -> this.outlineConfig.getValue()).build();
   Config<Float> opacityConfig = (new NumberConfig.Builder("Opacity")).setMin(0.1F).setMax(1.0F).setDefaultValue(1.0F).setDescription("The crosshair opacity").build();
   private final Animation gapAnim = new Animation(false, 100.0F);

   public CrosshairHudModule() {
      super("Crosshair", "Customize the game crosshair", 0.0F, 0.0F);
   }

   public void drawHudComponent(DrawContext context, float tickDelta) {
   }

   public void drawGuiComponent(DrawContext context, float tickDelta) {
      this.drawCrosshair(context);
   }

   @EventListener
   public void onRenderCrosshair(HudOverlayEvent.Crosshair event) {
      event.cancel();
      this.drawCrosshair(event.getContext());
   }

   private void drawCrosshair(DrawContext context) {
      if (mc.options.getPerspective().isFirstPerson() && mc.interactionManager.getCurrentGameMode() != GameMode.SPECTATOR) {
         float x = (float)context.getScaledWindowWidth() / 2.0F;
         float y = (float)context.getScaledWindowHeight() / 2.0F;
         float halfLength = (Float)this.lengthConfig.getValue() * 10.0F / 2.0F;
         float thick = (Float)this.thicknessConfig.getValue();
         float gap = (float)(Integer)this.gapConfig.getValue();
         boolean moving = InputUtil.isInputtingMovement() || mc.player.method_5715() || mc.player.method_6101() || !mc.player.method_24828();
         if ((Boolean)this.dynamicConfig.getValue()) {
            this.gapAnim.setState(moving);
            gap += 2.5F * (float)Easing.SMOOTH_STEP.ease(this.gapAnim.getFactor());
         }

         int fill = ColorUtil.withTransparency(ThemeModule.INSTANCE.getPrimaryColor().getRGB(), (Float)this.opacityConfig.getValue());
         int outline = ColorUtil.withTransparency(-16777216, (Float)this.opacityConfig.getValue());
         boolean drawOutline = (Boolean)this.outlineConfig.getValue();
         float offset = (Float)this.outlineThicknessConfig.getValue();
         float hHeight = thick * 2.0F;
         float vWidth = thick * 2.0F;
         float lx = x - gap - halfLength;
         float ly = y - thick;
         float rx = x + gap;
         float ry = y - thick;
         float tx = x - thick;
         float ty = y - gap - halfLength;
         float bx = x - thick;
         float by = y + gap;
         if (drawOutline) {
            Managers.RENDER.drawOutline(context, lx, ly, halfLength, hHeight, offset, outline);
         }

         Managers.RENDER.drawRect(context, lx, ly, halfLength, hHeight, fill);
         if (drawOutline) {
            Managers.RENDER.drawOutline(context, rx, ry, halfLength, hHeight, offset, outline);
         }

         Managers.RENDER.drawRect(context, rx, ry, halfLength, hHeight, fill);
         if (drawOutline) {
            Managers.RENDER.drawOutline(context, tx, ty, vWidth, halfLength, offset, outline);
         }

         Managers.RENDER.drawRect(context, tx, ty, vWidth, halfLength, fill);
         if (drawOutline) {
            Managers.RENDER.drawOutline(context, bx, by, vWidth, halfLength, offset, outline);
         }

         Managers.RENDER.drawRect(context, bx, by, vWidth, halfLength, fill);
      }
   }

   public float getWidth() {
      return 0.0F;
   }

   public float getHeight() {
      return 0.0F;
   }
}
