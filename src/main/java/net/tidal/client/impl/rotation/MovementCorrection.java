package net.tidal.client.impl.rotation;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.tidal.client.impl.module.client.RotationsModule;

public class MovementCorrection {
   private final RotationsModule rotationConfig;

   public MovementCorrection() {
      this.rotationConfig = RotationsModule.INSTANCE;
   }

   public Vec2f correctMovement(float deltaYaw, float forward, float sideways) {
      float delta = deltaYaw * ((float)Math.PI / 180F);
      float cos = MathHelper.cos(delta);
      float sin = MathHelper.sin(delta);
      float f = forward * cos + sideways * sin;
      float g = sideways * cos - forward * sin;
      if (this.rotationConfig.getMoveFixConfig().getValue() == RotationsModule.MoveFix.NORMAL) {
         f = (float)Math.round(f);
         g = (float)Math.round(g);
      }

      Vec2f vec2f = new Vec2f(g, f);
      return (Boolean)this.rotationConfig.getNormalizeMovement().getValue() ? vec2f.normalize() : vec2f;
   }
}
