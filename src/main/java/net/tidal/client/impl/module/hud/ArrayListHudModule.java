package net.tidal.client.impl.module.hud;

import lombok.Generated;
import net.minecraft.util.Formatting;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.module.Module;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.module.impl.hud.DynamicEntry;
import net.tidal.client.impl.module.impl.hud.DynamicHudModule;

public class ArrayListHudModule extends DynamicHudModule {
   public static ArrayListHudModule INSTANCE;
   Config<Boolean> showInfo = (new BooleanConfig.Builder("ShowInfo")).setDescription("Shows extra module info").setDefaultValue(true).build();
   Config<BracketStyle> bracketStyle;
   Config<Boolean> boundOnly;

   public ArrayListHudModule() {
      super("ArrayList", "Displays the currently enabled modules", 40, 40);
      this.bracketStyle = (new EnumConfig.Builder<BracketStyle>("Brackets")).setValues(ArrayListHudModule.BracketStyle.values()).setDefaultValue(ArrayListHudModule.BracketStyle.SQUARE).setDescription("The bracket style wrapped around each module's extra info").setVisible(() -> this.showInfo.getValue()).build();
      this.boundOnly = (new BooleanConfig.Builder("Bound")).setDescription("Only displays modules that have a keybind set").setDefaultValue(false).build();
      INSTANCE = this;
   }

   public void loadEntries() {
      for(Module module : Managers.MODULES.getModules()) {
         if (module instanceof Toggleable toggleable) {
            this.getHudEntries().add(new DynamicEntry(this, () -> this.getFullName(toggleable), () -> toggleable.isEnabled() && !toggleable.isHidden() && this.isShown(toggleable)));
         }
      }

   }

   public boolean isBoundOnly() {
      return (Boolean)this.boundOnly.getValue();
   }

   public boolean isBound(Toggleable toggleable) {
      return toggleable.getKeybindMacro().getKeycode() != -1;
   }

   private boolean isShown(Toggleable toggleable) {
      return !(Boolean)this.boundOnly.getValue() || this.isBound(toggleable);
   }

   public String getFullName(Toggleable module) {
      if (!(Boolean)this.showInfo.getValue()) {
         return module.getName();
      } else {
         String data = module.getModuleData();
         if (data == null) {
            return module.getName();
         } else {
            BracketStyle style = this.bracketStyle.getValue();
            if (style == ArrayListHudModule.BracketStyle.NONE) {
               String var4 = module.getName();
               return var4 + String.valueOf(Formatting.GRAY) + "  " + String.valueOf(Formatting.WHITE) + data.replace(",", " ");
            } else {
               String var10000 = module.getName();
               return var10000 + String.valueOf(Formatting.GRAY) + " " + style.getOpen() + String.valueOf(Formatting.WHITE) + data + String.valueOf(Formatting.GRAY) + style.getClose();
            }
         }
      }
   }

   private static enum BracketStyle {
      SQUARE("[", "]"),
      CURLY("{", "}"),
      PAREN("(", ")"),
      PIPE("|", "|"),
      NONE("", "");

      private final String open;
      private final String close;

      @Generated
      public String getOpen() {
         return this.open;
      }

      @Generated
      public String getClose() {
         return this.close;
      }

      @Generated
      private BracketStyle(final String open, final String close) {
         this.open = open;
         this.close = close;
      }

      // $FF: synthetic method
      private static BracketStyle[] $values() {
         return new BracketStyle[]{SQUARE, CURLY, PAREN, PIPE, NONE};
      }
   }
}
