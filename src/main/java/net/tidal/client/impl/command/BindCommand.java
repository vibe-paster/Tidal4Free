package net.tidal.client.impl.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.command.CommandSource;
import net.minecraft.util.Formatting;
import net.tidal.client.api.command.Command;
import net.tidal.client.api.command.argtype.ModuleArgumentType;
import net.tidal.client.api.macro.ModuleKeybind;
import net.tidal.client.api.module.Module;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.util.Keyboard;

public class BindCommand extends Command {
   public BindCommand() {
      super("bind", new String[]{"keybind"}, "Binds a module to a key");
   }

   public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
      ((LiteralArgumentBuilder)argumentBuilder.then(((RequiredArgumentBuilder)this.buildArgument("module", ModuleArgumentType.module()).then(this.buildArgument("key", StringArgumentType.string()).executes((c) -> {
         Module module = ModuleArgumentType.getModule(c, "module");
         if (module instanceof Toggleable t) {
            String key = StringArgumentType.getString(c, "key");
            if (key == null) {
               this.sendErrorChatMessage("Invalid key!");
               return 0;
            }

            int keycode = Keyboard.getKeyCode(key);
            if (keycode == -1) {
               this.sendErrorChatMessage("Failed to parse key!");
               return 0;
            }

            t.setKeybind(new ModuleKeybind(keycode, t));
            String var10001 = String.valueOf(Formatting.GRAY);
            this.sendClientChatMessage(var10001 + module.getName() + String.valueOf(Formatting.RESET) + " is now bound to §g" + key.toUpperCase());
         }

         return 1;
      }))).executes((c) -> {
         this.sendErrorChatMessage("Must provide a module to keybind!");
         return 1;
      }))).executes((c) -> {
         this.sendErrorChatMessage("Invalid usage! Usage: bind <module> <key_name>");
         return 1;
      });
   }
}
