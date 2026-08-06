package net.tidal.client.api.command.argtype;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.CommandSource;
import net.tidal.client.api.module.Module;
import net.tidal.client.impl.Managers;

public class ModuleArgumentType implements ArgumentType<Module> {
   public static ModuleArgumentType module() {
      return new ModuleArgumentType();
   }

   public static Module getModule(CommandContext<?> context, String name) {
      return (Module)context.getArgument(name, Module.class);
   }

   public Module parse(StringReader reader) throws CommandSyntaxException {
      String string = reader.readString();
      String id = String.format("%s_module", string.toLowerCase());
      Module module = Managers.MODULES.getModule(id);
      if (module == null) {
         throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherParseException().createWithContext(reader, (Object)null);
      } else {
         return module;
      }
   }

   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
      return CommandSource.suggestMatching(Managers.MODULES.getModuleNames(), builder);
   }

   public Collection<String> getExamples() {
      return Managers.MODULES.getModuleNames().stream().limit(10L).toList();
   }
}
