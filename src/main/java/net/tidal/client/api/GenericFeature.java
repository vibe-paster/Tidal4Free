package net.tidal.client.api;

import lombok.Generated;
import net.minecraft.client.MinecraftClient;

public class GenericFeature implements Identifiable {
   protected static final MinecraftClient mc = MinecraftClient.getInstance();
   private final String name;
   private final String[] nameAliases;

   public GenericFeature(String name) {
      this.name = name;
      this.nameAliases = new String[0];
   }

   public String getName() {
      return this.name;
   }

   public String[] getAliases() {
      return this.nameAliases;
   }

   public String getId() {
      return String.format("%s_feature", this.name);
   }

   protected boolean checkNull() {
      return mc.player == null || mc.world == null;
   }

   @Generated
   public GenericFeature(String name, String[] nameAliases) {
      this.name = name;
      this.nameAliases = nameAliases;
   }
}
