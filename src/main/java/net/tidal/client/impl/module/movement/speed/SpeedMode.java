package net.tidal.client.impl.module.movement.speed;

import lombok.Generated;
import net.tidal.client.impl.module.movement.SpeedModule;

public enum SpeedMode {
   VANILLA(new Vanilla()),
   B_HOP(new BunnyHop()),
   STRAFE(new Strafe()),
   STRAFE_STRICT(new StrafeNCP());

   private final BaseSpeedFeature<SpeedModule> feature;

   private SpeedMode(BaseSpeedFeature<SpeedModule> feature) {
      this.feature = feature;
   }

   @Generated
   public BaseSpeedFeature<SpeedModule> getFeature() {
      return this.feature;
   }

   // $FF: synthetic method
   private static SpeedMode[] $values() {
      return new SpeedMode[]{VANILLA, B_HOP, STRAFE, STRAFE_STRICT};
   }
}
