package net.tidal.client.mixin.option;

import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.tidal.client.impl.imixin.IKeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({KeyBinding.class})
public abstract class MixinKeyBinding implements IKeyBinding {
   @Accessor("boundKey")
   public abstract InputUtil.Key getBoundKey();
}
