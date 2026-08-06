package net.tidal.client.impl.module.misc;

import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.sound.SoundEvents;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.impl.imixin.IMinecraftClient;
import net.tidal.eventbus.annotation.EventListener;

public class AutoFishModule extends Toggleable {
   Config<Boolean> inventoryConfig = (new BooleanConfig.Builder("Inventory")).setDescription("Allows you to fish while in the inventory").setDefaultValue(true).build();
   Config<Integer> castingDelay = (new NumberConfig.Builder("CastDelay")).setMin(10).setMax(25).setDefaultValue(15).setDescription("The delay between fishing rod cast").build();
   Config<Float> maxSoundRange = (new NumberConfig.Builder("MaxSoundDist")).setMin(0.1F).setMax(5.0F).setDefaultValue(2.0F).setDescription("The maximum distance from the splash sound").build();
   private boolean autoReel;
   private int autoReelTicks;
   private int autoCastTicks;

   public AutoFishModule() {
      super("AutoFish", "Automatically reels in your fishing rod", GuiCategory.MISCELLANEOUS);
   }

   @EventListener
   public void onPacketInbound(PacketEvent.Inbound event) {
      if (!this.checkNull() && mc.player.method_6047().getItem() == Items.FISHING_ROD) {
         Packet var3 = event.getPacket();
         if (var3 instanceof PlaySoundS2CPacket) {
            PlaySoundS2CPacket packet = (PlaySoundS2CPacket)var3;
            if (packet.getSound().value() == SoundEvents.ENTITY_FISHING_BOBBER_SPLASH) {
               FishingBobberEntity fishHook = mc.player.field_7513;
               if (fishHook == null || fishHook.getPlayerOwner() != mc.player) {
                  return;
               }

               double dist = fishHook.method_5649(packet.getX(), packet.getY(), packet.getZ());
               if (dist <= (double)(Float)this.maxSoundRange.getValue()) {
                  this.autoReel = true;
                  this.autoReelTicks = 4;
               }
            }
         }

      }
   }

   @EventListener
   public void onTick(TickEvent.Pre event) {
      if (!this.checkNull() && mc.player.method_6047().getItem() == Items.FISHING_ROD) {
         if (mc.currentScreen == null || mc.currentScreen instanceof ChatScreen || (Boolean)this.inventoryConfig.getValue()) {
            FishingBobberEntity fishHook = mc.player.field_7513;
            if ((fishHook == null || fishHook.getHookedEntity() != null) && this.autoCastTicks <= 0) {
               ((IMinecraftClient)mc).hookDoItemUse();
               this.autoCastTicks = (Integer)this.castingDelay.getValue();
            } else {
               if (this.autoReel) {
                  if (this.autoReelTicks <= 0) {
                     ((IMinecraftClient)mc).hookDoItemUse();
                     this.autoReel = false;
                     return;
                  }

                  --this.autoReelTicks;
               }

               --this.autoCastTicks;
            }
         }
      }
   }
}
