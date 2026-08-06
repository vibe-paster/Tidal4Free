package net.tidal.client.impl.module.client;

import com.jagrosh.discordipc.IPCClient;
import com.jagrosh.discordipc.entities.RichPresence;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import lombok.Generated;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.loader.Loader;

public class DiscordModule extends Toggleable {
   public static DiscordModule INSTANCE;
   private static final long CLIENT_ID = 0L;
   private static final String IMAGE_KEY = "icon";
   Config<Language> language;
   Config<Boolean> showVersion;
   private final ScheduledExecutorService executor;
   private volatile IPCClient client;
   private volatile boolean connected;
   private ScheduledFuture<?> reconnectTask;

   public DiscordModule() {
      super("Discord", "Displays a Discord Rich Presence for the client", GuiCategory.CLIENT);
      this.language = (new EnumConfig.Builder<Language>("Language")).setValues(DiscordModule.Language.values()).setDefaultValue(DiscordModule.Language.ENGLISH).setDescription("The client name text shown in the Rich Presence").build();
      this.showVersion = (new BooleanConfig.Builder("Version")).setDefaultValue(true).setDescription("Shows the client version below the client name").build();
      this.executor = Executors.newSingleThreadScheduledExecutor((r) -> {
         Thread thread = new Thread(r, "Tidal Discord RPC");
         thread.setDaemon(true);
         return thread;
      });
      INSTANCE = this;
      this.language.addObserver((v) -> this.updatePresence());
      this.showVersion.addObserver((v) -> this.updatePresence());
   }

   public void onEnable() {
      this.executor.execute(this::connect);
      this.reconnectTask = this.executor.scheduleWithFixedDelay(() -> {
         if (!this.connected) {
            this.connect();
         }

      }, 15L, 15L, TimeUnit.SECONDS);
   }

   public void onDisable() {
      if (this.reconnectTask != null) {
         this.reconnectTask.cancel(false);
         this.reconnectTask = null;
      }

      this.executor.execute(this::disconnect);
   }

   private void connect() {
      Loader.error("Discord RPC: CLIENT_ID is still the placeholder (0) - register an application at discord.com/developers/applications and set DiscordModule.CLIENT_ID before this can connect");
   }

   private void disconnect() {
      if (this.connected && this.client != null) {
         try {
            this.client.close();
         } catch (Exception var2) {
         }
      }

      this.connected = false;
      this.client = null;
   }

   public void updatePresence() {
      if (this.isEnabled()) {
         this.executor.execute(this::sendPresence);
      }
   }

   private void sendPresence() {
      if (this.connected && this.client != null) {
         RichPresence.Builder builder = (new RichPresence.Builder()).setLargeImage("icon", ((Language)this.language.getValue()).getDisplay()).setDetails(((Language)this.language.getValue()).getDisplay());
         if ((Boolean)this.showVersion.getValue()) {
            builder.setState("v2.0");
         }

         try {
            this.client.sendRichPresence(builder.build());
         } catch (Exception e) {
            Loader.error("Discord RPC: failed to send presence - {}", e.toString());
         }

      }
   }

   private static enum Language {
      ENGLISH("Tidal"),
      BEIJING("超级北京客户端");

      private final String display;

      @Generated
      public String getDisplay() {
         return this.display;
      }

      @Generated
      private Language(final String display) {
         this.display = display;
      }

      // $FF: synthetic method
      private static Language[] $values() {
         return new Language[]{ENGLISH, BEIJING};
      }
   }
}
