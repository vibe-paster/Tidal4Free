package net.tidal.client.impl.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.Map;
import java.util.UUID;
import net.minecraft.command.CommandSource;
import net.minecraft.util.Formatting;
import net.tidal.client.api.command.Command;
import net.tidal.client.api.command.argtype.PlayerArgumentType;
import net.tidal.client.util.LookupUtil;

public class HistoryCommand extends Command {
   public HistoryCommand() {
      super("history", "Shows the name history of a player");
   }

   public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
      ((LiteralArgumentBuilder)argumentBuilder.then(this.buildArgument("player", PlayerArgumentType.player()).executes((context) -> {
         String playerName = PlayerArgumentType.getPlayer(context, "player");
         UUID uuid = LookupUtil.getUUID(playerName);
         if (uuid == null) {
            this.sendErrorChatMessage("Failed to find player UUID.");
            return 0;
         } else {
            Map<String, String> history = LookupUtil.getHistory(uuid);
            if (history == null) {
               this.sendErrorChatMessage("Failed to find player name history.");
               return 0;
            } else {
               boolean first = true;
               this.sendClientChatMessage("History:");

               for(Map.Entry<String, String> entry : history.entrySet()) {
                  Formatting format = first ? Formatting.GOLD : Formatting.WHITE;
                  String name = (String)entry.getValue();
                  String nameHistory = ((String)entry.getKey()).substring(0, 10);
                  this.sendClientChatMessage(String.valueOf(format) + name + " - " + nameHistory);
                  first = false;
               }

               return 1;
            }
         }
      }))).executes((context) -> {
         this.sendErrorChatMessage("Please provide a player.");
         return 0;
      });
   }
}
