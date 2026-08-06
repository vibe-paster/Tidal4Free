package net.tidal.client.gui.clickgui.components;

import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import net.minecraft.client.gui.DrawContext;
import net.tidal.client.gui.Mouse;
import net.tidal.client.gui.clickgui.Frame;
import net.tidal.client.gui.clickgui.config.ConfigComponent;
import net.tidal.client.impl.render.Easing;
import net.tidal.client.impl.render.animation.Animation;

public class CollapsableComponent extends FrameComponent {
   private final List<FrameComponent> subComponents = new ArrayList();
   private boolean frameOpen;
   private final Animation collapseAnim;

   public CollapsableComponent(Frame frame, int x, int y, int width, int height) {
      super(frame, (float)x, (float)y, (float)width, (float)height);
      this.collapseAnim = new Animation(false, 200.0F, Easing.CUBIC_IN_OUT);
   }

   public void drawComponent(DrawContext context, float mouseX, float mouseY, float delta) {
      this.hoverAnim.setState(Mouse.isHovering((double)mouseX, (double)mouseY, this.getTx(), this.getTy(), this.width, this.height));
      if (this.collapseAnim.getFactor() > 0.001) {
         for(FrameComponent component : this.subComponents) {
            if (component instanceof ConfigComponent) {
               ConfigComponent<?> configComponent = (ConfigComponent)component;
               if (!configComponent.getConfig().isVisible()) {
               }
            }
         }
      }

   }

   public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
   }

   public void mouseReleased(double mouseX, double mouseY, int button) {
   }

   public void keyPressed(int keyCode, int scanCode, int modifiers) {
   }

   public void charTyped(char chr, int modifiers) {
   }

   @Generated
   public void setFrameOpen(boolean frameOpen) {
      this.frameOpen = frameOpen;
   }
}
