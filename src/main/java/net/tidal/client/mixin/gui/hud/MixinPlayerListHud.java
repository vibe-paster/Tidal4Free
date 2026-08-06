package net.tidal.client.mixin.gui.hud;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.scoreboard.ReadableScoreboardScore;
import net.minecraft.scoreboard.ScoreHolder;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardCriterion.RenderType;
import net.minecraft.scoreboard.number.NumberFormat;
import net.minecraft.scoreboard.number.StyledNumberFormat;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.tidal.client.impl.event.gui.hud.RenderPlayerListEvent;
import net.tidal.client.impl.module.misc.BetterTabModule;
import net.tidal.eventbus.EventBus;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({PlayerListHud.class})
public abstract class MixinPlayerListHud {
   @Shadow
   @Final
   private static Comparator<PlayerListEntry> field_2156;
   @Shadow
   @Final
   private MinecraftClient field_2155;
   @Shadow
   private @Nullable Text field_2153;
   @Shadow
   private @Nullable Text field_2154;

   @Shadow
   public abstract Text method_1918(PlayerListEntry var1);

   @Shadow
   protected abstract List<PlayerListEntry> method_48213();

   @Inject(
      method = {"collectPlayerEntries"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void hookCollectEntries(CallbackInfoReturnable<List<PlayerListEntry>> cir) {
      RenderPlayerListEvent.Collect event = new RenderPlayerListEvent.Collect();
      EventBus.INSTANCE.dispatch(event);
      if (event.isCanceled()) {
         cir.cancel();
         cir.setReturnValue(event.getPlayers());
      }

   }

   @ModifyConstant(
      method = {"render(Lnet/minecraft/client/gui/DrawContext;ILnet/minecraft/scoreboard/Scoreboard;Lnet/minecraft/scoreboard/ScoreboardObjective;)V"},
      constant = {@Constant(
   intValue = 20
)}
   )
   private int hookRender(int constant) {
      return BetterTabModule.INSTANCE.isEnabled() ? (Integer)BetterTabModule.INSTANCE.getPlayerColumns().getValue() : constant;
   }

   @Inject(
      method = {"render(Lnet/minecraft/client/gui/DrawContext;ILnet/minecraft/scoreboard/Scoreboard;Lnet/minecraft/scoreboard/ScoreboardObjective;)V"},
      at = {@At("HEAD")}
   )
   private void hookRender$Pre(DrawContext context, int scaledWindowWidth, Scoreboard scoreboard, ScoreboardObjective objective, CallbackInfo ci) {
      List<PlayerListEntry> entries = this.method_48213();
      int n = entries.size();
      int rows = n;

      int cols;
      for(cols = 1; rows > 20; rows = (n + cols - 1) / cols) {
         ++cols;
      }

      int spaceW = this.field_2155.textRenderer.getWidth(" ");
      int nameW = 0;
      int extraW = 0;

      for(PlayerListEntry e : entries) {
         nameW = Math.max(nameW, this.field_2155.textRenderer.getWidth(this.method_1918(e)));
         if (objective != null) {
            ReadableScoreboardScore scoreboardScore = scoreboard.getScore(ScoreHolder.fromProfile(e.getProfile()), objective);
            if (objective.getRenderType() != RenderType.HEARTS) {
               NumberFormat format = objective.getNumberFormatOr(StyledNumberFormat.YELLOW);
               Text formatted = ReadableScoreboardScore.getFormattedScore(scoreboardScore, format);
               int w = formatted != null ? this.field_2155.textRenderer.getWidth(formatted) : 0;
               extraW = Math.max(extraW, w > 0 ? spaceW + w : 0);
            }
         }
      }

      boolean showHeads = this.field_2155.isInSingleplayer() || this.field_2155.getNetworkHandler().getConnection().isEncrypted();
      int q = objective == null ? 0 : (objective.getRenderType() == RenderType.HEARTS ? 90 : extraW);
      int colW = Math.min(cols * ((showHeads ? 9 : 0) + nameW + q + 13), scaledWindowWidth - 50) / cols;
      int listW = colW * cols + (cols - 1) * 5;
      int centerX = scaledWindowWidth / 2;
      int s = 10;
      int t = listW;
      TextRenderer tr = this.field_2155.textRenderer;
      Objects.requireNonNull(tr);
      int fontH = 9;
      int headerLines = 0;
      int footerLines = 0;
      if (this.field_2153 != null) {
         List<OrderedText> wrapped = tr.wrapLines(this.field_2153, scaledWindowWidth - 50);
         headerLines = wrapped.size();

         for(OrderedText line : wrapped) {
            t = Math.max(t, tr.getWidth(line));
         }

         s += headerLines * fontH + 1;
      }

      int panelTop = s - 1;
      int panelBottom = s + rows * 9;
      if (this.field_2154 != null) {
         List<OrderedText> wrapped = tr.wrapLines(this.field_2154, scaledWindowWidth - 50);
         footerLines = wrapped.size();

         for(OrderedText line : wrapped) {
            t = Math.max(t, tr.getWidth(line));
         }
      }

      int x1 = centerX - t / 2 - 1;
      int x2 = centerX + t / 2 + 1;
      int y1 = headerLines > 0 ? 9 : panelTop;
      int y2;
      if (footerLines > 0) {
         int headerHeight = headerLines * fontH;
         int panelStartY = 10 + headerHeight + 1;
         int footerFillTop = panelStartY + rows * 9 + 1;
         y2 = footerFillTop + footerLines * fontH;
      } else {
         y2 = panelBottom;
      }

      RenderPlayerListEvent.Pre event = new RenderPlayerListEvent.Pre(context, x1, y1, x2, y2);
      EventBus.INSTANCE.dispatch(event);
   }

   @Inject(
      method = {"render"},
      at = {@At("RETURN")}
   )
   private void hookRender$Post(DrawContext context, int scaledWindowWidth, Scoreboard scoreboard, ScoreboardObjective objective, CallbackInfo ci) {
      RenderPlayerListEvent.Post event = new RenderPlayerListEvent.Post(context);
      EventBus.INSTANCE.dispatch(event);
   }

   @Redirect(
      method = {"render"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;III)I"
)
   )
   private int hookRender$Text(DrawContext instance, TextRenderer textRenderer, Text text, int x, int y, int color) {
      RenderPlayerListEvent.DrawText event = new RenderPlayerListEvent.DrawText(text);
      EventBus.INSTANCE.dispatch(event);
      int c = event.isCanceled() ? event.getColor() : color;
      return instance.drawTextWithShadow(textRenderer, text, x, y, c);
   }
}
