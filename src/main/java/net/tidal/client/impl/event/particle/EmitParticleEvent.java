package net.tidal.client.impl.event.particle;

import lombok.Generated;
import net.minecraft.particle.ParticleEffect;
import net.tidal.eventbus.Event;
import net.tidal.eventbus.annotation.Cancelable;

@Cancelable
public class EmitParticleEvent extends Event {
   private final ParticleEffect effect;
   private int maxTicks;
   private int maxCount;

   @Generated
   public EmitParticleEvent(ParticleEffect effect) {
      this.effect = effect;
   }

   @Generated
   public ParticleEffect getEffect() {
      return this.effect;
   }

   @Generated
   public int getMaxTicks() {
      return this.maxTicks;
   }

   @Generated
   public int getMaxCount() {
      return this.maxCount;
   }

   @Generated
   public void setMaxTicks(int maxTicks) {
      this.maxTicks = maxTicks;
   }

   @Generated
   public void setMaxCount(int maxCount) {
      this.maxCount = maxCount;
   }
}
