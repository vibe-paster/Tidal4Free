package net.tidal.client.impl.module.impl;

import net.minecraft.entity.Entity;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.util.Hand;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.mixin.network.packet.c2s.AccessorPlayerInteractC2SPacket;

public class CombatModule extends TargetingModule {
   public CombatModule(String name, String description, GuiCategory category) {
      super(name, description, category);
   }

   public CombatModule(String name, String[] nameAliases, String description, GuiCategory category) {
      super(name, nameAliases, description, category);
   }

   public void sendAttackPackets(Entity entity, boolean swing) {
      this.sendAttackPacketsInternal(entity.method_5628(), swing, Hand.MAIN_HAND);
   }

   public void sendAttackPacketsInternal(int entityId, boolean swing, Hand hand) {
      boolean sneaking = mc.player.method_5715();
      this.sendPacket(AccessorPlayerInteractC2SPacket.invokeInit(entityId, sneaking, PlayerInteractEntityC2SPacket.ATTACK));
      if (swing) {
         mc.player.method_6104(hand);
      } else {
         this.sendPacket(new HandSwingC2SPacket(hand));
      }

   }
}
