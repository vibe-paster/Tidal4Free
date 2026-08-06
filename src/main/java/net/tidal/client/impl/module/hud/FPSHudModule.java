package net.tidal.client.impl.module.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Formatting;
import net.tidal.client.impl.module.impl.hud.DynamicEntry;
import net.tidal.client.impl.module.impl.hud.DynamicHudModule;
import net.tidal.client.util.math.PerSecond;

public class FPSHudModule extends DynamicHudModule {
   private final PerSecond fps = new PerSecond();

   public FPSHudModule() {
      super("FPS", "Displays current game FPS", 200, 200);
   }

   public void loadEntries() {
      this.getHudEntries().add(new DynamicEntry(this, this::getFPSText, () -> true));
   }

   public void drawHudComponent(DrawContext context, float tickDelta) {
      super.drawHudComponent(context, tickDelta);
      this.fps.count();
   }

   public String getFPSText() {
      String var10000 = String.valueOf(Formatting.WHITE);
      return "FPS " + var10000 + this.fps.getPerSecond();
   }
}
