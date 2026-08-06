package net.tidal.client.impl.media;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import lombok.Generated;

public class MediaManager {
   private static final int POLL_SECONDS = 3;
   private static final long PROCESS_TIMEOUT_SECONDS = 5L;
   private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor((r) -> {
      Thread thread = new Thread(r, "Tidal Media Poller");
      thread.setDaemon(true);
      return thread;
   });
   private volatile NowPlaying current;
   private final boolean windows;
   private final boolean mac;
   private ScheduledFuture<?> pollTask;
   private static final Map<String, String> KNOWN_APPS = new LinkedHashMap();
   private static final Map<String, String> TITLE_SUFFIXES;
   private static final String WINDOWS_SCRIPT = "[Console]::OutputEncoding = [System.Text.Encoding]::UTF8\nAdd-Type -AssemblyName System.Runtime.WindowsRuntime\n$asTaskGeneric = ([System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object { $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1' })[0]\nFunction Await($WinRtTask, $ResultType) {\n    $asTask = $asTaskGeneric.MakeGenericMethod($ResultType)\n    $netTask = $asTask.Invoke($null, @($WinRtTask))\n    $netTask.Wait(-1) | Out-Null\n    $netTask.Result\n}\n[Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager,Windows.Media.Control,ContentType=WindowsRuntime] | Out-Null\n$manager = Await ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager]::RequestAsync()) ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager])\n$session = $manager.GetCurrentSession()\nif ($session -ne $null) {\n    $props = Await ($session.TryGetMediaPropertiesAsync()) ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties])\n    $playback = $session.GetPlaybackInfo()\n    [PSCustomObject]@{\n        title = $props.Title\n        artist = $props.Artist\n        app = $session.SourceAppUserModelId\n        status = $playback.PlaybackStatus.ToString()\n    } | ConvertTo-Json -Compress\n}\n";
   private static final String MAC_SCRIPT = "if application \"Spotify\" is running then\n    tell application \"Spotify\"\n        if player state is playing or player state is paused then\n            return (name of current track) & \"|||\" & (artist of current track) & \"|||Spotify|||\" & (player state is playing)\n        end if\n    end tell\nend if\nif application \"Music\" is running then\n    tell application \"Music\"\n        if player state is playing or player state is paused then\n            return (name of current track) & \"|||\" & (artist of current track) & \"|||Music|||\" & (player state is playing)\n        end if\n    end tell\nend if\nreturn \"\"\n";

   public MediaManager() {
      String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
      this.windows = os.contains("win");
      this.mac = os.contains("mac");
   }

   public void start() {
      if (this.pollTask == null && (this.windows || this.mac)) {
         this.pollTask = this.executor.scheduleWithFixedDelay(this::poll, 0L, 3L, TimeUnit.SECONDS);
      }
   }

   public void stop() {
      if (this.pollTask != null) {
         this.pollTask.cancel(false);
         this.pollTask = null;
      }

      this.current = null;
   }

   private void poll() {
      try {
         this.current = this.windows ? this.queryWindows() : (this.mac ? this.queryMac() : null);
      } catch (Exception var2) {
         this.current = null;
      }

   }

   private NowPlaying queryWindows() throws Exception {
      String output = this.run(new String[]{"powershell.exe", "-NoProfile", "-NonInteractive", "-ExecutionPolicy", "Bypass", "-Command", "[Console]::OutputEncoding = [System.Text.Encoding]::UTF8\nAdd-Type -AssemblyName System.Runtime.WindowsRuntime\n$asTaskGeneric = ([System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object { $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1' })[0]\nFunction Await($WinRtTask, $ResultType) {\n    $asTask = $asTaskGeneric.MakeGenericMethod($ResultType)\n    $netTask = $asTask.Invoke($null, @($WinRtTask))\n    $netTask.Wait(-1) | Out-Null\n    $netTask.Result\n}\n[Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager,Windows.Media.Control,ContentType=WindowsRuntime] | Out-Null\n$manager = Await ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager]::RequestAsync()) ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager])\n$session = $manager.GetCurrentSession()\nif ($session -ne $null) {\n    $props = Await ($session.TryGetMediaPropertiesAsync()) ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties])\n    $playback = $session.GetPlaybackInfo()\n    [PSCustomObject]@{\n        title = $props.Title\n        artist = $props.Artist\n        app = $session.SourceAppUserModelId\n        status = $playback.PlaybackStatus.ToString()\n    } | ConvertTo-Json -Compress\n}\n"});
      if (output != null && !output.isBlank()) {
         JsonElement parsed = JsonParser.parseString(output.trim());
         if (!parsed.isJsonObject()) {
            return null;
         } else {
            JsonObject obj = parsed.getAsJsonObject();
            String title = this.getOrEmpty(obj, "title");
            if (title.isEmpty()) {
               return null;
            } else {
               String artist = this.getOrEmpty(obj, "artist");
               String app = this.cleanAppName(this.getOrEmpty(obj, "app"));
               boolean playing = "Playing".equalsIgnoreCase(this.getOrEmpty(obj, "status"));

               for(Map.Entry<String, String> suffix : TITLE_SUFFIXES.entrySet()) {
                  if (title.toLowerCase(Locale.ROOT).endsWith((String)suffix.getKey())) {
                     title = title.substring(0, title.length() - ((String)suffix.getKey()).length()).stripTrailing();
                     app = (String)suffix.getValue();
                     break;
                  }
               }

               return new NowPlaying(app, title, artist, playing);
            }
         }
      } else {
         return null;
      }
   }

   private NowPlaying queryMac() throws Exception {
      String output = this.run(new String[]{"osascript", "-e", "if application \"Spotify\" is running then\n    tell application \"Spotify\"\n        if player state is playing or player state is paused then\n            return (name of current track) & \"|||\" & (artist of current track) & \"|||Spotify|||\" & (player state is playing)\n        end if\n    end tell\nend if\nif application \"Music\" is running then\n    tell application \"Music\"\n        if player state is playing or player state is paused then\n            return (name of current track) & \"|||\" & (artist of current track) & \"|||Music|||\" & (player state is playing)\n        end if\n    end tell\nend if\nreturn \"\"\n"});
      if (output != null && !output.isBlank()) {
         String[] parts = output.trim().split("\\|\\|\\|", -1);
         return parts.length >= 4 && !parts[0].isEmpty() ? new NowPlaying(parts[2], parts[0], parts[1], Boolean.parseBoolean(parts[3])) : null;
      } else {
         return null;
      }
   }

   private String run(String[] command) throws Exception {
      Process process = (new ProcessBuilder(command)).redirectErrorStream(true).start();
      StringBuilder out = new StringBuilder();
      BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));

      String line;
      try {
         while((line = reader.readLine()) != null) {
            out.append(line).append('\n');
         }
      } catch (Throwable var8) {
         try {
            reader.close();
         } catch (Throwable var7) {
            var8.addSuppressed(var7);
         }

         throw var8;
      }

      reader.close();
      if (!process.waitFor(5L, TimeUnit.SECONDS)) {
         process.destroyForcibly();
         return null;
      } else {
         return out.toString();
      }
   }

   private String getOrEmpty(JsonObject obj, String key) {
      JsonElement el = obj.get(key);
      return el != null && !el.isJsonNull() ? el.getAsString() : "";
   }

   private String cleanAppName(String app) {
      String lower = app.toLowerCase(Locale.ROOT);

      for(Map.Entry<String, String> known : KNOWN_APPS.entrySet()) {
         if (lower.contains((CharSequence)known.getKey())) {
            return (String)known.getValue();
         }
      }

      String cleaned = app;
      int bang = app.indexOf(33);
      if (bang != -1) {
         cleaned = app.substring(0, bang);
      }

      if (cleaned.toLowerCase(Locale.ROOT).endsWith(".exe")) {
         cleaned = cleaned.substring(0, cleaned.length() - 4);
      }

      int lastDot = cleaned.lastIndexOf(46);
      if (lastDot != -1 && lastDot < cleaned.length() - 1) {
         cleaned = cleaned.substring(lastDot + 1);
      }

      int underscore = cleaned.indexOf(95);
      if (underscore != -1) {
         cleaned = cleaned.substring(0, underscore);
      }

      return cleaned.isEmpty() ? "Media" : cleaned;
   }

   @Generated
   public NowPlaying getCurrent() {
      return this.current;
   }

   static {
      KNOWN_APPS.put("spotify", "Spotify");
      KNOWN_APPS.put("msedge", "Edge");
      KNOWN_APPS.put("edge", "Edge");
      KNOWN_APPS.put("chrome", "Chrome");
      KNOWN_APPS.put("firefox", "Firefox");
      KNOWN_APPS.put("brave", "Brave");
      KNOWN_APPS.put("opera", "Opera");
      KNOWN_APPS.put("vlc", "VLC");
      KNOWN_APPS.put("itunes", "Music");
      KNOWN_APPS.put("musicbee", "MusicBee");
      KNOWN_APPS.put("foobar2000", "foobar2000");
      KNOWN_APPS.put("soundcloud", "SoundCloud");
      KNOWN_APPS.put("tidal", "TIDAL");
      TITLE_SUFFIXES = new LinkedHashMap();
      TITLE_SUFFIXES.put("- youtube", "YouTube");
      TITLE_SUFFIXES.put("- youtube music", "YouTube Music");
      TITLE_SUFFIXES.put("- soundcloud", "SoundCloud");
   }

   public static record NowPlaying(String app, String title, String artist, boolean playing) {
   }
}
