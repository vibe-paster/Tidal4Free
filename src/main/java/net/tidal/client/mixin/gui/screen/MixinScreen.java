package net.tidal.client.mixin.gui.screen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.tidal.client.impl.module.client.ClickGuiModule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Screen.class})
public abstract class MixinScreen {
   @Shadow
   protected MinecraftClient field_22787;
   @Shadow
   public int field_22789;
   @Shadow
   public int field_22790;

   @Shadow
   protected abstract <T extends Element & Drawable & Selectable> T method_37063(T var1);

   @Inject(
      method = {"keyPressed"},
      at = {@At("HEAD")}
   )
   private void hookKeyPressed(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
      if ((this instanceof TitleScreen || this instanceof MultiplayerScreen || this instanceof SelectWorldScreen) && keyCode == ClickGuiModule.INSTANCE.getKeybindMacro().getKeycode()) {
         ClickGuiModule.INSTANCE.enable();
      }

   }
}
