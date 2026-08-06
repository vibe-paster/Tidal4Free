package net.tidal.client.impl.module.misc;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.font.FontManager;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.OpenScreenEvent;
import net.tidal.client.impl.event.gui.hud.ChatMessageEvent;
import net.tidal.client.impl.event.gui.hud.MessageIndicatorEvent;
import net.tidal.client.impl.event.gui.hud.RenderChatEvent;
import net.tidal.client.impl.module.client.FontModule;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Easing;
import net.tidal.client.impl.render.animation.Animation;
import net.tidal.eventbus.annotation.EventListener;

public class BetterChatModule extends Toggleable {
   public static BetterChatModule INSTANCE;
   Config<Boolean> animateConfig = (new BooleanConfig.Builder("Animate")).setDescription("Animates the chat hud").setDefaultValue(true).build();
   Config<Boolean> timestampConfig = (new BooleanConfig.Builder("Timestamp")).setDescription("Adds a timestamp to all messages in chat").setDefaultValue(false).build();
   Config<TimeFormat> timeFormat;
   Config<Integer> chatLength;
   Config<Boolean> noIndicator;
   Config<Boolean> saveHistory;
   private final Animation chatAnim;
   private final ConcurrentMap<ChatHudLine.Visible, Animation> chatLineAnims;

   public BetterChatModule() {
      super("BetterChat", "Improves in-game chat", GuiCategory.MISCELLANEOUS);
      this.timeFormat = (new EnumConfig.Builder<TimeFormat>("TimeFormat")).setValues(BetterChatModule.TimeFormat.values()).setDescription("Adds a timestamp to all messages in chat").setDefaultValue(BetterChatModule.TimeFormat.MERIDIEM_TIME).setVisible(() -> this.timestampConfig.getValue()).build();
      this.chatLength = (new NumberConfig.Builder("MaxLength")).setMin(100).setMax(1000).setDefaultValue(500).setDescription("The max number of rows in the chat").build();
      this.noIndicator = (new BooleanConfig.Builder("NoIndicator")).setDescription("Removes the message indicator").setDefaultValue(false).build();
      this.saveHistory = (new BooleanConfig.Builder("SaveHistory")).setDescription("Saves chat history when switching between worlds").setDefaultValue(false).build();
      this.chatAnim = new Animation(250.0F);
      this.chatLineAnims = new ConcurrentHashMap();
      INSTANCE = this;
   }

   @EventListener
   public void onRenderChatText(RenderChatEvent.Text event) {
      if (event.getChatLine() != null) {
         if ((Boolean)this.animateConfig.getValue() && this.chatLineAnims.containsKey(event.getChatLine())) {
            Animation anim = (Animation)this.chatLineAnims.get(event.getChatLine());
            anim.setState(true);
            boolean overrideFont = (Boolean)FontModule.INSTANCE.getOverrideChat().getValue();
            double factor = Easing.EXPO_IN_OUT.ease(anim.getFactor());
            int width = overrideFont ? FontManager.FONT_RENDERER.getStringWidth(event.getString()) : mc.textRenderer.getWidth(event.getText());
            int renderX = (int)((double)event.getX() - (double)width * ((double)1.0F - factor));
            int color = ColorUtil.withTransparency(-1, (float)event.getU() / 255.0F * (float)factor);
            event.cancel();
            if (overrideFont) {
               FontManager.FONT_RENDERER.drawStringWithShadow(event.getContext().getMatrices(), event.getString(), (double)renderX, (double)event.getY(), color);
            } else {
               event.getContext().drawTextWithShadow(mc.textRenderer, event.getText(), renderX, event.getY(), color);
            }
         }

      }
   }

   @EventListener
   public void onRenderChatBackground(RenderChatEvent.Background event) {
      if ((Boolean)this.animateConfig.getValue()) {
         float factor = (float)Easing.CIRC_IN_OUT.ease(this.chatAnim.getFactor());
         event.cancel();
         Managers.RENDER.drawRect(event.getContext(), (float)event.getX(), (float)event.getY(), (float)event.getWidth(), -12.0F * factor, event.getColor());
      }

   }

   @EventListener
   public void onChatMessage(ChatMessageEvent event) {
      String string = event.getText().getString();
      if (!string.contains(getRawPrefix())) {
         MutableText chatPrefix = Text.empty();
         if ((Boolean)this.timestampConfig.getValue()) {
            String time = LocalTime.now().format(DateTimeFormatter.ofPattern(this.timeFormat.getValue() == BetterChatModule.TimeFormat.MILITARY_TIME ? "k:mm" : "h:mm a", Locale.getDefault()));
            chatPrefix = Text.literal("§g<" + time + "> ");
         }

         event.cancel();
         event.setText(chatPrefix.append(event.getText()));
      }
   }

   @EventListener
   public void onChatLineAdd(ChatMessageEvent.Visible event) {
      this.chatLineAnims.put(event.getChatLine(), new Animation(400.0F));
   }

   @EventListener
   public void onMessageIndicator(MessageIndicatorEvent event) {
      if ((Boolean)this.noIndicator.getValue()) {
         event.cancel();
      }

   }

   @EventListener
   public void onChatOpen(OpenScreenEvent event) {
      if (event.getScreen() == null && this.chatAnim.getState()) {
         this.chatAnim.setState(false);
      } else if (event.getScreen() instanceof ChatScreen) {
         this.chatAnim.setState(true);
      }

   }

   public double getChatFactor() {
      return this.isEnabled() && (Boolean)this.animateConfig.getValue() ? Easing.SMOOTH_STEP.ease(this.chatAnim.getFactor()) : (double)1.0F;
   }

   public static enum TimeFormat {
      MILITARY_TIME,
      MERIDIEM_TIME;

      // $FF: synthetic method
      private static TimeFormat[] $values() {
         return new TimeFormat[]{MILITARY_TIME, MERIDIEM_TIME};
      }
   }
}
