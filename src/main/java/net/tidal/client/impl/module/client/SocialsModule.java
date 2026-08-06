package net.tidal.client.impl.module.client;

import java.awt.Color;
import lombok.Generated;
import net.minecraft.entity.Entity;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.ColorConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.module.Concurrent;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.render.ColorUtil;

public class SocialsModule extends Concurrent {
   public static SocialsModule INSTANCE;
   Config<Boolean> friendsConfig = (new BooleanConfig.Builder("Friends")).setDescription("Won't target added friends").setDefaultValue(false).build();
   Config<Color> friendsColor = (new ColorConfig.Builder("FriendsColor")).setRgb(-10027009).setVisible(() -> this.friendsConfig.getValue()).setDescription("The color for friends in renders").build();
   Config<Color> enemyColor = (new ColorConfig.Builder("EnemiesColor")).setRgb(-59091).setDescription("The color for enemies in renders").build();

   public SocialsModule() {
      super("Socials", "Manages client socials", GuiCategory.CLIENT);
      INSTANCE = this;
   }

   public Color getFriendsColor() {
      return this.friendsColor.getValue();
   }

   public Color getEnemiesColor() {
      return this.enemyColor.getValue();
   }

   public Color getEntityColor(Entity entity, Color fallback) {
      return this.getEntityColor(entity.method_5477().getString(), fallback);
   }

   public Color getEntityColor(String name, Color fallback) {
      if (Managers.SOCIAL.isFriend(name)) {
         return new Color(ColorUtil.withTransparency(this.friendsColor.getValue(), (float)fallback.getAlpha() / 255.0F), true);
      } else {
         return Managers.SOCIAL.isEnemy(name) ? new Color(ColorUtil.withTransparency(this.enemyColor.getValue(), (float)fallback.getAlpha() / 255.0F), true) : fallback;
      }
   }

   @Generated
   public Config<Boolean> getFriendsConfig() {
      return this.friendsConfig;
   }

   @Generated
   public Config<Color> getEnemyColor() {
      return this.enemyColor;
   }
}
