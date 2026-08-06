package net.tidal.client.mixin.gui.screen;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.gui.screen.ChatInputSuggestor;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.command.CommandSource;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.command.CommandManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ChatInputSuggestor.class})
public abstract class MixinChatInputSuggestor {
   @Shadow
   private ParseResults<CommandSource> field_21610;
   @Shadow
   @Final
   TextFieldWidget field_21599;
   @Shadow
   boolean field_21614;
   @Shadow
   private ChatInputSuggestor.SuggestionWindow field_21612;
   @Shadow
   private CompletableFuture<Suggestions> field_21611;

   @Shadow
   protected abstract void method_23937();

   @Inject(
      method = {"refresh"},
      at = {@At(
   value = "INVOKE",
   target = "Lcom/mojang/brigadier/StringReader;canRead()Z",
   remap = false
)},
      cancellable = true
   )
   private void hookRefresh(CallbackInfo ci, @Local StringReader stringReader) {
      CommandManager commandManager = Managers.COMMANDS;
      if (stringReader.getString().startsWith(commandManager.getChatPrefix(), stringReader.getCursor())) {
         stringReader.setCursor(stringReader.getCursor() + 1);
         if (this.field_21610 == null) {
            this.field_21610 = commandManager.getDispatcher().parse(stringReader, commandManager.getSource());
         }

         int cursor = this.field_21599.getCursor();
         if (cursor >= 1 && (this.field_21612 == null || !this.field_21614)) {
            this.field_21611 = commandManager.getDispatcher().getCompletionSuggestions(this.field_21610, cursor);
            this.field_21611.thenRun(() -> {
               if (this.field_21611.isDone()) {
                  this.method_23937();
               }

            });
         }

         ci.cancel();
      }

   }
}
