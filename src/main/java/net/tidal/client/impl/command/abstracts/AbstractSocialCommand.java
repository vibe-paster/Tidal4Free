package net.tidal.client.impl.command.abstracts;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.Set;
import net.minecraft.command.CommandSource;
import net.minecraft.util.Formatting;
import net.tidal.client.api.command.Command;
import net.tidal.client.api.command.argtype.PlayerArgumentType;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.social.SocialManager;

public class AbstractSocialCommand extends Command {
   private final SocialManager.SocialType type;

   public AbstractSocialCommand(SocialManager.SocialType socialType) {
      super(socialType.name().toLowerCase(), String.format("Adds/Removes from the %s list", socialType.name().toLowerCase()));
      this.type = socialType;
   }

   public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
      ((LiteralArgumentBuilder)argumentBuilder.then(((RequiredArgumentBuilder)this.buildArgument("add/remove", StringArgumentType.string()).suggests(this.buildSuggestions(new String[]{"add", "del", "delete", "remove", "list"})).then(this.buildArgument("player name", PlayerArgumentType.player()).executes((context) -> {
         String action = StringArgumentType.getString(context, "add/remove");
         String playerName = StringArgumentType.getString(context, "player name");
         if (action.equalsIgnoreCase("add")) {
            if (Managers.SOCIAL.isFriendInternal(playerName)) {
               this.sendErrorChatMessage(this.format("Player is already added as a <type>!"));
               return 0;
            }

            this.sendClientChatMessage(this.format("Added <type> with name §g" + playerName));
            Managers.SOCIAL.addSocial(playerName, this.type);
         } else if (action.equalsIgnoreCase("del") || action.equalsIgnoreCase("delete") || action.equalsIgnoreCase("remove")) {
            if (Managers.SOCIAL.getType(playerName) != this.type) {
               this.sendErrorChatMessage(this.format("Player is not added as a <type>!"));
               return 0;
            }

            String var10002 = String.valueOf(Formatting.RED);
            this.sendClientChatMessage(this.format("Removed <type> with name " + var10002 + playerName));
            Managers.SOCIAL.removeSocial(playerName);
         }

         return 1;
      }))).executes((context) -> {
         String action = StringArgumentType.getString(context, "add/remove");
         if (action.equalsIgnoreCase("list")) {
            Set<String> playerNames = Managers.SOCIAL.getTypes(this.type);
            if (playerNames.isEmpty()) {
               this.sendErrorChatMessage(this.format("You have no <type>s!"));
               return 0;
            } else {
               String var10002 = String.valueOf(Formatting.GRAY);
               this.sendClientChatMessage(this.format(var10002 + "<type>s: " + String.valueOf(Formatting.WHITE) + String.join(", ", playerNames)));
               return 1;
            }
         } else {
            return 1;
         }
      }))).executes((context) -> {
         this.sendErrorChatMessage(this.format("Invalid command usage! Usage: <type> <save/delete/list> *<player_name>"));
         return 1;
      });
   }

   private String format(String string) {
      return string.replace("<type>", this.type.name().toLowerCase()).replace("enemys", "enemies");
   }
}
