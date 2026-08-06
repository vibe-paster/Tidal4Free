package net.tidal.client.mixin.entity.projectile;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({FireworkRocketEntity.class})
public interface AccessorFireworkRocketEntity {
   @Accessor("shooter")
   LivingEntity getShooter();
}
