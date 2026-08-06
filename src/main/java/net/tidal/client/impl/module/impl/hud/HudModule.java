package net.tidal.client.impl.module.impl.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.gui.hud.Anchor;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.module.client.HudGuiModule;
import net.tidal.client.impl.module.impl.RenderModule;

public abstract class HudModule extends RenderModule {
   Config<Float> x = (new NumberConfig.Builder("X-Position")).setDefaultValue(0.0F).setVisible(() -> false).build();
   Config<Float> y = (new NumberConfig.Builder("Y-Position")).setDefaultValue(0.0F).setVisible(() -> false).build();
   Config<Integer> index = (new NumberConfig.Builder("Index")).setMin(0).setMax(100).setDefaultValue(0).setVisible(() -> false).build();
   Config<Anchor> anchor;

   public HudModule(String name, String description, float x, float y) {
      super(name, description, GuiCategory.HUD);
      this.anchor = (new EnumConfig.Builder<Anchor>("Anchor")).setValues(Anchor.values()).setDefaultValue(Anchor.None).setVisible(() -> false).build();
      this.x.setValue(x);
      this.y.setValue(y);
      this.unregisterConfig(this.getKeybind());
      this.registerConfigs(new Config[]{this.x, this.y, this.index, this.anchor});
   }

   public abstract void drawHudComponent(DrawContext var1, float var2);

   public void drawGuiComponent(DrawContext context, float tickDelta) {
      this.drawHudComponent(context, tickDelta);
   }

   public String getId() {
      return String.format("%s_hud_module", this.getName().toLowerCase());
   }

   public float getX() {
      return (Float)this.x.getValue();
   }

   public float getY() {
      return (Float)this.y.getValue();
   }

   public void setX(float x) {
      this.x.setValue(x);
   }

   public void setY(float y) {
      this.y.setValue(y);
   }

   public Anchor getAnchor() {
      return this.anchor.getValue();
   }

   public void setAnchor(Anchor anchor) {
      this.anchor.setValue(anchor);
   }

   public int getIndex() {
      return (Integer)this.index.getValue();
   }

   public void setIndex(int index) {
      this.index.setValue(index);
   }

   public abstract float getWidth();

   public abstract float getHeight();

   public float getHitboxPaddingLeft() {
      return 0.0F;
   }

   public float getHitboxPaddingRight() {
      return 0.0F;
   }

   public void drawText(MatrixStack matrices, String text, float x, float y) {
      int color = HudGuiModule.INSTANCE.getColor((int)y);
      this.drawText(matrices, text, x, y, color);
   }

   public void drawText(MatrixStack matrices, String text, float x, float y, int color) {
      if ((Boolean)HudGuiModule.INSTANCE.getGlow().getValue()) {
         Managers.RENDER.drawGlowText(matrices, text, x, y, color, (Float)HudGuiModule.INSTANCE.getGlowRadius().getValue(), (Float)HudGuiModule.INSTANCE.getGlowIntensity().getValue());
      } else {
         super.drawText(matrices, text, x, y, color);
      }
   }
}
