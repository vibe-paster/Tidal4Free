package net.tidal.client.impl.module.combat;

import java.util.EnumSet;
import net.minecraft.entity.EntityType;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.ConfigGroup;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.impl.event.network.PlayerUpdateEvent;
import net.tidal.client.impl.module.combat.trap.TrapLayer;
import net.tidal.client.impl.module.combat.trap.TrapModule;
import net.tidal.client.impl.module.combat.trap.TrapSpec;
import net.tidal.eventbus.annotation.EventListener;

public class SelfTrapModule extends TrapModule {
   Config<Float> placeRange = (new NumberConfig.Builder("Range")).setMin(1.0F).setMax(6.0F).setDefaultValue(4.0F).setFormat("m").setDescription("Range to place blocks").build();
   Config<Boolean> extendFeet = (new BooleanConfig.Builder("ExtendFeet")).setDescription("Extends feet trap when being mined").setDefaultValue(false).build();
   Config<Boolean> extendBody = (new BooleanConfig.Builder("ExtendBody")).setDescription("Extends body trap when being mined").setDefaultValue(false).build();
   Config<Boolean> headConfig = (new BooleanConfig.Builder("CoverHead")).setDescription("Traps player head").setDefaultValue(false).build();
   Config<Boolean> instantReplace = (new BooleanConfig.Builder("Instant")).setDescription("Replaces instantly after mined").setDefaultValue(false).build();
   Config<Boolean> sequentialReplace = (new BooleanConfig.Builder("Sequential")).setDescription("Replaces instantly after explosions").setDefaultValue(false).build();
   Config<Boolean> attackSequential = (new BooleanConfig.Builder("Attack")).setDescription("Attacks crystals when they spawn").setVisible(() -> this.sequentialReplace.getValue()).setDefaultValue(false).build();
   Config<Void> replaceConfig;
   Config<Boolean> autoDisable;
   private double prevY;

   public SelfTrapModule() {
      super("SelfTrap", "Traps the player", GuiCategory.COMBAT);
      this.replaceConfig = (new ConfigGroup.Builder("Replace")).addAll(this.instantReplace, this.sequentialReplace, this.attackSequential).build();
      this.autoDisable = (new BooleanConfig.Builder("AutoDisable")).setDescription("Disables when player y-level changes").setDefaultValue(false).build();
   }

   public void onEnable() {
      if (!this.checkNull()) {
         this.prevY = mc.player.method_23318();
      }

   }

   @EventListener
   public void onPlayerUpdate(PlayerUpdateEvent.Pre event) {
      if (!this.checkNull()) {
         double dy = mc.player.method_23318() - this.prevY;
         if (!(Boolean)this.autoDisable.getValue() || !(dy > (double)0.5F) && !(dy < (double)-1.5F)) {
            int obbySlot = this.findBestObbySlot();
            if (obbySlot != -1) {
               Box playerBox = mc.player.method_5829();
               Box boundingBox = playerBox.withMinY((double)Math.round(playerBox.minY)).shrink(0.01, 0.1, 0.01);
               TrapSpec trapSpec = TrapSpec.builder().layers(this.getLayers()).extendFeet((Boolean)this.extendFeet.getValue()).extendBody((Boolean)this.extendBody.getValue()).build();
               this.trapPos.calcTrap(boundingBox, trapSpec);
               this.createPlacementsFromPositions(this.getCurrentObbyBlock(), this.trapPos.getTrapPositions(), (double)(Float)this.placeRange.getValue());
               if (!this.placements.isEmpty() && Managers.INTERACT.startPlacement(obbySlot)) {
                  for(BlockPos placement : this.placements) {
                     this.placeObby(placement);
                  }

                  Managers.INTERACT.endPlacement();
               }
            }
         } else {
            this.disable();
         }
      }
   }

   @EventListener
   public void onPacketInbound(PacketEvent.Inbound event) {
      if (!this.checkNull()) {
         Packet blockPos = event.getPacket();
         if (blockPos instanceof BlockUpdateS2CPacket) {
            BlockUpdateS2CPacket packet = (BlockUpdateS2CPacket)blockPos;
            if (packet.getState().method_26215() && (Boolean)this.instantReplace.getValue()) {
               BlockPos blockPos = packet.getPos();
               if (this.trapPos.getTrapPositions().contains(blockPos)) {
                  this.runSingleObbyPlacement(blockPos);
               }

               return;
            }
         }

         blockPos = event.getPacket();
         if (blockPos instanceof EntitySpawnS2CPacket) {
            EntitySpawnS2CPacket packet = (EntitySpawnS2CPacket)blockPos;
            if (packet.getEntityType() == EntityType.END_CRYSTAL && (Boolean)this.sequentialReplace.getValue()) {
               BlockPos blockPos = BlockPos.ofFloored(packet.getX(), packet.getY(), packet.getZ());
               if (!this.trapPos.getTrapPositions().contains(blockPos)) {
                  return;
               }

               if ((Boolean)this.attackSequential.getValue()) {
                  this.sendAttackPacketsInternal(packet.getEntityId(), false, Hand.MAIN_HAND);
               }

               this.runSingleObbyPlacement(blockPos);
            }
         }

      }
   }

   public EnumSet<TrapLayer> getLayers() {
      EnumSet<TrapLayer> layers = EnumSet.of(TrapLayer.FEET, TrapLayer.BODY);
      if ((Boolean)this.headConfig.getValue()) {
         layers.add(TrapLayer.CEILING);
      }

      return layers;
   }
}
