package net.tidal.client.impl.module.movement;

import net.minecraft.registry.tag.FluidTags;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.util.text.Formatter;
import net.tidal.eventbus.annotation.EventListener;

public class JesusModule extends Toggleable {
   Config<Mode> modeConfig;

   public JesusModule() {
      super("Jesus", "Walk on water", GuiCategory.MOVEMENT);
      this.modeConfig = (new EnumConfig.Builder<Mode>("Mode")).setValues(JesusModule.Mode.values()).setDescription("The packet mode").setDefaultValue(JesusModule.Mode.NCP).build();
   }

   @EventListener
   public void onTickPost(TickEvent.Post event) {
      if (this.modeConfig.getValue() == JesusModule.Mode.STRICT_NCP && (mc.player.method_5799() || mc.player.method_5771())) {
         if (mc.player.method_5771()) {
            double fluidHeight = mc.player.method_5861(FluidTags.LAVA);
         } else {
            double fluidHeight = mc.player.method_5861(FluidTags.WATER);
         }

         double var4 = mc.player.method_29241();
      }

   }

   public String getModuleData() {
      return Formatter.formatEnum(this.modeConfig.getValue());
   }

   public static enum Mode {
      NCP,
      STRICT_NCP;

      // $FF: synthetic method
      private static Mode[] $values() {
         return new Mode[]{NCP, STRICT_NCP};
      }
   }
}
