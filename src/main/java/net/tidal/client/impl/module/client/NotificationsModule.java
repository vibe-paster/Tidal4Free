package net.tidal.client.impl.module.client;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import lombok.Generated;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Formatting;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.config.ToggleableConfigGroup;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.ModuleToggleEvent;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.combat.TotemPopEvent;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.network.EntitySpawnEvent;
import net.tidal.client.impl.module.hud.ArrayListHudModule;
import net.tidal.eventbus.annotation.EventListener;

public class NotificationsModule extends Toggleable {
   public static NotificationsModule INSTANCE;
   Config<Boolean> visualRangeJoin = (new BooleanConfig.Builder("Join")).setDescription("Notifies when a player enters visual range").setDefaultValue(true).build();
   Config<Boolean> visualRangeLeave = (new BooleanConfig.Builder("Leave")).setDescription("Notifies when a player leaves visual range").setDefaultValue(true).build();
   Config<Boolean> visualRangePlayers = (new BooleanConfig.Builder("Players")).setDescription("Notifies for players who aren't a tracked friend or enemy").setDefaultValue(true).build();
   Config<Boolean> visualRangeFriends = (new BooleanConfig.Builder("Friends")).setDescription("Notifies for friends entering/leaving visual range").setDefaultValue(true).build();
   Config<Boolean> visualRangeEnemies = (new BooleanConfig.Builder("Enemies")).setDescription("Notifies for tracked enemies entering/leaving visual range").setDefaultValue(true).build();
   Config<Boolean> enderPearls = (new BooleanConfig.Builder("EnderPearls")).setDescription("Notifies (and pings) when an ender pearl enters visual range").setDefaultValue(false).build();
   Config<Boolean> visualRangeSound = (new BooleanConfig.Builder("Sound")).setDescription("Plays a sound when a player enters visual range or an ender pearl is spotted").setDefaultValue(false).build();
   Config<NotificationSound> visualRangeSoundType;
   Config<Float> visualRangeVolume;
   Config<Boolean> visualRangeOnlyEnemies;
   Config<Boolean> visualRange;
   Config<Boolean> totemPopsSelf;
   Config<Boolean> totemPops;
   Config<Boolean> activeModule;
   private final Map<UUID, String> trackedPlayers;
   private boolean seeded;

   public NotificationsModule() {
      super("Notifications", "Notifies in chat about various client-observed events", GuiCategory.CLIENT);
      this.visualRangeSoundType = (new EnumConfig.Builder<NotificationSound>("SoundType")).setValues(NotificationsModule.NotificationSound.values()).setDefaultValue(NotificationsModule.NotificationSound.PLING).setVisible(() -> this.visualRangeSound.getValue()).setDescription("Which sound to ping with").build();
      this.visualRangeVolume = (new NumberConfig.Builder("Volume")).setMin(0.0F).setMax(1.0F).setDefaultValue(1.0F).setVisible(() -> this.visualRangeSound.getValue()).setDescription("Volume of the ping sound").build();
      this.visualRangeOnlyEnemies = (new BooleanConfig.Builder("OnlyEnemies")).setDescription("Only pings for tracked enemies - the chat message still shows for every category enabled above").setVisible(() -> this.visualRangeSound.getValue()).setDefaultValue(false).build();
      this.visualRange = (new ToggleableConfigGroup.Builder("VisualRange")).addAll(this.visualRangeJoin, this.visualRangeLeave, this.visualRangePlayers, this.visualRangeFriends, this.visualRangeEnemies, this.enderPearls, this.visualRangeSound, this.visualRangeSoundType, this.visualRangeVolume, this.visualRangeOnlyEnemies).setDefaultValue(false).setDescription("Notifies when a player enters or leaves visual range").build();
      this.totemPopsSelf = (new BooleanConfig.Builder("Self")).setDescription("Also notifies for your own totem pops").setDefaultValue(true).build();
      this.totemPops = (new ToggleableConfigGroup.Builder("TotemPops")).addAll(this.totemPopsSelf).setDefaultValue(false).setDescription("Notifies in chat whenever a totem pops").build();
      this.activeModule = (new ToggleableConfigGroup.Builder("Modules")).setDefaultValue(true).setDescription("Notifies in chat whenever any module is enabled or disabled").build();
      this.trackedPlayers = new HashMap();
      INSTANCE = this;
   }

   protected void onEnable() {
      this.trackedPlayers.clear();
      this.seeded = false;
   }

   protected void onDisable() {
      this.trackedPlayers.clear();
      this.seeded = false;
   }

   private void sendNotification(String message, int id) {
      this.sendClientMessageWithOptionalDeletion(message, id);
   }

   @EventListener
   public void onTick(TickEvent.Post event) {
      if (!this.checkNull()) {
         if ((Boolean)this.visualRange.getValue()) {
            Map<UUID, String> current = new HashMap();

            for(PlayerEntity player : mc.world.method_18456()) {
               if (player != mc.player) {
                  UUID uuid = player.method_5667();
                  String name = player.getGameProfile().getName();
                  current.put(uuid, name);
                  if (this.seeded && !this.trackedPlayers.containsKey(uuid)) {
                     this.announceVisualRange(name, uuid, true);
                  }
               }
            }

            if (this.seeded) {
               for(Map.Entry<UUID, String> entry : this.trackedPlayers.entrySet()) {
                  if (!current.containsKey(entry.getKey())) {
                     this.announceVisualRange((String)entry.getValue(), (UUID)entry.getKey(), false);
                  }
               }
            }

            this.trackedPlayers.clear();
            this.trackedPlayers.putAll(current);
            this.seeded = true;
         }
      }
   }

   private void announceVisualRange(String name, UUID uuid, boolean entered) {
      if ((!entered || (Boolean)this.visualRangeJoin.getValue()) && (entered || (Boolean)this.visualRangeLeave.getValue())) {
         boolean friend = Managers.SOCIAL.isFriend(name);
         boolean enemy = !friend && Managers.SOCIAL.isEnemy(name);
         boolean stranger = !friend && !enemy;
         if ((!friend || (Boolean)this.visualRangeFriends.getValue()) && (!enemy || (Boolean)this.visualRangeEnemies.getValue()) && (!stranger || (Boolean)this.visualRangePlayers.getValue())) {
            Formatting sign = entered ? Formatting.GREEN : Formatting.RED;
            String action = entered ? "entered" : "left";
            String var10000 = String.valueOf(sign);
            String coloredName = var10000 + name + String.valueOf(Formatting.WHITE);
            String message = friend ? "My friend " + coloredName + " has " + action + " visual range." : coloredName + " has " + action + " visual range";
            this.sendNotification(message, uuid.hashCode());
            if (entered && (!(Boolean)this.visualRangeOnlyEnemies.getValue() || enemy)) {
               this.playPing();
            }

         }
      }
   }

   @EventListener
   public void onTotemPop(TotemPopEvent event) {
      if (!this.checkNull() && (Boolean)this.totemPops.getValue()) {
         boolean self = event.getEntity() == mc.player;
         if (!self || (Boolean)this.totemPopsSelf.getValue()) {
            String name = self ? "You" : event.getEntity().method_5477().getString();
            String verb = self ? " have" : " has";
            String noun = event.getPops() == 1 ? " totem." : " totems.";
            String message = name + verb + " popped " + event.getPops() + noun;
            this.sendNotification(message, ("totem-" + String.valueOf(event.getEntity().method_5667())).hashCode());
         }
      }
   }

   @EventListener
   public void onEntitySpawn(EntitySpawnEvent event) {
      if (!this.checkNull() && (Boolean)this.visualRange.getValue() && (Boolean)this.enderPearls.getValue() && event.getType() == EntityType.ENDER_PEARL) {
         String message = "Ender Pearl entered visual range at %d, %d, %d".formatted((int)event.getPos().x, (int)event.getPos().y, (int)event.getPos().z);
         this.sendNotification(message, event.getEntityId());
         this.playPing();
      }
   }

   private void playPing() {
      if ((Boolean)this.visualRangeSound.getValue()) {
         mc.getSoundManager().play(PositionedSoundInstance.master(((NotificationSound)this.visualRangeSoundType.getValue()).getSound(), 1.0F, (Float)this.visualRangeVolume.getValue()));
      }
   }

   @EventListener
   public void onModuleToggle(ModuleToggleEvent event) {
      if (!this.checkNull() && (Boolean)this.activeModule.getValue()) {
         if (!ArrayListHudModule.INSTANCE.isBoundOnly() || ArrayListHudModule.INSTANCE.isBound(event.getModule())) {
            Formatting sign = event.isEnabled() ? Formatting.GREEN : Formatting.RED;
            String moduleName = event.getModule().getName();
            String message = String.valueOf(sign) + moduleName + String.valueOf(Formatting.GRAY) + (event.isEnabled() ? " enabled" : " disabled");
            this.sendNotification(message, event.getModule().hashCode());
         }
      }
   }

   private static enum NotificationSound {
      PLING((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_PLING.comp_349()),
      BELL(SoundEvents.BLOCK_BELL_USE),
      EXPERIENCE(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP),
      CLICK((SoundEvent)SoundEvents.UI_BUTTON_CLICK.comp_349()),
      LEVEL_UP(SoundEvents.ENTITY_PLAYER_LEVELUP);

      private final SoundEvent sound;

      @Generated
      public SoundEvent getSound() {
         return this.sound;
      }

      @Generated
      private NotificationSound(final SoundEvent sound) {
         this.sound = sound;
      }

      // $FF: synthetic method
      private static NotificationSound[] $values() {
         return new NotificationSound[]{PLING, BELL, EXPERIENCE, CLICK, LEVEL_UP};
      }
   }
}
