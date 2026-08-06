package net.tidal.client.impl.module.client;

import lombok.Generated;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.module.Concurrent;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.event.network.RotationUpdateEvent;
import net.tidal.client.impl.rotation.Rotation;
import net.tidal.eventbus.annotation.EventListener;

public class RotationsModule extends Concurrent {
   public static RotationsModule INSTANCE;
   Config<Boolean> renderRotationsConfig = (new BooleanConfig.Builder("ShowRotations")).setDescription("Renders the serverside rotations").setDefaultValue(true).build();
   Config<Boolean> noServerRotate = (new BooleanConfig.Builder("NoRotate")).setDescription("Prevents the server from forcing rotations").setDefaultValue(false).build();
   Config<Boolean> raycastFixConfig = (new BooleanConfig.Builder("Raytrace")).setDescription("Uses server rotations when raytracing crosshair").setDefaultValue(false).build();
   Config<MoveFix> moveFixConfig;
   Config<Boolean> fixTravel;
   Config<Boolean> normalizeMovement;
   Config<Boolean> gcdFixConfig;
   Config<Boolean> itemFixConfig;
   Config<Boolean> tickSyncConfig;
   Config<Boolean> lookSyncConfig;
   private Rotation clientRotations;

   public RotationsModule() {
      super("Rotations", "Manages client rotations", GuiCategory.CLIENT);
      this.moveFixConfig = (new EnumConfig.Builder<MoveFix>("MovementFix")).setValues(RotationsModule.MoveFix.values()).setDescription("Applies movement corrections when rotating").setDefaultValue(RotationsModule.MoveFix.OFF).build();
      this.fixTravel = (new BooleanConfig.Builder("FixInAir")).setVisibilityDependant(true).setDescription("Fixes the movement while in the air").setVisible(() -> this.moveFixConfig.getValue() != RotationsModule.MoveFix.OFF).setDefaultValue(false).build();
      this.normalizeMovement = (new BooleanConfig.Builder("Normalize")).setDescription("Normalizes the movement vector").setVisible(() -> this.moveFixConfig.getValue() != RotationsModule.MoveFix.OFF).setDefaultValue(false).build();
      this.gcdFixConfig = (new BooleanConfig.Builder("MouseSensFix")).setDescription("Corrects rotations based on mouse sensitivity").setVisible(() -> this.moveFixConfig.getValue() != RotationsModule.MoveFix.OFF).setDefaultValue(true).build();
      this.itemFixConfig = (new BooleanConfig.Builder("ItemUseFix")).setDescription("Fixes rotations when using items").setDefaultValue(false).build();
      this.tickSyncConfig = (new BooleanConfig.Builder("TickSync")).setDescription("Sends rotation packets every tick").setDefaultValue(false).build();
      this.lookSyncConfig = (new BooleanConfig.Builder("RotateSync")).setDescription("Sends rotation packets when player look changes").setDefaultValue(false).build();
      INSTANCE = this;
   }

   @EventListener
   public void onRotationUpdatePre(RotationUpdateEvent.Pre event) {
      if ((Boolean)this.noServerRotate.getValue() && !this.checkNull()) {
         this.clientRotations = new Rotation(mc.player);
      }

   }

   @EventListener
   public void onRotationUpdatePre(RotationUpdateEvent.PrePacket event) {
      if ((Boolean)this.noServerRotate.getValue() && !this.checkNull()) {
         this.clientRotations.applyToPlayer();
      }

   }

   @Generated
   public Config<Boolean> getRenderRotationsConfig() {
      return this.renderRotationsConfig;
   }

   @Generated
   public Config<Boolean> getNoServerRotate() {
      return this.noServerRotate;
   }

   @Generated
   public Config<Boolean> getRaycastFixConfig() {
      return this.raycastFixConfig;
   }

   @Generated
   public Config<MoveFix> getMoveFixConfig() {
      return this.moveFixConfig;
   }

   @Generated
   public Config<Boolean> getFixTravel() {
      return this.fixTravel;
   }

   @Generated
   public Config<Boolean> getNormalizeMovement() {
      return this.normalizeMovement;
   }

   @Generated
   public Config<Boolean> getGcdFixConfig() {
      return this.gcdFixConfig;
   }

   @Generated
   public Config<Boolean> getItemFixConfig() {
      return this.itemFixConfig;
   }

   @Generated
   public Config<Boolean> getTickSyncConfig() {
      return this.tickSyncConfig;
   }

   @Generated
   public Config<Boolean> getLookSyncConfig() {
      return this.lookSyncConfig;
   }

   @Generated
   public Rotation getClientRotations() {
      return this.clientRotations;
   }

   public static enum MoveFix {
      NORMAL,
      GRIM,
      OFF;

      // $FF: synthetic method
      private static MoveFix[] $values() {
         return new MoveFix[]{NORMAL, GRIM, OFF};
      }
   }
}
