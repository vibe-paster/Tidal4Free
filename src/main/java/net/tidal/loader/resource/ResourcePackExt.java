package net.tidal.loader.resource;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.fabric.api.resource.ModResourcePack;
import net.fabricmc.fabric.impl.resource.loader.ModNioResourcePack;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.minecraft.resource.InputSupplier;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ResourcePackInfo;
import net.minecraft.resource.ResourceType;
import net.minecraft.resource.metadata.ResourceMetadataSerializer;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public final class ResourcePackExt implements ResourcePack, ModResourcePack {
   public static final Set<String> REGISTERED_SOUND_FILES = new HashSet();
   private final ModNioResourcePack parent;

   public ResourcePackExt(ModNioResourcePack parent) {
      this.parent = parent;
   }

   public @Nullable InputSupplier<InputStream> method_14410(String... segments) {
      return this.parent.method_14410(segments);
   }

   public @Nullable InputSupplier<InputStream> method_14405(ResourceType type, Identifier id) {
      String formattedName = String.format("assets/tidal/%s", id.getPath());
      InputStream is;
      return (is = (InputStream)getResourceInternal(formattedName)) != null ? () -> is : this.parent.method_14405(type, id);
   }

   private static native Object getResourceInternal(Object var0);

   public void method_14408(ResourceType type, String namespace, String prefix, ResourcePack.ResultConsumer consumer) {
      if (prefix.equals("sounds")) {
         for(String soundFile : REGISTERED_SOUND_FILES) {
            String formattedName = String.format("assets/tidal/sounds/%s", soundFile);
            InputStream is;
            if ((is = (InputStream)getResourceInternal(formattedName)) != null) {
               Identifier id = Identifier.of("tidal", String.format("sounds/%s", soundFile));
               consumer.accept(id, (InputSupplier)() -> is);
            }
         }
      }

      this.parent.method_14408(type, namespace, prefix, consumer);
   }

   public Set<String> method_14406(ResourceType type) {
      return this.parent.method_14406(type);
   }

   public <T> @Nullable T method_14407(ResourceMetadataSerializer<T> metadataSerializer) throws IOException {
      return (T)this.parent.method_14407(metadataSerializer);
   }

   public ResourcePackInfo method_56926() {
      return this.parent.method_56926();
   }

   public ModMetadata getFabricModMetadata() {
      return this.parent.getFabricModMetadata();
   }

   public ModResourcePack createOverlay(String overlay) {
      return this.parent.createOverlay(overlay);
   }

   public void close() {
      this.parent.close();
   }
}
