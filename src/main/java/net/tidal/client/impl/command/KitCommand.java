package net.tidal.client.impl.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.Set;
import net.minecraft.command.CommandSource;
import net.minecraft.inventory.Inventory;
import net.minecraft.util.Formatting;
import net.tidal.client.api.command.Command;
import net.tidal.client.impl.Managers;

public class KitCommand extends Command {
   public KitCommand() {
      super("kit", "Manage client pvp kits");
   }

   public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
      ((LiteralArgumentBuilder)argumentBuilder.then(((RequiredArgumentBuilder)this.buildArgument("save/delete", StringArgumentType.string()).suggests(this.buildSuggestions(new String[]{"save", "del", "delete", "remove", "list"})).then(this.buildArgument("kit name", StringArgumentType.string()).executes((context) -> {
         String action = StringArgumentType.getString(context, "save/delete");
         String kitName = StringArgumentType.getString(context, "kit name");
         if (action.equalsIgnoreCase("save")) {
            Managers.KIT.saveKit(kitName, (Inventory)mc.player.method_31548());
            this.sendClientChatMessage("Saved kit: " + kitName);
         } else if (action.equalsIgnoreCase("del") || action.equalsIgnoreCase("delete") || action.equalsIgnoreCase("remove")) {
            Managers.KIT.deleteKit(kitName);
            this.sendClientChatMessage("Deleted kit: " + kitName);
         }

         return 1;
      }))).executes((context) -> {
         String action = StringArgumentType.getString(context, "save/delete");
         if (action.equalsIgnoreCase("list")) {
            Set<String> kitNames = Managers.KIT.getKitNames();
            if (kitNames.isEmpty()) {
               this.sendErrorChatMessage("You have no saved kits!");
               return 0;
            } else {
               String var10001 = String.valueOf(Formatting.GRAY);
               this.sendClientChatMessage(var10001 + "Kits: " + String.valueOf(Formatting.WHITE) + String.join(", ", kitNames));
               return 1;
            }
         } else {
            this.sendErrorChatMessage("Must provide a kit name!");
            return 1;
         }
      }))).executes((context) -> {
         this.sendErrorChatMessage("Invalid command usage! Usage: kit <save/delete/list> *<kit_name>");
         return 1;
      });
   }
}
