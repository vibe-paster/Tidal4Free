package net.tidal.client.impl.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.command.CommandSource;
import net.minecraft.util.Formatting;
import net.tidal.client.api.command.Command;
import net.tidal.client.api.command.argtype.ModuleArgumentType;
import net.tidal.client.api.module.Module;
import net.tidal.client.api.module.Toggleable;

public class NotifyCommand extends Command {
   public NotifyCommand() {
      super("notify", "Notifies in chat on module toggle");
   }

   public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
      ((LiteralArgumentBuilder)argumentBuilder.then(this.buildArgument("module", ModuleArgumentType.module()).executes((c) -> {
         Module module = ModuleArgumentType.getModule(c, "module");
         if (module instanceof Toggleable toggle) {
            boolean notify = !toggle.shouldNotify();
            toggle.setNotify(notify);
            this.sendClientMessageWithOptionalDeletion((notify ? "Added" : "Removed") + " notifications for " + String.valueOf(Formatting.GRAY) + module.getName(), toggle.hashCode());
         }

         return 1;
      }))).executes((c) -> {
         this.sendErrorChatMessage("Must provide module!");
         return 1;
      });
   }
}
