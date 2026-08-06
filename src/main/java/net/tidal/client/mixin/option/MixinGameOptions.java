package net.tidal.client.mixin.option;

import com.mojang.serialization.Codec;
import java.io.File;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.entity.player.PlayerModelPart;
import net.minecraft.text.Text;
import net.tidal.client.impl.imixin.IGameOptions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({GameOptions.class})
public abstract class MixinGameOptions implements IGameOptions {
   @Mutable
   @Shadow
   @Final
   private SimpleOption<Integer> field_1826;

   @Accessor("enabledPlayerModelParts")
   public abstract Set<PlayerModelPart> getPlayerModelParts();

   @Inject(
      method = {"<init>"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/option/GameOptions;load()V",
   shift = Shift.BEFORE
)}
   )
   private void hookInit(MinecraftClient client, File optionsFile, CallbackInfo info) {
      this.field_1826 = new SimpleOption("options.fov", SimpleOption.emptyTooltip(), (optionText, value) -> {
         Text var10000;
         switch (value) {
            case 70 -> var10000 = GameOptions.getGenericValueText(optionText, Text.translatable("options.fov.min"));
            case 150 -> var10000 = GameOptions.getGenericValueText(optionText, Text.translatable("options.fov.max"));
            default -> var10000 = GameOptions.getGenericValueText(optionText, value);
         }

         return var10000;
      }, new SimpleOption.ValidatingIntSliderCallbacks(30, 150), Codec.DOUBLE.xmap((value) -> (int)(value * (double)40.0F + (double)70.0F), (value) -> ((double)value - (double)70.0F) / (double)40.0F), 70, (value) -> MinecraftClient.getInstance().worldRenderer.scheduleTerrainUpdate());
   }
}
