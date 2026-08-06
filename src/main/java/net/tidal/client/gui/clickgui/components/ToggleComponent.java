package net.tidal.client.gui.clickgui.components;

import java.util.function.Supplier;
import lombok.Generated;
import net.minecraft.client.gui.DrawContext;
import net.tidal.client.gui.Mouse;
import net.tidal.client.gui.clickgui.ClickGuiScreen;
import net.tidal.client.gui.clickgui.Frame;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.animation.Animation;

public class ToggleComponent extends FrameComponent {
   private final Animation toggleAnim;
   private final Supplier<Boolean> setter;
   private final Supplier<Integer> colorSupplier;

   public ToggleComponent(Frame frame, float x, float y, float width, float height, boolean state, Supplier<Boolean> setter) {
      this(frame, x, y, width, height, state, setter, () -> ClickGuiScreen.INSTANCE.getTheme().getActiveModuleColor());
   }

   public ToggleComponent(Frame frame, float x, float y, float width, float height, boolean state, Supplier<Boolean> setter, Supplier<Integer> colorSupplier) {
      super(frame, x, y, width, height);
      this.toggleAnim = new Animation(state, 150.0F);
      this.setter = setter;
      this.colorSupplier = colorSupplier;
   }

   public void drawComponent(DrawContext context, float mouseX, float mouseY, float delta) {
      this.hoverAnim.setState(Mouse.isHovering((double)mouseX, (double)mouseY, this.getX(), this.getY(), this.width, this.height));
      int color = ColorUtil.withTransparency((Integer)this.colorSupplier.get(), (float)this.toggleAnim.getFactor());
      color = ColorUtil.brighten(this.toggleAnim.getFactor() > (double)0.0F ? color : 6579300, 70, (float)this.hoverAnim.getFactor());
      this.drawShadedRect(context, this.getX(), this.getY(), this.width, this.height, color);
   }

   public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
      if (Mouse.isHovering(mouseX, mouseY, this.getX(), this.getY(), this.width, this.height) && mouseButton == 0) {
         this.toggleAnim.setState((Boolean)this.setter.get());
      }

   }

   public void mouseReleased(double mouseX, double mouseY, int button) {
   }

   public void keyPressed(int keyCode, int scanCode, int modifiers) {
   }

   public void charTyped(char chr, int modifiers) {
   }

   public boolean getState() {
      return this.toggleAnim.getState();
   }

   public void setState(boolean state) {
      this.toggleAnim.setState(state);
   }

   public double getFactor() {
      return this.toggleAnim.getFactor();
   }

   @Generated
   public Animation getToggleAnim() {
      return this.toggleAnim;
   }
}
