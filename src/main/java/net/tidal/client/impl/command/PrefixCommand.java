package net.tidal.client.impl.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.command.CommandSource;
import net.tidal.client.api.command.Command;
import net.tidal.client.impl.Managers;

public class PrefixCommand extends Command {
   public PrefixCommand() {
      super("prefix", "Changes the command prefix");
   }

   public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
      ((LiteralArgumentBuilder)argumentBuilder.then(this.buildArgument("prefix", StringArgumentType.string()).executes((context) -> {
         String prefix = StringArgumentType.getString(context, "prefix");
         if (prefix.length() > 1) {
            this.sendErrorChatMessage("Prefix can only be one character!");
            return 0;
         } else {
            Managers.COMMANDS.setChatPrefix(prefix);
            this.sendClientMessageWithOptionalDeletion("Command prefix changed to " + prefix, this.hashCode());
            return 1;
         }
      }))).executes((context) -> {
         this.sendErrorChatMessage("Please provide a new prefix!");
         return 1;
      });
   }
}
