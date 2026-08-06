package net.tidal.client.impl.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.command.CommandSource;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.ClickEvent.Action;
import net.tidal.client.api.command.Command;
import net.tidal.client.impl.Managers;
import net.tidal.client.util.text.Formatter;

public class HelpCommand extends Command {
   public HelpCommand() {
      super("help", "Shows a list of commands and their descriptions");
   }

   public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
      argumentBuilder.executes((context) -> {
         for(Command command : Managers.COMMANDS.getCommands()) {
            MutableText text = Text.literal("§g" + Formatter.capitalize(command.getName()));
            ClickEvent clickEvent = new ClickEvent(Action.SUGGEST_COMMAND, this.getSuggestion(command));
            HoverEvent hoverEvent = new HoverEvent(net.minecraft.text.HoverEvent.Action.SHOW_TEXT, Text.of(command.getDescription()));
            Style style = Style.EMPTY.withClickEvent(clickEvent).withHoverEvent(hoverEvent);
            this.sendClientTextMessage(text.setStyle(style));
         }

         return 1;
      });
   }

   public String getSuggestion(Command command) {
      String var10000 = Managers.COMMANDS.getChatPrefix();
      return var10000 + command.getName();
   }
}
