package net.tidal.client.impl.file;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.resource.ResourcePackManager;
import net.minecraft.resource.ResourcePackProfile;
import net.minecraft.util.Identifier;
import net.tidal.client.api.GenericFeature;

public class ResourceManager extends GenericFeature {
   public ResourceManager() {
      super("Resource Packs");
      this.loadResourcePack("lava", ResourcePackActivationType.DEFAULT_ENABLED);
   }

   public void loadResourcePack(String packName, ResourcePackActivationType type) {
      ModContainer container = (ModContainer)FabricLoader.getInstance().getModContainer("tidal").orElseThrow(() -> new IllegalStateException("Missing mod container: tidal"));
      ResourceManagerHelper.registerBuiltinResourcePack(Identifier.of("tidal", packName), container, type);
   }

   public void toggleResourcePack(String packName, boolean enable) {
      mc.execute(() -> {
         ResourcePackManager resourcePackManager = mc.getResourcePackManager();
         Set<String> enabled = (Set)resourcePackManager.getEnabledProfiles().stream().map((p) -> p.getDisplayName().getString()).collect(Collectors.toCollection(LinkedHashSet::new));
         if (enable) {
            ResourcePackProfile profile = resourcePackManager.getProfile(packName);
            if (profile == null) {
               return;
            }

            enabled.add(packName);
         } else {
            enabled.remove(packName);
         }

         resourcePackManager.setEnabledProfiles(List.copyOf(enabled));
         mc.options.write();
         mc.reloadResources();
      });
   }
}
