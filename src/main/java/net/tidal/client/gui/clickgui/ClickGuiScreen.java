package net.tidal.client.gui.clickgui;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import lombok.Generated;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.gui.Mouse;
import net.tidal.client.gui.clickgui.components.FrameComponent;
import net.tidal.client.gui.clickgui.components.TextComponent;
import net.tidal.client.gui.clickgui.config.KeyListenerComponent;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.module.client.ClickGuiModule;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Theme;
import net.tidal.client.impl.render.animation.Animation;

public class ClickGuiScreen extends Screen {
   public static ClickGuiScreen INSTANCE = new ClickGuiScreen();
   private final List<Frame> guiFrames = new ArrayList();
   private final Queue<GuiNotification> notifications = new ArrayDeque();
   private final Mouse mouse = new Mouse();
   private boolean draggingMouse;
   private String descriptionText;
   private boolean updateDescText;
   private final Animation descAnimation = new Animation(300.0F);

   protected ClickGuiScreen() {
      super(Text.of("Tidal-ClickGui"));
      float frameOffset = 15.0F;

      for(GuiCategory category : GuiCategory.values()) {
         if (!category.equals(GuiCategory.HUD)) {
            Frame frame = new GuiCategoryFrame(category, frameOffset, 15.0F, 120.0F, 17.0F);
            this.guiFrames.add(frame);
            frameOffset += frame.getWidth() + 4.0F;
         }
      }

   }

   public void method_25420(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
      if (this.field_22787.world == null) {
         this.method_57728(context, deltaTicks);
      }

   }

   public void method_25394(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
      this.updateDescText = false;
      float scale = ClickGuiModule.INSTANCE.getScale();
      int scaledMx = (int)((float)mouseX / scale);
      int scaledMy = (int)((float)mouseY / scale);
      Animation animation = ClickGuiModule.INSTANCE.getFadeAnimation();
      if (animation.getFactor() < 0.01 && !animation.getState()) {
         this.method_25419();
      }

      if (ClickGuiModule.INSTANCE.shouldDarken()) {
         int backgroundColor = ColorUtil.withTransparency(855638016, (float)animation.getFactor());
         context.fill(0, 0, context.getScaledWindowWidth(), context.getScaledWindowHeight(), backgroundColor);
      }

      if (this.field_22787.world != null && ClickGuiModule.INSTANCE.shouldBlur()) {
         int before = this.field_22787.options.getMenuBackgroundBlurrinessValue();
         this.field_22787.options.getMenuBackgroundBlurriness().setValue((int)((double)before * animation.getFactor()));
         this.method_57734();
         this.field_22787.options.getMenuBackgroundBlurriness().setValue(before);
      }

      if (this.descriptionText != null) {
         float width = Managers.RENDER.getTextWidth(this.descriptionText);
         Managers.RENDER.drawText(context.getMatrices(), this.descriptionText, (float)context.getScaledWindowWidth() - width - 2.0F, (float)(context.getScaledWindowHeight() - 16), ColorUtil.withTransparency(-1, (float)this.descAnimation.getFactor()));
      }

      GuiNotification notification = (GuiNotification)this.notifications.peek();
      if (notification != null) {
         if (notification.isExpired()) {
            this.notifications.remove(notification);
         } else {
            notification.render(context);
         }
      }

      MatrixStack matrixStack = context.getMatrices();
      matrixStack.push();
      matrixStack.scale(scale, scale, 1.0F);

      for(Frame frame : this.guiFrames) {
         if (this.mouse.isHovering(frame.getX(), frame.getY(), frame.getWidth(), frame.getTitleHeight()) && !this.draggingMouse && this.mouse.isLeftHeld()) {
            frame.setDragging(true);
            this.draggingMouse = true;
         }

         frame.drawComponent(context, (float)scaledMx, (float)scaledMy, deltaTicks);
      }

      matrixStack.pop();
      this.mouse.setLeftClicked(false);
      this.mouse.setRightClicked(false);
      this.mouse.setMouseX((float)scaledMx);
      this.mouse.setMouseY((float)scaledMy);
      if (!this.updateDescText) {
         this.descAnimation.setState(false);
      }
   }

   public boolean method_25402(double mouseX, double mouseY, int mouseButton) {
      if (mouseButton == 0) {
         this.mouse.setLeftClicked(true);
         this.mouse.setLeftHeld(true);
      } else if (mouseButton == 1) {
         this.mouse.setRightClicked(true);
         this.mouse.setRightHeld(true);
      }

      float scale = ClickGuiModule.INSTANCE.getScale();
      int scaledMx = (int)(mouseX / (double)scale);
      int scaledMy = (int)(mouseY / (double)scale);

      for(Frame frame : this.guiFrames) {
         for(FrameComponent component : frame.getAllComponents()) {
            if (component instanceof KeyListenerComponent keyListener) {
               if (!Mouse.isHovering((double)scaledMx, (double)scaledMy, keyListener.getTx(), keyListener.getTy(), keyListener.getWidth(), keyListener.getHeight())) {
                  keyListener.cancelListening();
               }
            }

            if (component instanceof TextComponent text) {
               if (!Mouse.isHovering((double)scaledMx, (double)scaledMy, text.getX(), text.getY(), text.getWidth(), text.getHeight())) {
                  text.cancelTyping();
               }
            }
         }
      }

      for(Frame frame : this.guiFrames) {
         frame.mouseClicked((double)scaledMx, (double)scaledMy, mouseButton);
      }

      return super.method_25402(mouseX, mouseY, mouseButton);
   }

   public boolean method_25406(double mouseX, double mouseY, int button) {
      if (button == 0) {
         this.mouse.setLeftHeld(false);
      } else if (button == 1) {
         this.mouse.setRightHeld(false);
      }

      float scale = ClickGuiModule.INSTANCE.getScale();
      int scaledMx = (int)(mouseX / (double)scale);
      int scaledMy = (int)(mouseY / (double)scale);

      for(Frame frame : this.guiFrames) {
         frame.setDragging(false);
         frame.mouseReleased((double)scaledMx, (double)scaledMy, button);
      }

      this.draggingMouse = false;
      return super.method_25406(mouseX, mouseY, button);
   }

   public boolean method_25401(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      for(Frame frame : this.guiFrames) {
         float scrolledY = (float)(verticalAmount * (double)ClickGuiModule.INSTANCE.getScrollSpeed());
         float y = frame.getY() + scrolledY;
         float minY = -frame.getComponentHeight();
         frame.setY(MathHelper.clamp(y, minY, scrolledY > 0.0F ? 15.0F : (float)Integer.MAX_VALUE));
      }

      return super.method_25401(mouseX, mouseY, horizontalAmount, verticalAmount);
   }

   public boolean method_25404(int keyCode, int scanCode, int modifiers) {
      boolean shouldCloseOnEsc = true;

      for(Frame frame : this.guiFrames) {
         Iterator var7 = frame.getAllComponents().iterator();

         label35: {
            while(true) {
               if (!var7.hasNext()) {
                  break label35;
               }

               FrameComponent component = (FrameComponent)var7.next();
               if (component instanceof KeyListenerComponent keyListener) {
                  if (keyListener.isListening()) {
                     break;
                  }
               }

               if (component instanceof TextComponent text) {
                  if (text.isTyping()) {
                     break;
                  }
               }
            }

            shouldCloseOnEsc = false;
         }

         frame.keyPressed(keyCode, scanCode, modifiers);
      }

      if (keyCode == 256 && shouldCloseOnEsc) {
         this.startClosing();
      }

      return super.method_25404(keyCode, scanCode, modifiers);
   }

   public boolean method_25400(char chr, int modifiers) {
      for(Frame frame : this.guiFrames) {
         frame.charTyped(chr, modifiers);
      }

      return super.method_25400(chr, modifiers);
   }

   public boolean method_25421() {
      return false;
   }

   public boolean method_25422() {
      return false;
   }

   public void method_25419() {
      this.reset();
      ClickGuiModule.INSTANCE.disable();
      super.close();
   }

   public void startClosing() {
      ClickGuiModule.INSTANCE.setFadeState(false);
   }

   public void reset() {
      for(Frame frame : this.guiFrames) {
         frame.setDragging(false);

         for(FrameComponent component : frame.getAllComponents()) {
            if (component instanceof KeyListenerComponent keyListener) {
               keyListener.cancelListening();
            }

            if (component instanceof TextComponent text) {
               text.cancelTyping();
            }
         }
      }

      this.draggingMouse = false;
      this.mouse.setLeftClicked(false);
      this.mouse.setRightClicked(false);
      this.mouse.setLeftHeld(false);
      this.mouse.setRightHeld(false);
   }

   public void setDescriptionText(String descriptionText) {
      this.descriptionText = descriptionText;
      this.updateDescText = true;
      this.descAnimation.setState(true);
   }

   public void addNotification(String notification, int duration) {
      this.notifications.add(new GuiNotification(notification, duration));
   }

   public Theme getTheme() {
      return ClickGuiModule.INSTANCE.getTheme();
   }

   @Generated
   public Mouse getMouse() {
      return this.mouse;
   }
}
