package net.tidal.client.impl.module.misc;

import net.minecraft.network.packet.Packet;
import net.tidal.client.Tidal;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.ConfigGroup;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.WorldEvent;
import net.tidal.client.impl.network.NetworkHandler;
import net.tidal.eventbus.annotation.EventListener;

public class PacketSnifferModule extends Toggleable {
   Config<Boolean> logPacket = (new BooleanConfig.Builder("Log")).setDescription("Logs the packets in chat").setDefaultValue(true).build();
   Config<Boolean> logPacketSpam = (new BooleanConfig.Builder("PacketSpam")).setDescription("Detects and logs potential packet spam").setDefaultValue(true).build();
   Config<Boolean> cancelPacket = (new BooleanConfig.Builder("Cancel")).setDescription("Cancels the packets from sending/recieving").setDefaultValue(false).build();
   Config<Boolean> moveFullConfig = (new BooleanConfig.Builder("PlayerMoveFull")).setDescription("Logs PlayerMoveC2SPacket").setDefaultValue(false).build();
   Config<Boolean> moveLookConfig = (new BooleanConfig.Builder("PlayerMoveLook")).setDescription("Logs PlayerMoveC2SPacket").setDefaultValue(false).build();
   Config<Boolean> movePosConfig = (new BooleanConfig.Builder("PlayerMovePosition")).setDescription("Logs PlayerMoveC2SPacket").setDefaultValue(false).build();
   Config<Boolean> moveGroundConfig = (new BooleanConfig.Builder("PlayerMoveGround")).setDescription("Logs PlayerMoveC2SPacket").setDefaultValue(false).build();
   Config<Boolean> vehicleMoveConfig = (new BooleanConfig.Builder("VehicleMove")).setDescription("Logs VehicleMoveC2SPacket").setDefaultValue(false).build();
   Config<Boolean> playerActionConfig = (new BooleanConfig.Builder("PlayerAction")).setDescription("Logs PlayerActionC2SPacket").setDefaultValue(false).build();
   Config<Boolean> updateSlotConfig = (new BooleanConfig.Builder("UpdateSelectedSlot")).setDescription("Logs UpdateSelectedSlotC2SPacket").setDefaultValue(false).build();
   Config<Boolean> clickSlotConfig = (new BooleanConfig.Builder("ClickSlot")).setDescription("Logs ClickSlotC2SPacket").setDefaultValue(false).build();
   Config<Boolean> pickInventoryConfig = (new BooleanConfig.Builder("PickInventory")).setDescription("Logs PickFromInventoryC2SPacket").setDefaultValue(false).build();
   Config<Boolean> handSwingConfig = (new BooleanConfig.Builder("HandSwing")).setDescription("Logs HandSwingC2SPacket").setDefaultValue(false).build();
   Config<Boolean> interactEntityConfig = (new BooleanConfig.Builder("InteractEntity")).setDescription("Logs PlayerInteractEntityC2SPacket").setDefaultValue(false).build();
   Config<Boolean> interactBlockConfig = (new BooleanConfig.Builder("InteractBlock")).setDescription("Logs PlayerInteractBlockC2SPacket").setDefaultValue(false).build();
   Config<Boolean> interactItemConfig = (new BooleanConfig.Builder("InteractItem")).setDescription("Logs PlayerInteractItemC2SPacket").setDefaultValue(false).build();
   Config<Boolean> commandConfig = (new BooleanConfig.Builder("ClientCommand")).setDescription("Logs ClientCommandC2SPacket").setDefaultValue(false).build();
   Config<Boolean> statusConfig = (new BooleanConfig.Builder("ClientStatus")).setDescription("Logs ClientStatusC2SPacket").setDefaultValue(false).build();
   Config<Boolean> closeScreenConfig = (new BooleanConfig.Builder("CloseScreen")).setDescription("Logs CloseHandledScreenC2SPacket").setDefaultValue(false).build();
   Config<Boolean> teleportConfirmConfig = (new BooleanConfig.Builder("TeleportConfirm")).setDescription("Logs TeleportConfirmC2SPacket").setDefaultValue(false).build();
   Config<Boolean> pongConfig = (new BooleanConfig.Builder("Pong")).setDescription("Logs CommonPongC2SPacket").setDefaultValue(false).build();
   Config<Void> clientPacketGroup;
   Config<Boolean> positionLookConfig;
   Config<Boolean> velocityConfig;
   Config<Boolean> explosionConfig;
   Config<Boolean> trackerUpdateConfig;
   Config<Boolean> statusEffectConfig;
   Config<Boolean> entityStatusConfig;
   Config<Boolean> gameStateChangeConfig;
   Config<Boolean> abilitiesConfig;
   Config<Boolean> healthUpdateConfig;
   Config<Boolean> cameraEntityConfig;
   Config<Boolean> keepAliveConfig;
   Config<Boolean> simulationDistanceConfig;
   Config<Void> serverPacketGroup;

   public PacketSnifferModule() {
      super("PacketSniffer", new String[]{"PacketLogger"}, "Logs client packets", GuiCategory.MISCELLANEOUS);
      this.clientPacketGroup = (new ConfigGroup.Builder("Outgoing")).addAll(this.moveFullConfig, this.moveLookConfig, this.movePosConfig, this.moveGroundConfig, this.vehicleMoveConfig, this.playerActionConfig, this.updateSlotConfig, this.clickSlotConfig, this.pickInventoryConfig, this.handSwingConfig, this.interactEntityConfig, this.interactBlockConfig, this.interactItemConfig, this.commandConfig, this.statusConfig, this.closeScreenConfig, this.teleportConfirmConfig, this.pongConfig).build();
      this.positionLookConfig = (new BooleanConfig.Builder("PlayerPositionLook")).setDescription("Logs PlayerPositionLookS2CPacket").setDefaultValue(false).build();
      this.velocityConfig = (new BooleanConfig.Builder("EntityVelocityUpdate")).setDescription("Logs EntityVelocityUpdateS2CPacket").setDefaultValue(false).build();
      this.explosionConfig = (new BooleanConfig.Builder("Explosion")).setDescription("Logs ExplosionS2CPacket").setDefaultValue(false).build();
      this.trackerUpdateConfig = (new BooleanConfig.Builder("EntityTrackerUpdate")).setDescription("Logs EntityTrackerUpdateS2CPacket").setDefaultValue(false).build();
      this.statusEffectConfig = (new BooleanConfig.Builder("EntityStatusEffect")).setDescription("Logs EntityStatusEffectS2CPacket").setDefaultValue(false).build();
      this.entityStatusConfig = (new BooleanConfig.Builder("EntityStatus")).setDescription("Logs EntityStatusS2CPacket").setDefaultValue(false).build();
      this.gameStateChangeConfig = (new BooleanConfig.Builder("GameStateChange")).setDescription("Logs GameStateChangeS2CPacket").setDefaultValue(false).build();
      this.abilitiesConfig = (new BooleanConfig.Builder("PlayerAbilities")).setDescription("Logs PlayerAbilitiesS2CPacket").setDefaultValue(false).build();
      this.healthUpdateConfig = (new BooleanConfig.Builder("HealthUpdate")).setDescription("Logs HealthUpdateS2CPacket").setDefaultValue(false).build();
      this.cameraEntityConfig = (new BooleanConfig.Builder("SetCameraEntity")).setDescription("Logs SetCameraEntityS2CPacket").setDefaultValue(false).build();
      this.keepAliveConfig = (new BooleanConfig.Builder("KeepAlive")).setDescription("Logs KeepAliveS2CPacket").setDefaultValue(false).build();
      this.simulationDistanceConfig = (new BooleanConfig.Builder("SimulationDistance")).setDescription("Logs SimulationDistanceS2CPacket").setDefaultValue(false).build();
      this.serverPacketGroup = (new ConfigGroup.Builder("Incoming")).addAll(this.positionLookConfig, this.velocityConfig, this.explosionConfig, this.trackerUpdateConfig, this.statusEffectConfig, this.entityStatusConfig, this.gameStateChangeConfig, this.abilitiesConfig, this.healthUpdateConfig, this.cameraEntityConfig, this.keepAliveConfig, this.simulationDistanceConfig).build();
   }

   @EventListener
   public void onDisconnect(WorldEvent.Disconnect event) {
      if ((Boolean)this.logPacketSpam.getValue()) {
         StringBuilder log = new StringBuilder();

         for(NetworkHandler handler : Managers.NETWORK.getHandlers()) {
            long packets = Managers.NETWORK.getPacketsSent(handler);
            if (packets != 0L) {
               log.append(handler.getName()).append(": ").append(packets).append(", ");
            }
         }

         Tidal.info(log.toString());
      }
   }

   public String formatPacket(Packet<?> packet) {
      return null;
   }
}
