package net.tidal.client.impl.event.particle;

import lombok.Generated;
import net.minecraft.particle.ParticleType;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class ParticleEvent extends Event {
   private final ParticleType<?> particleType;

   @Generated
   public ParticleEvent(ParticleType<?> particleType) {
      this.particleType = particleType;
   }

   @Generated
   public ParticleType<?> getParticleType() {
      return this.particleType;
   }
}
