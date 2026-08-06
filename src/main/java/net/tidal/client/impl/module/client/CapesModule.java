package net.tidal.client.impl.module.client;

import lombok.Generated;
import net.minecraft.entity.player.PlayerModelPart;
import net.minecraft.util.Identifier;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.imixin.IGameOptions;
import net.tidal.client.irc.CapeType;
import net.tidal.client.irc.user.OnlineUser;

public class CapesModule extends Toggleable {
   public static CapesModule INSTANCE;
   Config<CapeType> capeType;
   Config<Boolean> optifineCapes;
   private boolean prevCapes;

   public CapesModule() {
      super("Capes", "Shows client capes", GuiCategory.CLIENT);
      this.capeType = (new EnumConfig.Builder<CapeType>("Cape")).setValues(CapeType.values()).setDescription("The cape for the player").setDefaultValue(CapeType.BLACK).build();
      this.optifineCapes = (new BooleanConfig.Builder("Optifine")).setDescription("Shows optifine capes").setDefaultValue(true).build();
      INSTANCE = this;
      this.unregisterConfig(this.keybind);
   }

   public void onEnable() {
      if (mc.options != null) {
         this.prevCapes = ((IGameOptions)mc.options).getPlayerModelParts().contains(PlayerModelPart.CAPE);
         mc.options.setPlayerModelPart(PlayerModelPart.CAPE, true);
      }

   }

   public void onDisable() {
      if (mc.options == null) {
         mc.options.setPlayerModelPart(PlayerModelPart.CAPE, this.prevCapes);
      }

   }

   private Identifier getCapeIdentifier(OnlineUser onlineUser) {
      StringBuilder capePath = new StringBuilder("cape");
      switch (onlineUser.getCapeType()) {
         case WHITE -> capePath.append("/white_bg");
         case BLACK -> capePath.append("/black_bg");
      }

      switch (onlineUser.getUsertype()) {
         case RELEASE -> capePath.append("/white.png");
         case BETA -> capePath.append("/blue.png");
         case DEV -> capePath.append("/red.png");
      }

      return Identifier.of("tidal", capePath.toString());
   }

   @Generated
   public Config<CapeType> getCapeType() {
      return this.capeType;
   }

   @Generated
   public Config<Boolean> getOptifineCapes() {
      return this.optifineCapes;
   }

   @Generated
   public boolean isPrevCapes() {
      return this.prevCapes;
   }
}
