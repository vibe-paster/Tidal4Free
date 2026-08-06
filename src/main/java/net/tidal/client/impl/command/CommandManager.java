package net.tidal.client.impl.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.Generated;
import net.minecraft.client.network.ClientCommandSource;
import net.minecraft.command.CommandSource;
import net.tidal.client.api.GenericFeature;
import net.tidal.client.api.command.Command;
import net.tidal.client.api.module.Module;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.gui.screen.ChatScreenEvent;
import net.tidal.eventbus.EventBus;
import net.tidal.eventbus.annotation.EventListener;

public class CommandManager extends GenericFeature {
   private String chatPrefix = ".";
   private final List<Command> commands = new ArrayList();
   private final CommandDispatcher<CommandSource> dispatcher = new CommandDispatcher();
   private final CommandSource source;

   public CommandManager() {
      super("Commands");
      this.source = new ClientCommandSource(mc.getNetworkHandler(), mc);
      EventBus.INSTANCE.subscribe(this);
      this.registerCommands(new BindCommand(), new DrawnCommand(), new EnemyCommand(), new FolderCommand(), new FriendCommand(), new HelpCommand(), new HistoryCommand(), new KillEffectCommand(), new KitCommand(), new MacroCommand(), new NotifyCommand(), new PrefixCommand(), new PresetCommand(), new ToggleCommand());

      for(Module module : Managers.MODULES.getModules()) {
         this.registerCommand(new ModuleCommand(module));
      }

      for(Command command : this.commands) {
         for(LiteralArgumentBuilder<CommandSource> argumentBuilder : command.getArgumentBuilders()) {
            command.buildCommand(argumentBuilder);
            this.dispatcher.register(argumentBuilder);
         }
      }

   }

   @EventListener(
      priority = 999
   )
   public void onSendMessage(ChatScreenEvent.SendMessage event) {
      String text = event.getChatText().trim();
      if (text.startsWith(this.chatPrefix)) {
         event.cancel();
         mc.inGameHud.getChatHud().addToMessageHistory(text);

         try {
            String literal = text.substring(1);
            this.execute(literal);
         } catch (Exception var4) {
         }
      }

   }

   public void execute(String string) throws Exception {
      this.dispatcher.execute(string, this.source);
   }

   private void registerCommand(Command command) {
      this.commands.add(command);
   }

   private void registerCommands(Command... commands) {
      Arrays.stream(commands).forEach(this::registerCommand);
   }

   @Generated
   public String getChatPrefix() {
      return this.chatPrefix;
   }

   @Generated
   public List<Command> getCommands() {
      return this.commands;
   }

   @Generated
   public CommandDispatcher<CommandSource> getDispatcher() {
      return this.dispatcher;
   }

   @Generated
   public CommandSource getSource() {
      return this.source;
   }

   @Generated
   public void setChatPrefix(String chatPrefix) {
      this.chatPrefix = chatPrefix;
   }
}
