package net.tidal.client.impl.imixin;

@IMixin
public interface IMinecraftClient {
   void hookDoItemUse();

   int getItemUseCooldown();

   void setItemUseCooldown(int var1);
}
