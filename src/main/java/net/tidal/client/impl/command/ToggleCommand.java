package net.tidal.client.impl.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.command.CommandSource;
import net.minecraft.util.Formatting;
import net.tidal.client.api.command.Command;
import net.tidal.client.api.command.argtype.ModuleArgumentType;
import net.tidal.client.api.module.Module;
import net.tidal.client.api.module.Toggleable;

public class ToggleCommand extends Command {
   public ToggleCommand() {
      super("toggle", new String[]{"t"}, "Toggles modules");
   }

   public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
      ((LiteralArgumentBuilder)argumentBuilder.then(this.buildArgument("module", ModuleArgumentType.module()).executes((c) -> {
         Module module = ModuleArgumentType.getModule(c, "module");
         if (module instanceof Toggleable t) {
            t.toggle();
            String var10001 = String.valueOf(Formatting.GRAY);
            this.sendClientChatMessage(var10001 + module.getName() + String.valueOf(Formatting.RESET) + " is now " + (t.isEnabled() ? String.valueOf(Formatting.GREEN) + "enabled" : String.valueOf(Formatting.RED) + "disabled"));
         }

         return 1;
      }))).executes((c) -> {
         this.sendErrorChatMessage("Must provide module!");
         return 1;
      });
   }
}
