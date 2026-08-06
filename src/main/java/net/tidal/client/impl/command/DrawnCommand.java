package net.tidal.client.impl.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.command.CommandSource;
import net.minecraft.util.Formatting;
import net.tidal.client.api.command.Command;
import net.tidal.client.api.command.argtype.ModuleArgumentType;
import net.tidal.client.api.module.Module;
import net.tidal.client.api.module.Toggleable;

public class DrawnCommand extends Command {
   public DrawnCommand() {
      super("drawn", new String[]{"d"}, "Toggles drawn state in arraylist");
   }

   public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
      ((LiteralArgumentBuilder)argumentBuilder.then(this.buildArgument("module", ModuleArgumentType.module()).executes((c) -> {
         Module module = ModuleArgumentType.getModule(c, "module");
         if (module instanceof Toggleable toggle) {
            boolean hide = !toggle.isHidden();
            toggle.setHidden(hide);
            String var10001 = String.valueOf(Formatting.GRAY);
            this.sendClientChatMessage(var10001 + module.getName() + String.valueOf(Formatting.RESET) + " is now " + (hide ? String.valueOf(Formatting.RED) + "hidden" : String.valueOf(Formatting.GREEN) + "visible"));
         }

         return 1;
      }))).executes((c) -> {
         this.sendErrorChatMessage("Must provide module!");
         return 1;
      });
   }
}
