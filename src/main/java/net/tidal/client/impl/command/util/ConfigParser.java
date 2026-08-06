package net.tidal.client.impl.command.util;

import com.google.common.collect.Lists;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import net.minecraft.command.CommandSource;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.ColorConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.MacroConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.config.RegistryConfig;
import net.tidal.client.api.config.StringConfig;
import net.tidal.client.api.config.ToggleableConfigGroup;
import net.tidal.client.impl.command.util.impl.BooleanConfigParser;
import net.tidal.client.impl.command.util.impl.ColorConfigParser;
import net.tidal.client.impl.command.util.impl.EnumConfigParser;
import net.tidal.client.impl.command.util.impl.MacroConfigParser;
import net.tidal.client.impl.command.util.impl.NumberConfigParser;
import net.tidal.client.impl.command.util.impl.RegistryConfigParser;
import net.tidal.client.impl.command.util.impl.StringConfigParser;

public class ConfigParser {
   private static final Map<Class<? extends Config>, IConfigParser<?, ?>> PARSERS = new HashMap();
   private static final Map<Class<? extends Config>, Function<Config<?>, Collection<String>>> SUGGESTIONS = new HashMap();

   public static <T> boolean parseString(Config<T> config, String string) {
      IConfigParser<T, Config<T>> parser = (IConfigParser)PARSERS.get(config.getClass());
      return parser != null ? parser.parseString(config, string) : false;
   }

   public static CompletableFuture<Suggestions> getSuggestions(SuggestionsBuilder builder, Config<?> config) {
      Function<Config<?>, Collection<String>> provider = (Function)SUGGESTIONS.get(config.getClass());
      if (provider == null) {
         return CommandSource.suggestMatching(Lists.newArrayList(), builder);
      } else {
         List<String> result = new ArrayList((Collection)provider.apply(config));
         return CommandSource.suggestMatching(result, builder);
      }
   }

   private static void registerSuggestions() {
      registerSuggestion(BooleanConfig.class, "true", "false", "toggle");
      registerSuggestion(ToggleableConfigGroup.class, "true", "false", "toggle");
      registerSuggestion(RegistryConfig.class, "add", "remove", "clear");
      registerSuggestion(EnumConfig.class, (Function)((config) -> Arrays.stream(((EnumConfig)config).getValues()).map(Enum::name).toList()));
   }

   public static void registerSuggestion(Class<? extends Config> clazz, Function<Config<?>, Collection<String>> suggestionFunction) {
      SUGGESTIONS.putIfAbsent(clazz, suggestionFunction);
   }

   public static void registerSuggestion(Class<? extends Config> clazz, String... suggestions) {
      registerSuggestion(clazz, (Function)((config) -> Arrays.stream(suggestions).toList()));
   }

   static {
      PARSERS.put(BooleanConfig.class, new BooleanConfigParser());
      PARSERS.put(ToggleableConfigGroup.class, new BooleanConfigParser());
      PARSERS.put(ColorConfig.class, new ColorConfigParser());
      PARSERS.put(NumberConfig.class, new NumberConfigParser());
      PARSERS.put(EnumConfig.class, new EnumConfigParser());
      PARSERS.put(StringConfig.class, new StringConfigParser());
      PARSERS.put(MacroConfig.class, new MacroConfigParser());
      PARSERS.put(RegistryConfig.class, new RegistryConfigParser());
      registerSuggestions();
   }
}
