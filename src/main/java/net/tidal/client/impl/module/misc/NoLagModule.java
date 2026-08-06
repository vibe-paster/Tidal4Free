package net.tidal.client.impl.module.misc;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundFromEntityS2CPacket;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.impl.event.render.entity.RenderItemFrameEvent;
import net.tidal.client.impl.event.world.WorldSkylightEvent;
import net.tidal.eventbus.annotation.EventListener;

public class NoLagModule extends Toggleable {
   Config<Boolean> noSkyLightLag = (new BooleanConfig.Builder("Skylight")).setDescription("Prevents lag from skylight updates").setDefaultValue(false).build();
   Config<Boolean> noItemFrameLag = (new BooleanConfig.Builder("ItemFrame")).setDescription("Prevents lag from item frames").setDefaultValue(false).build();
   Config<Boolean> noParticleLag = (new BooleanConfig.Builder("Particle")).setDescription("Prevents lag from particle entities").setDefaultValue(false).build();
   Config<Boolean> noSoundLag = (new BooleanConfig.Builder("Sound")).setDescription("Prevents lag from sounds in the world").setDefaultValue(false).build();
   private final Set<SoundEvent> equipSounds;

   public NoLagModule() {
      super("NoLag", "Prevents attempts to intentionally lag the game", GuiCategory.MISCELLANEOUS);
      this.equipSounds = new HashSet(Set.of((SoundEvent)SoundEvents.ITEM_ARMOR_EQUIP_GENERIC.value(), (SoundEvent)SoundEvents.ITEM_ARMOR_EQUIP_ELYTRA.value(), (SoundEvent)SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE.value(), (SoundEvent)SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND.value(), (SoundEvent)SoundEvents.ITEM_ARMOR_EQUIP_IRON.value(), (SoundEvent)SoundEvents.ITEM_ARMOR_EQUIP_GOLD.value(), (SoundEvent)SoundEvents.ITEM_ARMOR_EQUIP_CHAIN.value(), (SoundEvent)SoundEvents.ITEM_ARMOR_EQUIP_LEATHER.value()));
   }

   @EventListener
   public void onRenderSkylight(WorldSkylightEvent event) {
      if ((Boolean)this.noSkyLightLag.getValue()) {
         event.cancel();
      }

   }

   @EventListener
   public void onRenderItemFrame(RenderItemFrameEvent event) {
      if ((Boolean)this.noItemFrameLag.getValue()) {
         event.cancel();
      }

   }

   @EventListener
   public void onPacketInbound(PacketEvent.Inbound event) {
      if ((Boolean)this.noSoundLag.getValue()) {
         Packet var4 = event.getPacket();
         if (var4 instanceof PlaySoundFromEntityS2CPacket) {
            PlaySoundFromEntityS2CPacket packet = (PlaySoundFromEntityS2CPacket)var4;
            if (this.equipSounds.contains(packet.getSound().value())) {
               event.cancel();
               return;
            }
         }
      }

      if ((Boolean)this.noParticleLag.getValue()) {
         Packet var5 = event.getPacket();
         if (var5 instanceof ParticleS2CPacket) {
            ParticleS2CPacket packet = (ParticleS2CPacket)var5;
            if (packet.getCount() > 512) {
               event.cancel();
            }
         }
      }

   }
}
