package net.tidal.client.mixin.gui.hud;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.tidal.client.impl.event.gui.hud.ChatMessageEvent;
import net.tidal.client.impl.event.gui.hud.MessageIndicatorEvent;
import net.tidal.client.impl.event.gui.hud.RenderChatEvent;
import net.tidal.client.impl.imixin.IChatHud;
import net.tidal.client.impl.imixin.IChatHudLine;
import net.tidal.client.impl.imixin.IChatHudLineVisible;
import net.tidal.eventbus.EventBus;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ChatHud.class})
public abstract class MixinChatHud implements IChatHud {
   @Shadow
   @Final
   private List<ChatHudLine.Visible> field_2064;
   @Shadow
   @Final
   private List<ChatHudLine> field_2061;
   @Unique
   private ChatHudLine.Visible currentLine;
   @Unique
   private int messageId;

   @Shadow
   public abstract void method_44811(Text var1, @Nullable MessageSignatureData var2, @Nullable MessageIndicator var3);

   public void addMessage(Text message, MessageIndicator messageIndicator, int id) {
      this.messageId = id;
      this.method_44811(message, (MessageSignatureData)null, messageIndicator);
      this.messageId = 0;
   }

   public void removeMessage(int id) {
      this.removeMessagesWithId(id);
   }

   @Inject(
      method = {"render"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/gui/hud/ChatHudLine$Visible;addedTime()I"
)}
   )
   private void hookTimeAdded(CallbackInfo ci, @Local(ordinal = 13) int chatLineIndex) {
      try {
         this.currentLine = (ChatHudLine.Visible)this.field_2064.get(chatLineIndex);
      } catch (Exception var4) {
      }

   }

   @Redirect(
      method = {"render"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/OrderedText;III)I"
)
   )
   private int hookDrawText(DrawContext instance, TextRenderer textRenderer, OrderedText text, int x, int y, int color, @Local(ordinal = 15) int u) {
      RenderChatEvent.Text renderChatTextEvent = new RenderChatEvent.Text(this.currentLine, instance, text, x, y, color, u);
      EventBus.INSTANCE.dispatch(renderChatTextEvent);
      return renderChatTextEvent.isCanceled() ? 0 : instance.drawTextWithShadow(textRenderer, text, x, y, color);
   }

   @Redirect(
      method = {"addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V"},
      at = @At(
   value = "NEW",
   target = "(ILnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)Lnet/minecraft/client/gui/hud/ChatHudLine;"
)
   )
   private ChatHudLine hookInitChatLine(int creationTick, Text text, MessageSignatureData messageSignatureData, MessageIndicator messageIndicator) {
      ChatMessageEvent chatMessageEvent = new ChatMessageEvent(text);
      EventBus.INSTANCE.dispatch(chatMessageEvent);
      if (chatMessageEvent.isCanceled()) {
         text = chatMessageEvent.getText();
      }

      return new ChatHudLine(creationTick, text, messageSignatureData, messageIndicator);
   }

   @Inject(
      method = {"addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V"},
      at = {@At("HEAD")}
   )
   private void hookAddMessage(Text message, MessageSignatureData signatureData, MessageIndicator indicator, CallbackInfo ci) {
      if (this.messageId != 0) {
         this.removeMessagesWithId(this.messageId);
      }
   }

   @Unique
   private void removeMessagesWithId(int id) {
      this.field_2064.removeIf((msg) -> ((IChatHudLineVisible)msg).getId() == id);

      for(int i = this.field_2061.size() - 1; i > -1; --i) {
         if (((IChatHudLine)this.field_2061.get(i)).getId() == id) {
            this.field_2061.remove(i);
         }
      }

   }

   @Redirect(
      method = {"addVisibleMessage"},
      at = @At(
   value = "INVOKE",
   target = "Ljava/util/List;add(ILjava/lang/Object;)V"
)
   )
   private void hookAddVisibleMessage(List instance, int i, Object e) {
      ChatHudLine.Visible chatLine = (ChatHudLine.Visible)e;
      ChatMessageEvent.Visible event = new ChatMessageEvent.Visible(chatLine);
      EventBus.INSTANCE.dispatch(event);
      ((IChatHudLineVisible)e).setId(this.messageId);
      instance.add(0, e);
   }

   @ModifyExpressionValue(
      method = {"render"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/client/gui/hud/ChatHudLine$Visible;indicator()Lnet/minecraft/client/gui/hud/MessageIndicator;"
)}
   )
   private MessageIndicator hookRender(MessageIndicator original) {
      MessageIndicatorEvent signatureIndicatorEvent = new MessageIndicatorEvent();
      EventBus.INSTANCE.dispatch(signatureIndicatorEvent);
      return signatureIndicatorEvent.isCanceled() ? null : original;
   }
}
