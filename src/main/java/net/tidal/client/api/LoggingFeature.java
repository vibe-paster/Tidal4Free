package net.tidal.client.api;

import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.tidal.client.impl.imixin.IChatHud;
import net.tidal.client.impl.module.client.ThemeModule;

public class LoggingFeature extends ListeningFeature {
   protected static String getRawPrefix() {
      return "[" + ThemeModule.INSTANCE.getBrandName() + "]";
   }

   protected static String getPrefix() {
      String var10000 = getRawPrefix();
      return "§g" + var10000 + String.valueOf(Formatting.RESET) + " ";
   }

   public LoggingFeature(String name) {
      super(name);
   }

   public LoggingFeature(String name, String[] nameAliases) {
      super(name, nameAliases);
   }

   protected void sendClientMessageWithOptionalDeletion(String message, int id) {
      this.sendChatMessageWithOptionalDeletion(getPrefix() + message, ThemeModule.INSTANCE.getPrimaryColor().getRGB(), id);
   }

   protected void sendClientChatMessage(String message) {
      this.sendChatMessage(getPrefix() + message, ThemeModule.INSTANCE.getPrimaryColor().getRGB());
   }

   protected void sendClientTextMessage(Text text) {
      this.sendChatText(Text.literal(getPrefix()).append(text), ThemeModule.INSTANCE.getPrimaryColor().getRGB());
   }

   protected void sendChatMessage(String message) {
      this.sendChatMessage(message, ThemeModule.INSTANCE.getPrimaryColor().getRGB());
   }

   protected void sendChatText(Text text) {
      this.sendChatText(text, ThemeModule.INSTANCE.getPrimaryColor().getRGB());
   }

   protected void sendSuccessChatMessage(String message) {
      String var10001 = getPrefix();
      this.sendChatMessage(var10001 + String.valueOf(Formatting.GREEN) + message, -16711936);
   }

   protected void sendErrorChatMessage(String message) {
      String var10001 = getPrefix();
      this.sendChatMessage(var10001 + String.valueOf(Formatting.RED) + message, -65536);
   }

   protected void sendChatMessage(String message, int color) {
      this.sendChatText(Text.of(message), color);
   }

   protected void sendChatText(Text text, int color) {
      this.runOnThread(() -> mc.inGameHud.getChatHud().addMessage(text, (MessageSignatureData)null, new MessageIndicator(color, (MessageIndicator.Icon)null, Text.empty(), "CLIENT")));
   }

   protected void sendChatMessageWithOptionalDeletion(String message, int color, int id) {
      this.runOnThread(() -> ((IChatHud)mc.inGameHud.getChatHud()).addMessage(Text.of(message), new MessageIndicator(color, (MessageIndicator.Icon)null, Text.empty(), "CLIENT"), id));
   }
}
