package net.tidal.client.api.command.argtype;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.ConfigGroup;
import net.tidal.client.api.module.Module;

public class ConfigArgumentType implements ArgumentType<Config<?>> {
   private final Module module;

   private ConfigArgumentType(Module module) {
      this.module = module;
   }

   public static ConfigArgumentType config(Module module) {
      return new ConfigArgumentType(module);
   }

   public static Config<?> getConfig(CommandContext<?> context, String name) {
      return (Config)context.getArgument(name, Config.class);
   }

   public Config<?> parse(StringReader reader) throws CommandSyntaxException {
      String name = reader.readString();
      Config<?> result = null;

      for(Config<?> config : this.module.getConfigs()) {
         if (!(config instanceof ConfigGroup) && config.getName().equalsIgnoreCase(name)) {
            result = config;
            break;
         }
      }

      if (result == null) {
         throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherParseException().createWithContext(reader, (Object)null);
      } else {
         return result;
      }
   }

   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
      for(Config<?> config : this.module.getConfigs()) {
         if (!(config instanceof ConfigGroup)) {
            builder.suggest(config.getName().toLowerCase());
         }
      }

      return builder.buildFuture();
   }
}
