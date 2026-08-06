package net.tidal.client.impl.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.io.IOException;
import net.minecraft.command.CommandSource;
import net.tidal.client.api.command.Command;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.preset.AbstractPreset;
import net.tidal.client.api.preset.ModulePreset;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.module.client.ThemeModule;

public class PresetCommand extends Command {
   public PresetCommand() {
      super("preset", "save/load presets");
   }

   public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
      argumentBuilder.then(this.buildArgument("modules/renders/combat", StringArgumentType.string()).suggests(this.buildSuggestions(new String[]{"modules", "renders", "combat"})).then(this.buildArgument("save/load", StringArgumentType.string()).suggests(this.buildSuggestions(new String[]{"save", "load"})).then(this.buildArgument("name", StringArgumentType.string()).executes((context) -> {
         String preset = StringArgumentType.getString(context, "modules/renders/combat");
         String action = StringArgumentType.getString(context, "save/load");
         String name = StringArgumentType.getString(context, "name");

         try {
            AbstractPreset<?> containerPreset = this.parseString(preset, name);
            if (containerPreset == null) {
               this.sendErrorChatMessage("Failed to load/save preset.");
               return 0;
            }

            if (action.equalsIgnoreCase("save")) {
               containerPreset.saveFile();
               this.sendClientChatMessage("Successfully saved preset!");
               return 1;
            }

            if (action.equalsIgnoreCase("load")) {
               containerPreset.loadFile();
               this.sendClientChatMessage("Successfully loaded preset!");
               return 1;
            }
         } catch (IOException var6) {
            this.sendErrorChatMessage("Failed to load/save preset.");
         }

         return 0;
      }))));
   }

   private AbstractPreset<?> parseString(String string, String name) throws IOException {
      if (string.equalsIgnoreCase("modules")) {
         return new ModulePreset(name, Managers.MODULES.getModules());
      } else if (string.equalsIgnoreCase("renders")) {
         return new ModulePreset(name, Managers.MODULES.getModules((module) -> module.getCategory() == GuiCategory.RENDER));
      } else {
         return string.equalsIgnoreCase("combat") ? new ModulePreset(name, Managers.MODULES.getModules((module) -> module.getCategory() != GuiCategory.RENDER && !(module instanceof ThemeModule))) : null;
      }
   }
}
