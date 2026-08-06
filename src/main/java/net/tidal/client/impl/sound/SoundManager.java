package net.tidal.client.impl.sound;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.sound.sampled.AudioFormat.Encoding;
import javax.sound.sampled.LineEvent.Type;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.tidal.client.api.GenericFeature;
import net.tidal.loader.Loader;

public class SoundManager extends GenericFeature {
   private final Map<Path, List<String>> cache = new ConcurrentHashMap();
   private final Map<Path, DecodedAudio> decodedCache = new ConcurrentHashMap();

   public SoundManager() {
      super("Sound");
   }

   public List<String> listSounds(Path directory) {
      return (List)this.cache.computeIfAbsent(directory, this::scanDirectory);
   }

   public int refresh(Path directory) {
      List<String> names = this.scanDirectory(directory);
      this.cache.put(directory, names);
      this.decodedCache.keySet().removeIf((path) -> directory.equals(path.getParent()));
      return names.size();
   }

   private List<String> scanDirectory(Path directory) {
      List<String> names = new ArrayList();
      if (!Files.isDirectory(directory, new LinkOption[0])) {
         return names;
      } else {
         try {
            Stream<Path> stream = Files.list(directory);

            try {
               Stream var10000 = stream.filter((x$0) -> Files.isRegularFile(x$0, new LinkOption[0])).map((path) -> path.getFileName().toString()).filter((name) -> {
                  String lower = name.toLowerCase();
                  return lower.endsWith(".wav") || lower.endsWith(".mp3");
               }).sorted(String.CASE_INSENSITIVE_ORDER);
               Objects.requireNonNull(names);
               var10000.forEach(names::add);
            } catch (Throwable var7) {
               if (stream != null) {
                  try {
                     stream.close();
                  } catch (Throwable var6) {
                     var7.addSuppressed(var6);
                  }
               }

               throw var7;
            }

            if (stream != null) {
               stream.close();
            }
         } catch (IOException e) {
            Loader.error("Failed to list sound files in {}", directory);
            e.printStackTrace();
         }

         return names;
      }
   }

   public void play(Path directory, String filename) {
      Path file = directory.resolve(filename);
      if (Files.isRegularFile(file, new LinkOption[0])) {
         Thread thread = new Thread(() -> this.playFile(file), "Tidal-Sound");
         thread.setDaemon(true);
         thread.start();
      }
   }

   private void playFile(Path file) {
      DecodedAudio decoded = (DecodedAudio)this.decodedCache.computeIfAbsent(file, this::decode);
      if (decoded != null) {
         try {
            Clip clip = AudioSystem.getClip();
            clip.open(decoded.format(), decoded.data(), 0, decoded.data().length);
            this.applyMasterVolume(clip);
            clip.addLineListener((event) -> {
               if (event.getType() == Type.STOP) {
                  clip.close();
               }

            });
            clip.start();
         } catch (IllegalArgumentException | LineUnavailableException e) {
            Loader.error("Failed to play sound file {}", file);
            ((Exception)e).printStackTrace();
         }

      }
   }

   private DecodedAudio decode(Path file) {
      try {
         AudioInputStream sourceStream = AudioSystem.getAudioInputStream(file.toFile());

         DecodedAudio var6;
         try {
            AudioFormat sourceFormat = sourceStream.getFormat();
            AudioFormat pcmFormat = new AudioFormat(Encoding.PCM_SIGNED, sourceFormat.getSampleRate(), 16, sourceFormat.getChannels(), sourceFormat.getChannels() * 2, sourceFormat.getSampleRate(), false);
            AudioInputStream pcmStream = AudioSystem.getAudioInputStream(pcmFormat, sourceStream);

            try {
               var6 = new DecodedAudio(pcmFormat, pcmStream.readAllBytes());
            } catch (Throwable var10) {
               if (pcmStream != null) {
                  try {
                     pcmStream.close();
                  } catch (Throwable var9) {
                     var10.addSuppressed(var9);
                  }
               }

               throw var10;
            }

            if (pcmStream != null) {
               pcmStream.close();
            }
         } catch (Throwable var11) {
            if (sourceStream != null) {
               try {
                  sourceStream.close();
               } catch (Throwable var8) {
                  var11.addSuppressed(var8);
               }
            }

            throw var11;
         }

         if (sourceStream != null) {
            sourceStream.close();
         }

         return var6;
      } catch (IOException | IllegalArgumentException | UnsupportedAudioFileException e) {
         Loader.error("Failed to decode sound file {}", file);
         ((Exception)e).printStackTrace();
         return null;
      }
   }

   private void applyMasterVolume(Clip clip) {
      if (clip.isControlSupported(javax.sound.sampled.FloatControl.Type.MASTER_GAIN)) {
         FloatControl gain = (FloatControl)clip.getControl(javax.sound.sampled.FloatControl.Type.MASTER_GAIN);
         float linear = mc.options.getSoundVolume(SoundCategory.MASTER);
         if (linear <= 1.0E-4F) {
            gain.setValue(gain.getMinimum());
         } else {
            float gainDb = (float)((double)20.0F * Math.log10((double)linear));
            gain.setValue(MathHelper.clamp(gainDb, gain.getMinimum(), gain.getMaximum()));
         }
      }
   }

   private static record DecodedAudio(AudioFormat format, byte[] data) {
   }
}
