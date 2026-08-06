package net.tidal.client.impl.module.impl;

import java.util.Objects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.ListeningToggleable;
import net.tidal.client.util.entity.EntityUtil;

public class TargetingModule extends ListeningToggleable {
   public Config<Boolean> targetPlayers = (new BooleanConfig.Builder("Players")).setDescription("Target Players").setDefaultValue(true).build();
   public Config<Boolean> targetHostiles = (new BooleanConfig.Builder("Hostiles")).setDescription("Target Hostiles").setDefaultValue(false).build();
   public Config<Boolean> targetPassives = (new BooleanConfig.Builder("Passives")).setDescription("Target Passives").setDefaultValue(false).build();

   public TargetingModule(String name, String description, GuiCategory category) {
      super(name, description, category);
   }

   public TargetingModule(String name, String[] nameAliases, String description, GuiCategory category) {
      super(name, nameAliases, description, category);
   }

   public boolean isValid(EntityType<?> entityType) {
      return entityType == EntityType.PLAYER && (Boolean)this.targetPlayers.getValue() || EntityUtil.isHostile(entityType) && (Boolean)this.targetHostiles.getValue() || EntityUtil.isPassive(entityType) && (Boolean)this.targetPassives.getValue();
   }

   public boolean isValid(Entity entity) {
      if (entity != null && entity != mc.player) {
         Objects.requireNonNull(entity);
         Entity var2 = entity;
         byte var3 = 0;

         while(true) {
            boolean var10000;
            //$FF: var3->value
            //0->net/minecraft/entity/player/PlayerEntity
            //1->net/minecraft/entity/mob/Monster
            switch (var2.typeSwitch<invokedynamic>(var2, var3)) {
               case 0:
                  PlayerEntity player = (PlayerEntity)var2;
                  if (!(Boolean)this.targetPlayers.getValue()) {
                     var3 = 1;
                     break;
                  }

                  var10000 = true;
                  return var10000;
               case 1:
                  Monster monster = (Monster)var2;
                  if (!(Boolean)this.targetHostiles.getValue()) {
                     var3 = 2;
                     break;
                  }

                  var10000 = true;
                  return var10000;
               default:
                  var10000 = entity instanceof AnimalEntity && (Boolean)this.targetPassives.getValue();
                  return var10000;
            }
         }
      } else {
         return false;
      }
   }
}
