package net.tidal.client.mixin.gui.screen;

import java.util.Objects;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import net.tidal.client.TidalMod;
import net.tidal.client.gui.titlescreen.TidalMenuScreen;
import net.tidal.client.impl.module.client.TitleScreenModule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({TitleScreen.class})
public abstract class MixinTitleScreen extends MixinScreen {
   @Shadow
   private long field_17772;
   @Shadow
   private boolean field_18222;

   @Inject(
      method = {"init"},
      at = {@At("RETURN")}
   )
   private void initHook(CallbackInfo info) {
      if (TitleScreenModule.INSTANCE.isEnabled()) {
         this.field_22787.setScreen(new TidalMenuScreen());
      }

   }

   @Inject(
      method = {"render"},
      at = {@At("TAIL")}
   )
   public void hookRender(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      float f = this.field_18222 ? (float)(Util.getMeasuringTimeMs() - this.field_17772) / 1000.0F : 1.0F;
      float g = this.field_18222 ? MathHelper.clamp(f - 1.0F, 0.0F, 1.0F) : 1.0F;
      int i = MathHelper.ceil(g * 255.0F) << 24;
      if ((i & -67108864) != 0) {
         TextRenderer var10001 = this.field_22787.textRenderer;
         String var10002 = TidalMod.getFormattedVersion();
         int var10004 = this.field_22790;
         Objects.requireNonNull(this.field_22787.textRenderer);
         context.drawTextWithShadow(var10001, var10002, 2, var10004 - 9 * 2 - 2, 16777215 | i);
      }
   }
}
