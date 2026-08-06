package net.tidal.client.impl.module.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Formatting;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.impl.module.impl.hud.HudModule;

public class WatermarkHudModule extends HudModule {
   Config<Boolean> versionConfig = (new BooleanConfig.Builder("Version")).setDefaultValue(true).build();

   public WatermarkHudModule() {
      super("Watermark", "Displays the client name and version", 2.0F, 2.0F);
   }

   public void drawHudComponent(DrawContext context, float tickDelta) {
      this.drawText(context.getMatrices(), this.getText(), this.getX() + 2.0F, this.getY() + 2.0F);
   }

   public float getWidth() {
      return (float)this.getTextWidth(this.getText());
   }

   public float getHeight() {
      return 12.0F;
   }

   public String getText() {
      return (Boolean)this.versionConfig.getValue() ? String.format("%s " + String.valueOf(Formatting.WHITE) + "%s-%s", "Tidal", "2.0", "ba25960") : "Tidal";
   }
}
