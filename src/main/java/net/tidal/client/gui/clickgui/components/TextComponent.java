package net.tidal.client.gui.clickgui.components;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Consumer;
import java.util.function.IntPredicate;
import java.util.function.Supplier;
import lombok.Generated;
import net.minecraft.client.gui.DrawContext;
import net.tidal.client.api.math.NanoTimer;
import net.tidal.client.api.math.Timer;
import net.tidal.client.gui.Mouse;
import net.tidal.client.gui.clickgui.ClickGuiScreen;
import net.tidal.client.gui.clickgui.Frame;
import net.tidal.client.impl.module.client.ClickGuiModule;
import net.tidal.client.impl.render.Theme;

public class TextComponent extends FrameComponent {
   private float typedX;
   private final Deque<Character> buffer;
   private boolean typing;
   private boolean showInsertionPoint;
   private final Timer timer;
   private final int mouseButton;
   private final Supplier<String> value;
   private final Consumer<String> setter;
   private final IntPredicate charFilter;

   public TextComponent(Frame frame, float x, float y, float frameWidth, float frameHeight, int mouseButton, IntPredicate charFilter, Supplier<String> value, Consumer<String> setter) {
      super(frame, x, y, frameWidth, frameHeight);
      this.buffer = new ArrayDeque();
      this.timer = new NanoTimer();
      this.mouseButton = mouseButton;
      this.charFilter = charFilter;
      this.value = value;
      this.setter = setter;
      this.collectToBuffer((String)value.get());
   }

   public TextComponent(Frame frame, float x, float y, float frameWidth, float frameHeight, int mouseButton, Supplier<String> value, Consumer<String> setter) {
      this(frame, x, y, frameWidth, frameHeight, mouseButton, (c) -> true, value, setter);
   }

   public void drawComponent(DrawContext context, float mouseX, float mouseY, float delta) {
      Theme theme = ClickGuiScreen.INSTANCE.getTheme();
      String buffer = this.bufferToString();
      String formattedText1 = buffer.isEmpty() ? this.getInsertionPoint(true) : buffer + this.getInsertionPoint(false);
      this.enableScissor(context, this.getX() + 3.0F, this.getY(), this.getX() + this.width, this.getY() + this.height);
      context.getMatrices().push();
      context.getMatrices().translate(-this.typedX, 0.0F, 0.0F);
      this.drawText(context, formattedText1, this.getX() + 3.0F, this.getY() + 4.0F, theme.getTextColor());
      context.getMatrices().pop();
      this.disableScissor(context);
   }

   public void cancelTyping() {
      this.typing = false;
   }

   public void mouseClicked(double mouseX, double mouseY, int button) {
      if (Mouse.isHovering(mouseX, mouseY, this.getX(), this.getY(), this.width, this.height) && button == this.mouseButton) {
         if (this.typing) {
            this.setter.accept(this.bufferToString());
         }

         this.typing = !this.typing;
      } else {
         this.typing = false;
      }

   }

   public void mouseReleased(double mouseX, double mouseY, int button) {
   }

   public void keyPressed(int keyCode, int scanCode, int modifiers) {
      if (this.typing) {
         switch (keyCode) {
            case 256:
               this.updateBuffer((String)this.value.get());
               this.typing = false;
               break;
            case 257:
               this.setter.accept(this.bufferToString());
               this.typing = false;
            case 258:
            default:
               break;
            case 259:
               if (!this.buffer.isEmpty()) {
                  this.buffer.removeLast();
                  this.updateScrolling();
               }
         }

      }
   }

   public void charTyped(char chr, int modifiers) {
      if (this.typing && this.charFilter.test(chr)) {
         this.buffer.addLast(chr);
         this.updateScrolling();
      }

   }

   private void updateScrolling() {
      float scale = ClickGuiModule.INSTANCE.getScale();
      int textW = this.getTextWidth(this.bufferToString());
      float componentWidth = this.width - 6.0F * scale;
      if ((float)textW - this.typedX > componentWidth) {
         this.typedX = (float)textW - componentWidth;
      } else if ((float)textW - this.typedX < componentWidth && this.typedX > 0.0F) {
         this.typedX = Math.max(0.0F, (float)textW - componentWidth);
      }

   }

   private void collectToBuffer(String text) {
      text.chars().filter(this.charFilter).forEach((c) -> this.buffer.addLast((char)c));
   }

   public void updateBuffer(String text) {
      this.buffer.clear();
      this.collectToBuffer(text);
      this.updateScrolling();
   }

   private String bufferToString() {
      StringBuilder sb = new StringBuilder(this.buffer.size());
      this.buffer.forEach((ch) -> sb.append(ch));
      return sb.toString();
   }

   private String getInsertionPoint(boolean style) {
      if (this.timer.hasPassed(250)) {
         this.showInsertionPoint = !this.showInsertionPoint;
         this.timer.reset();
      }

      if (this.showInsertionPoint && this.typing) {
         return style ? "|" : "_";
      } else {
         return "";
      }
   }

   @Generated
   public boolean isTyping() {
      return this.typing;
   }
}
