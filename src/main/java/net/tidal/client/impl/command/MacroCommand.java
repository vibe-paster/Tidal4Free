package net.tidal.client.impl.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.command.CommandSource;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.HoverEvent.Action;
import net.tidal.client.api.command.Command;
import net.tidal.client.api.macro.Macro;
import net.tidal.client.api.macro.ModuleKeybind;
import net.tidal.client.impl.Managers;
import net.tidal.client.util.Keyboard;
import net.tidal.client.util.text.Formatter;

public class MacroCommand extends Command {
   public MacroCommand() {
      super("macro", "Builds a macro");
   }

   public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
      argumentBuilder.then(((RequiredArgumentBuilder)this.buildArgument("add/remove", StringArgumentType.string()).suggests(this.buildSuggestions(new String[]{"add", "del", "delete", "remove", "list"})).executes((context) -> {
         String action = StringArgumentType.getString(context, "add/remove");
         if (action.equalsIgnoreCase("list")) {
            for(Macro macro : Managers.MACROS.getMacros()) {
               if (!(macro instanceof ModuleKeybind)) {
                  String var10000 = macro.getCommand();
                  String hover = var10000 + " : " + Keyboard.getKeyName(macro.getKeycode());
                  MutableText text = Text.literal(Formatter.capitalize(macro.getName()));
                  HoverEvent hoverEvent = new HoverEvent(Action.SHOW_TEXT, Text.of(hover));
                  Style style = Style.EMPTY.withHoverEvent(hoverEvent);
                  this.sendClientTextMessage(text.setStyle(style));
               }
            }

            return 1;
         } else {
            return 0;
         }
      })).then(((RequiredArgumentBuilder)this.buildArgument("name", StringArgumentType.string()).suggests((context, builder) -> {
         String action = StringArgumentType.getString(context, "add/remove");
         if (action.equalsIgnoreCase("del")) {
            for(Macro macro : Managers.MACROS.getMacros()) {
               if (!(macro instanceof ModuleKeybind)) {
                  builder.suggest(macro.getName().toLowerCase());
               }
            }
         }

         return builder.buildFuture();
      }).executes((context) -> {
         String action = StringArgumentType.getString(context, "add/remove");
         if (action.equalsIgnoreCase("del")) {
            String name = StringArgumentType.getString(context, "name");
            Macro macro = Managers.MACROS.getMacro(name);
            Managers.MACROS.unregister(macro);
            this.sendClientChatMessage("Deleted Macro with name: §g" + name);
            return 1;
         } else {
            return 0;
         }
      })).then(this.buildArgument("key", StringArgumentType.string()).then(this.buildArgument("command", StringArgumentType.greedyString()).executes((context) -> {
         String action = StringArgumentType.getString(context, "add/remove");
         String name = StringArgumentType.getString(context, "name");
         String command = StringArgumentType.getString(context, "command");
         String key = StringArgumentType.getString(context, "key");
         if (action.equalsIgnoreCase("add")) {
            int keyCode = Keyboard.getKeyCode(key);
            Macro macro = new Macro(name, keyCode, command);
            Managers.MACROS.register(macro);
            this.sendClientChatMessage("Added Macro with name: §g" + name);
            return 1;
         } else {
            return 0;
         }
      })))));
   }
}
