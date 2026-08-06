package net.tidal.client.impl.file;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.tidal.client.api.file.ConfigContainerFile;
import net.tidal.client.api.file.JsonConfigFile;
import net.tidal.client.api.module.Module;
import net.tidal.client.impl.Managers;
import net.tidal.loader.Loader;

public class ModConfiguration {
   private Path saveDirectory;
   private Path configsDirectory;
   private Path modulesDirectory;
   private Path killSoundDirectory;
   private final List<JsonConfigFile> saveFiles = new LinkedList();

   public ModConfiguration() {
      Path runningDir = MinecraftClient.getInstance().runDirectory.toPath();

      try {
         File homeDir = new File(System.getProperty("user.home"));
         this.saveDirectory = homeDir.toPath();
      } catch (Exception e) {
         Loader.error("Could not access home directory!");
         e.printStackTrace();
         this.saveDirectory = runningDir;
      } finally {
         if (this.saveDirectory != null && Files.isWritable(this.saveDirectory)) {
            this.saveDirectory = this.saveDirectory.resolve("Tidal");
         } else {
            this.saveDirectory = runningDir.resolve("Tidal");
         }

         this.modulesDirectory = this.saveDirectory.resolve("Modules");
         this.configsDirectory = this.saveDirectory.resolve("Configs");
         this.killSoundDirectory = this.saveDirectory.resolve("killsound");

         try {
            if (!Files.exists(this.saveDirectory, new LinkOption[0])) {
               Files.createDirectory(this.saveDirectory);
            }

            if (!Files.exists(this.modulesDirectory, new LinkOption[0])) {
               Files.createDirectory(this.modulesDirectory);
            }

            if (!Files.exists(this.configsDirectory, new LinkOption[0])) {
               Files.createDirectories(this.configsDirectory);
            }

            if (!Files.exists(this.killSoundDirectory, new LinkOption[0])) {
               Files.createDirectories(this.killSoundDirectory);
            }
         } catch (IOException e) {
            Loader.info("Failed to create save directories!");
            e.printStackTrace();
         }

      }

      try {
         this.registerFiles(new KeybindFile(this.saveDirectory), new PvpKitFile(this.saveDirectory), new ToggleStateFile(this.saveDirectory), new SocialsFile(this.saveDirectory), new MacroFile(this.saveDirectory));

         for(Module module : Managers.MODULES.getAllModules()) {
            this.registerFile(new ConfigContainerFile(this.modulesDirectory, module));
         }
      } catch (IOException e) {
         Loader.info("Failed to create mod config files!");
         e.printStackTrace();
      }

   }

   public void saveModConfiguration() {
      for(JsonConfigFile file : this.saveFiles) {
         try {
            file.saveFile();
         } catch (IOException e) {
            Loader.info("Failed to save configuration for " + file.getFilepath().toString());
            e.printStackTrace();
         }
      }

   }

   public void loadModConfiguration() {
      for(JsonConfigFile file : this.saveFiles) {
         try {
            file.loadFile();
         } catch (IOException e) {
            Loader.info("Failed to load configuration for " + file.getFilepath().toString());
            e.printStackTrace();
         }
      }

   }

   public void registerFile(JsonConfigFile file) {
      this.saveFiles.add(file);
   }

   public void registerFiles(JsonConfigFile... files) {
      Arrays.stream(files).forEach(this::registerFile);
   }

   public void unregisterFile(JsonConfigFile file) {
      this.saveFiles.remove(file);
   }

   @Generated
   public Path getSaveDirectory() {
      return this.saveDirectory;
   }

   @Generated
   public Path getConfigsDirectory() {
      return this.configsDirectory;
   }

   @Generated
   public Path getModulesDirectory() {
      return this.modulesDirectory;
   }

   @Generated
   public Path getKillSoundDirectory() {
      return this.killSoundDirectory;
   }

   @Generated
   public List<JsonConfigFile> getSaveFiles() {
      return this.saveFiles;
   }
}
