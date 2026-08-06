package net.tidal.client.gui.hud;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.tidal.client.gui.Mouse;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.module.client.ClickGuiModule;
import net.tidal.client.impl.module.client.HudGuiModule;
import net.tidal.client.impl.module.impl.hud.HudModule;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.animation.Animation;

public class HudGuiScreen extends Screen {
   public static HudGuiScreen INSTANCE = new HudGuiScreen();
   private final Mouse mouse = new Mouse();
   private boolean draggingMouse;
   private final HudFrame hudFrame = new HudFrame("HUD", 100, 50, 120, 17);
   private final List<HudComponent> hudComponents = new ArrayList();

   protected HudGuiScreen() {
      super(Text.of("Tidal-Hud"));

      for(HudModule module : Managers.MODULES.getHudModules()) {
         HudComponent component = new HudComponent(module, (int)module.getX(), (int)module.getY());
         this.hudComponents.add(component);
      }

   }

   public void method_25420(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
      if (this.field_22787.world == null) {
         this.method_57728(context, deltaTicks);
      }

   }

   public void method_25394(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
      Animation animation = ClickGuiModule.INSTANCE.getFadeAnimation();
      if (ClickGuiModule.INSTANCE.shouldDarken()) {
         int backgroundColor = ColorUtil.withTransparency(1711276032, (float)animation.getFactor());
         context.fill(0, 0, context.getScaledWindowWidth(), context.getScaledWindowHeight(), backgroundColor);
      }

      if (ClickGuiModule.INSTANCE.shouldBlur()) {
         this.method_57734();
      }

      int screenWidth = context.getScaledWindowWidth();
      int screenHeight = context.getScaledWindowHeight();
      int lineColor = ColorUtil.withTransparency(1358954495, (float)animation.getFactor());
      int x = screenWidth / 2 - 1;
      int y = screenHeight / 2 - 1;
      context.fill(x, 0, x + 2, screenHeight, lineColor);
      context.fill(0, y, screenWidth, y + 2, lineColor);
      if (this.mouse.isHovering(this.hudFrame.getX(), this.hudFrame.getY(), this.hudFrame.getWidth(), this.hudFrame.getTitleHeight()) && this.mouse.isLeftHeld() && !this.draggingMouse) {
         this.hudFrame.setDragging(true);
         this.draggingMouse = true;
      }

      this.hudFrame.drawComponent(context, (float)mouseX, (float)mouseY, deltaTicks);
      this.runAnchorTick(false);
      context.enableScissor(0, 0, screenWidth, screenHeight);

      for(HudComponent component : this.hudComponents) {
         if (!this.draggingMouse && this.mouse.isHovering(component.getX(), component.getY(), component.getWidth(), component.getHeight()) && this.mouse.isLeftHeld()) {
            component.setDragging(true);
            this.draggingMouse = true;
         }

         HudModule module = component.getHudModule();
         if (module.isEnabled()) {
            component.drawComponent(context, (float)mouseX, (float)mouseY, deltaTicks);
         }
      }

      context.disableScissor();
      this.mouse.setLeftClicked(false);
      this.mouse.setRightClicked(false);
      this.mouse.setMouseX((float)mouseX);
      this.mouse.setMouseY((float)mouseY);
   }

   public boolean method_25402(double mouseX, double mouseY, int mouseButton) {
      if (mouseButton == 0) {
         this.mouse.setLeftClicked(true);
         this.mouse.setLeftHeld(true);
      } else if (mouseButton == 1) {
         this.mouse.setRightClicked(true);
         this.mouse.setRightHeld(true);
      }

      this.hudFrame.mouseClicked(mouseX, mouseY, mouseButton);

      for(HudComponent component : this.hudComponents) {
         component.mouseClicked(mouseX, mouseY, mouseButton);
      }

      return super.method_25402(mouseX, mouseY, mouseButton);
   }

   public boolean method_25406(double mouseX, double mouseY, int button) {
      if (button == 0) {
         this.mouse.setLeftHeld(false);
      } else if (button == 1) {
         this.mouse.setRightHeld(false);
      }

      this.hudFrame.setDragging(false);
      this.hudFrame.mouseReleased(mouseX, mouseY, button);

      for(HudComponent component : this.hudComponents) {
         component.mouseReleased(mouseX, mouseY, button);
      }

      this.draggingMouse = false;
      return super.method_25406(mouseX, mouseY, button);
   }

   public boolean method_25404(int keyCode, int scanCode, int modifiers) {
      this.hudFrame.keyPressed(keyCode, scanCode, modifiers);
      this.hudComponents.forEach((hudComponent) -> hudComponent.keyPressed(keyCode, scanCode, modifiers));
      return super.method_25404(keyCode, scanCode, modifiers);
   }

   public boolean method_25400(char chr, int modifiers) {
      this.hudFrame.charTyped(chr, modifiers);
      this.hudComponents.forEach((hudComponent) -> hudComponent.charTyped(chr, modifiers));
      return super.method_25400(chr, modifiers);
   }

   public boolean method_25421() {
      return false;
   }

   public void method_25419() {
      this.hudFrame.setDragging(false);

      for(HudComponent component : this.hudComponents) {
         component.setDragging(false);
      }

      this.draggingMouse = false;
      this.mouse.setLeftClicked(false);
      this.mouse.setRightClicked(false);
      this.mouse.setLeftHeld(false);
      this.mouse.setRightHeld(false);
      HudGuiModule.INSTANCE.disable();
      super.close();
   }

   public void runAnchorTick(boolean modifyComponent) {
      for(Anchor anchor : Anchor.values()) {
         if (anchor != Anchor.None) {
            float offset = 2.0F;
            List<HudComponent> anchoredElements = this.hudComponents.stream().filter((e) -> e.getHudModule().getAnchor() == anchor).sorted(Comparator.comparingInt((e) -> e.getHudModule().getIndex())).toList();
            if (!anchoredElements.isEmpty()) {
               int i = 0;
               float currentY = anchor.getY((float)MinecraftClient.getInstance().getWindow().getScaledHeight(), 0.0F, offset);

               for(HudComponent hudModule : anchoredElements) {
                  if (!hudModule.isDragging()) {
                     hudModule.getHudModule().setIndex(i);
                     ++i;
                     if (hudModule.getHudModule().isEnabled()) {
                        hudModule.setX(modifyComponent, anchor.getX((float)MinecraftClient.getInstance().getWindow().getScaledWidth(), hudModule.getHudModule().getWidth(), hudModule.getHudModule().getHitboxPaddingLeft(), hudModule.getHudModule().getHitboxPaddingRight()));
                        switch (anchor) {
                           case Top_Left:
                           case Top_Right:
                              hudModule.setY(modifyComponent, currentY);
                              currentY += hudModule.getHudModule().getHeight();
                              break;
                           case Bottom_Left:
                           case Bottom_Right:
                              hudModule.setY(modifyComponent, currentY -= hudModule.getHudModule().getHeight());
                        }
                     }
                  }
               }
            }
         }
      }

   }

   @Generated
   public Mouse getMouse() {
      return this.mouse;
   }
}
