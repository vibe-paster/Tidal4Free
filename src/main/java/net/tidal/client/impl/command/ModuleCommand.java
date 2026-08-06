package net.tidal.client.impl.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.command.CommandSource;
import net.tidal.client.api.command.Command;
import net.tidal.client.api.command.argtype.ConfigArgumentType;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.module.Module;
import net.tidal.client.impl.command.util.ConfigParser;

public class ModuleCommand extends Command {
   private final Module module;

   public ModuleCommand(Module module) {
      super(module.getName().toLowerCase(), module.getAliases(), module.getDescription());
      this.module = module;
   }

   public void buildCommand(LiteralArgumentBuilder<CommandSource> argumentBuilder) {
      argumentBuilder.then(this.buildArgument("config", ConfigArgumentType.config(this.module)).then(this.buildArgument("value", StringArgumentType.greedyString()).suggests((context, builder) -> {
         Config<?> config = ConfigArgumentType.getConfig(context, "config");
         return ConfigParser.getSuggestions(builder, config);
      }).executes((context) -> {
         Config<?> config = ConfigArgumentType.getConfig(context, "config");
         String value = StringArgumentType.getString(context, "value");
         if (config != null) {
            try {
               if (value.equalsIgnoreCase("reset")) {
                  config.reset();
               } else if (!ConfigParser.parseString(config, value)) {
                  String var7 = config.getName();
                  this.sendErrorChatMessage("Failed to set value! " + var7 + " : " + value);
                  return 0;
               }

               String finalValue = config instanceof BooleanConfig ? config.getValue().toString() : value;
               String var6 = this.module.getName();
               this.sendClientChatMessage(var6 + "-" + config.getName() + ": §g" + finalValue);
               return 1;
            } catch (Exception e) {
               String var10001 = config.getName();
               this.sendErrorChatMessage("Failed to set value! " + var10001 + " : " + value);
               e.printStackTrace();
               return 0;
            }
         } else {
            this.sendErrorChatMessage("Failed to find config");
            return 0;
         }
      })));
   }
}
