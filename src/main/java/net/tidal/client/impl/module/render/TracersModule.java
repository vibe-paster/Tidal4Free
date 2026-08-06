package net.tidal.client.impl.module.render;

import java.awt.Color;
import java.util.Optional;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.ColorConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.render.RenderWorldEvent;
import net.tidal.client.impl.imixin.ICamera;
import net.tidal.client.impl.module.client.SocialsModule;
import net.tidal.client.impl.render.Interpolation;
import net.tidal.client.util.entity.EntityUtil;
import net.tidal.eventbus.annotation.EventListener;

public class TracersModule extends Toggleable {
   Config<Boolean> onscreenConfig = (new BooleanConfig.Builder("OnScreen")).setDescription("Shows tracers for visible entities").setDefaultValue(false).build();
   Config<Boolean> playersConfig = (new BooleanConfig.Builder("Players")).setDescription("Draws a line to other players").setDefaultValue(true).build();
   Config<Color> playerColor = (new ColorConfig.Builder("PlayersColor")).setGlobalColor().setDescription("The color for players").setVisible(() -> this.playersConfig.getValue()).build();
   Config<Boolean> passiveConfig = (new BooleanConfig.Builder("Passive")).setDescription("Draws a line to passives").setDefaultValue(true).build();
   Config<Color> passivesColor = (new ColorConfig.Builder("PassivesColor")).setGlobalColor().setDescription("The color for passives").setVisible(() -> this.passiveConfig.getValue()).build();
   Config<Boolean> hostilesConfig = (new BooleanConfig.Builder("Hostiles")).setDescription("Draws a line to hostiles").setDefaultValue(true).build();
   Config<Color> hostilesColor = (new ColorConfig.Builder("HostilesColor")).setGlobalColor().setDescription("The color for hostiles").setVisible(() -> this.hostilesConfig.getValue()).build();
   Config<Boolean> crystalsConfig = (new BooleanConfig.Builder("Crystals")).setDescription("Draws a line to crystals").setDefaultValue(true).build();
   Config<Color> crystalsColor = (new ColorConfig.Builder("CrystalsColor")).setGlobalColor().setDescription("The color for crystals").setVisible(() -> this.crystalsConfig.getValue()).build();
   Config<Boolean> itemsConfig = (new BooleanConfig.Builder("Items")).setDescription("Draws a line to items").setDefaultValue(true).build();
   Config<Color> itemsColor = (new ColorConfig.Builder("ItemsColor")).setGlobalColor().setDescription("The color for items").setVisible(() -> this.itemsConfig.getValue()).build();

   public TracersModule() {
      super("Tracers", "Draws a line to nearby entities", GuiCategory.RENDER);
   }

   @EventListener
   public void onRenderWorld(RenderWorldEvent.Post event) {
      if (mc.getCameraEntity() != null) {
         Entity var3 = mc.getCameraEntity();
         if (var3 instanceof PlayerEntity) {
            PlayerEntity playerEntity = (PlayerEntity)var3;
            if (!mc.options.hudHidden) {
               Camera camera = mc.gameRenderer.getCamera();
               Vec3d playerPos = Interpolation.getRenderPosition(playerEntity, event.getTickDelta());
               double eyeHeight = (double)MathHelper.lerp(event.getTickDelta(), ((ICamera)camera).getLastCameraY(), ((ICamera)camera).getCameraY());
               double x1 = playerPos.method_10216();
               double y1 = playerPos.method_10214() + eyeHeight;
               double z1 = playerPos.method_10215();
               float pitch = playerEntity.method_36455();
               float yaw = playerEntity.method_36454();
               if (FreecamModule.INSTANCE.isEnabled()) {
                  Vec3d pos1 = FreecamModule.INSTANCE.getPosition();
                  Vec3d pos2 = Interpolation.getRenderPosition(pos1, FreecamModule.INSTANCE.getLastPosition(), event.getTickDelta());
                  x1 = pos1.x - pos2.x;
                  y1 = pos1.y - pos2.y;
                  z1 = pos1.z - pos2.z;
                  yaw = FreecamModule.INSTANCE.getYaw();
                  pitch = FreecamModule.INSTANCE.getPitch();
               }

               Vec3d pos = (new Vec3d((double)0.0F, (double)0.0F, (double)1.0F)).rotateX(-((float)Math.toRadians((double)pitch))).rotateY(-((float)Math.toRadians((double)yaw))).add(x1, y1, z1);

               for(Entity entity : mc.world.getEntities()) {
                  if (entity != null && entity.isAlive() && entity != mc.player && ((Boolean)this.onscreenConfig.getValue() || !Managers.RENDER.isVisible(entity.method_5829()))) {
                     Optional<Color> color = this.getTracerColor(entity);
                     if (color.isPresent()) {
                        Vec3d entityPos = Interpolation.getRenderPosition(entity, event.getTickDelta());
                        Managers.RENDER.renderLine(event.getMatrixStack(), pos, entityPos, ((Color)color.get()).getRGB());
                     }
                  }
               }

               return;
            }
         }
      }

   }

   private Optional<Color> getTracerColor(Entity entity) {
      if (entity instanceof PlayerEntity player) {
         if ((Boolean)this.playersConfig.getValue()) {
            return Optional.of(Managers.SOCIAL.isFriend((Entity)player) ? SocialsModule.INSTANCE.getFriendsColor() : (Color)this.playerColor.getValue());
         }
      }

      if (EntityUtil.isHostile(entity) && (Boolean)this.hostilesConfig.getValue()) {
         return Optional.of(this.hostilesColor.getValue());
      } else if (EntityUtil.isPassive(entity) && (Boolean)this.passiveConfig.getValue()) {
         return Optional.of(this.passivesColor.getValue());
      } else if (entity instanceof EndCrystalEntity && (Boolean)this.crystalsConfig.getValue()) {
         return Optional.of(this.crystalsColor.getValue());
      } else {
         return entity instanceof ItemEntity && (Boolean)this.itemsConfig.getValue() ? Optional.of(this.itemsColor.getValue()) : Optional.empty();
      }
   }
}
