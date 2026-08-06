package net.tidal.client.impl.module.hud;

import java.util.function.Supplier;
import net.tidal.client.impl.module.impl.hud.DynamicEntry;
import net.tidal.client.impl.module.impl.hud.DynamicHudModule;
import net.tidal.client.impl.render.ColorUtil;

public class DurabilityHudModule extends DynamicHudModule {
   public DurabilityHudModule() {
      super("Durability", "Shows held item durability", 200, 500);
   }

   public void loadEntries() {
      this.getHudEntries().add(new DynamicDuraEntry(this, () -> mc.player != null && mc.player.method_6047().isDamageable()));
   }

   private static class DynamicDuraEntry extends DynamicEntry {
      public DynamicDuraEntry(DynamicHudModule mod, Supplier<Boolean> drawing) {
         super(mod, () -> {
            if (DurabilityHudModule.mc.player.method_6047().isDamageable()) {
               int maxDmg = DurabilityHudModule.mc.player.method_6047().getMaxDamage();
               int dmg = DurabilityHudModule.mc.player.method_6047().getDamage();
               int color = ColorUtil.hslToColor((float)(maxDmg - dmg) / (float)maxDmg * 120.0F, 100.0F, 50.0F, 1.0F).getRGB();
               String var10000 = Integer.toHexString(color);
               return "Durability §j" + var10000 + (maxDmg - dmg);
            } else {
               return "Durability";
            }
         }, drawing);
      }
   }
}
