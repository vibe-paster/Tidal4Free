package net.tidal.client.gui.clickgui.components;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Formatting;
import net.tidal.client.gui.clickgui.ClickGuiScreen;
import net.tidal.client.gui.clickgui.Frame;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Theme;

public class SearchComponent extends FrameComponent {
   private String searchText = "";
   private final TextComponent searchComponent;

   public SearchComponent(Frame frame, float x, float y, float width, float height) {
      super(frame, x, y, width, height);
      this.searchComponent = new TextComponent(frame, x, y, width, height, 0, () -> this.searchText, (c) -> this.searchText = c);
      frame.getAllComponents().add(this.searchComponent);
   }

   public String getQuery() {
      return this.searchText;
   }

   public void setQuery(String query) {
      if (query == null) {
         query = "";
      }

      this.searchText = query;
   }

   public void drawComponent(DrawContext context, float mouseX, float mouseY, float delta) {
      Theme theme = ClickGuiScreen.INSTANCE.getTheme();
      int outline = ColorUtil.brighten(theme.getComponentColor(), this.searchComponent.isTyping() ? 80 : 30, (float)this.hoverAnim.getFactor());
      this.drawOutline(context, this.getX(), this.getY(), this.width, this.height, 1.0F, outline);
      float textX = this.getX() + 3.0F;
      float textY = this.getY() + 4.0F;
      this.searchComponent.setX(this.getX());
      this.searchComponent.setY(this.getY());
      this.searchComponent.setWidth(this.width);
      this.searchComponent.setHeight(this.height);
      this.searchComponent.setYOffset(this.getYOffset());
      if (this.searchComponent.isTyping()) {
         this.searchComponent.drawComponent(context, mouseX, mouseY, delta);
      } else {
         this.searchComponent.updateBuffer("");
         this.drawText(context, String.valueOf(Formatting.GRAY) + "Search...", textX, textY, theme.getTextColor());
      }

   }

   public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
      this.searchComponent.mouseClicked(mouseX, mouseY, mouseButton);
   }

   public void mouseReleased(double mouseX, double mouseY, int button) {
      this.searchComponent.mouseReleased(mouseX, mouseY, button);
   }

   public void keyPressed(int keyCode, int scanCode, int modifiers) {
      this.searchComponent.keyPressed(keyCode, scanCode, modifiers);
   }

   public void charTyped(char chr, int modifiers) {
      this.searchComponent.charTyped(chr, modifiers);
   }
}
