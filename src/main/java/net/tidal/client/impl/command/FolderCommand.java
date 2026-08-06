package net.tidal.client.impl.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.command.CommandSource;
import net.tidal.client.Tidal;
import net.tidal.client.api.command.Command;
import net.tidal.client.util.DesktopUtil;

public class FolderCommand extends Command {
   public FolderCommand() {
      super("openfolder", new String[]{"folder"}, "Opens the tidal folder");
   }

   public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
      argumentBuilder.executes((context) -> {
         try {
            DesktopUtil.open(Tidal.CONFIG.getSaveDirectory().toFile());
            return 1;
         } catch (Exception e) {
            e.printStackTrace();
            this.sendErrorChatMessage("Failed to open the tidal folder");
            return 0;
         }
      });
   }
}
