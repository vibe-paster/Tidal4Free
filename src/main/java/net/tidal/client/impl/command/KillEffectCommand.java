package net.tidal.client.impl.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.command.CommandSource;
import net.tidal.client.Tidal;
import net.tidal.client.api.command.Command;
import net.tidal.client.impl.Managers;

public class KillEffectCommand extends Command {
   public KillEffectCommand() {
      super("killeffects", "Manage KillEffect settings");
   }

   public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
      ((LiteralArgumentBuilder)argumentBuilder.then(this.buildArgument("setting", StringArgumentType.string()).suggests(this.buildSuggestions(new String[]{"killsound"})).then(this.buildArgument("action", StringArgumentType.string()).suggests(this.buildSuggestions(new String[]{"refresh"})).executes((context) -> {
         String setting = StringArgumentType.getString(context, "setting");
         String action = StringArgumentType.getString(context, "action");
         if (setting.equalsIgnoreCase("killsound") && action.equalsIgnoreCase("refresh")) {
            int count = Managers.SOUND.refresh(Tidal.CONFIG.getKillSoundDirectory());
            this.sendClientChatMessage("Refreshed KillSound - found " + count + " sound" + (count == 1 ? "" : "s"));
            return 1;
         } else {
            this.sendErrorChatMessage("Usage: killeffects killsound refresh");
            return 0;
         }
      })))).executes((context) -> {
         this.sendErrorChatMessage("Usage: killeffects killsound refresh");
         return 1;
      });
   }
}
