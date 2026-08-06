package net.tidal.client.gui.clickgui.config.picker;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Formatting;
import net.tidal.client.Tidal;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.SoundListConfig;
import net.tidal.client.gui.Mouse;
import net.tidal.client.gui.clickgui.ClickGuiScreen;
import net.tidal.client.gui.clickgui.Frame;
import net.tidal.client.gui.clickgui.ModuleComponent;
import net.tidal.client.gui.clickgui.components.SearchComponent;
import net.tidal.client.gui.clickgui.components.ToggleComponent;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.module.client.ClickGuiModule;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Easing;
import net.tidal.client.impl.render.Theme;

public class SoundListPickerComponent extends ExpandableComponent<Collection<String>> {
   private static final int MAX_VISIBLE = 6;
   private final SearchComponent searchBar;
   private final ToggleComponent[] rows = new ToggleComponent[6];
   private final String[] rowEntries = new String[6];
   private float pickerHeight;

   public SoundListPickerComponent(Config<Collection<String>> config, ModuleComponent moduleComponent, Frame frame, float x, float y, float frameWidth, float frameHeight) {
      super(config, moduleComponent, frame, x, y, frameWidth, frameHeight);
      this.searchBar = new SearchComponent(frame, x, y, frameWidth, frameHeight);
      SoundListConfig sound = (SoundListConfig)config;

      for(int i = 0; i < this.rows.length; ++i) {
         this.rows[i] = new ToggleComponent(frame, 0.0F, 0.0F, 0.0F, 0.0F, false, () -> {
            String entry = this.rowEntries[i];
            if (entry == null) {
               return this.rows[i].getState();
            } else if (sound.contains(entry)) {
               sound.remove(entry);
               return false;
            } else {
               sound.add(entry);
               return true;
            }
         });
      }

   }

   public void drawComponent(DrawContext context, float mouseX, float mouseY, float delta) {
      boolean hovering = Mouse.isHovering((double)mouseX, (double)mouseY, this.getTx(), this.getTy(), this.width, this.height);
      this.setHoverState(hovering);
      if (hovering) {
         ClickGuiScreen.INSTANCE.setDescriptionText(this.getConfig().getDescription());
      }

      Theme theme = ClickGuiScreen.INSTANCE.getTheme();
      float scale = ClickGuiModule.INSTANCE.getScale();
      int base = ColorUtil.brighten(6579300, 70, (float)this.hoverAnim.getFactor());
      this.drawRect(context, this.getTx(), this.getTy(), this.width, this.height, base);
      this.drawText(context, this.getConfig().getName(), this.getTx() + 3.0F, this.getTy() + 4.0F, theme.getTextColor());
      String summary = ((Collection)this.getConfig().getValue()).size() + " selected";
      this.drawText(context, String.valueOf(Formatting.GRAY) + summary, this.getTx() + this.width - 3.0F - (float)this.getTextWidth(summary), this.getTy() + 4.0F, theme.getTextColor());
      float t = (float)this.collapseAnim.getFactor();
      if (!(t <= 0.001F)) {
         float pad = 6.0F * scale;
         float searchH = 14.0F * scale;
         float rowH = 14.0F * scale;
         float gap = 2.0F * scale;
         List<String> results = this.findResults(this.searchBar.getQuery());
         int rowsShown = Math.max(Math.min(results.size(), 6), 1);
         float listH = (float)rowsShown * rowH + (float)(rowsShown - 1) * gap;
         float targetH = pad + searchH + pad + listH + pad;
         float lerp = Math.min(1.0F, delta <= 0.0F ? 0.16F : delta * 10.0F);
         this.pickerHeight += (targetH - this.pickerHeight) * lerp;
         float panelX = this.getTx();
         float panelY = this.getTy() + this.height;
         float panelW = this.width;
         float panelH = this.pickerHeight * t;
         int panelBg = ColorUtil.brighten(1052688, 80, 1.0F);
         this.drawRect(context, panelX, panelY, panelW, panelH, panelBg);
         float searchX = panelX + pad;
         float searchY = panelY + pad;
         this.searchBar.setYOffset(0.0F);
         this.searchBar.setX(searchX);
         this.searchBar.setY(searchY);
         this.searchBar.setWidth(panelW - pad * 2.0F);
         this.searchBar.setHeight(searchH);
         this.searchBar.drawComponent(context, mouseX, mouseY, delta);
         float listX = panelX + pad;
         float listY = searchY + searchH + pad;
         float listW = panelW - pad * 2.0F;
         float availableH = Math.max(0.0F, panelH - (listY - panelY) - pad);
         this.enableScissor(context, listX, listY, listX + listW, listY + availableH);

         for(int i = 0; i < this.rows.length; ++i) {
            this.rowEntries[i] = null;
         }

         SoundListConfig soundConfig = (SoundListConfig)this.getConfig();

         for(int i = 0; i < 6; ++i) {
            float rowY = listY + (float)i * (rowH + gap);
            ToggleComponent tg = this.rows[i];
            tg.setX(listX);
            tg.setY(rowY);
            tg.setWidth(rowH);
            tg.setHeight(rowH);
            if (i < results.size()) {
               String entry = (String)results.get(i);
               this.rowEntries[i] = entry;
               tg.setState(soundConfig.contains(entry));
               tg.drawComponent(context, mouseX, mouseY, delta);
               if (Mouse.isHovering((double)mouseX, (double)mouseY, listX, rowY, listW, rowH)) {
                  ClickGuiScreen.INSTANCE.setDescriptionText(entry);
               }

               this.drawText(context, entry, listX + rowH + 3.0F * scale, rowY + (rowH - 6.5F) / 2.0F, theme.getTextColor());
            } else {
               tg.drawComponent(context, mouseX, mouseY, delta);
            }
         }

         this.disableScissor(context);
      }
   }

   public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
      if (Mouse.isHovering(mouseX, mouseY, this.getTx(), this.getTy(), this.width, this.height) && mouseButton == 1) {
         this.pickerOpen = !this.pickerOpen;
         this.collapseAnim.setState(this.pickerOpen);
         this.collapseAnim.setEasing(this.pickerOpen ? Easing.CUBIC_OUT : Easing.CUBIC_IN);
      } else if (this.pickerOpen) {
         float scale = ClickGuiModule.INSTANCE.getScale();
         float pad = 6.0F * scale;
         float searchH = 14.0F * scale;
         float rowH = 14.0F * scale;
         float gap = 2.0F * scale;
         float panelX = this.getTx();
         float panelY = this.getTy() + this.height;
         float panelW = this.width;
         float searchX = panelX + pad;
         float searchY = panelY + pad;
         float searchW = panelW - pad * 2.0F;
         if (Mouse.isHovering(mouseX, mouseY, searchX, searchY, searchW, searchH)) {
            this.searchBar.mouseClicked(mouseX, mouseY, mouseButton);
         } else {
            if (mouseButton == 0) {
               List<String> results = this.findResults(this.searchBar.getQuery());
               int slots = Math.min(results.size(), 6);
               float listX = panelX + pad;
               float listY = searchY + searchH + pad;
               float listW = panelW - pad * 2.0F;
               float listH = (float)Math.max(slots, 1) * rowH + (float)(Math.max(slots, 1) - 1) * gap;
               if (Mouse.isHovering(mouseX, mouseY, listX, listY, listW, listH)) {
                  for(int i = 0; i < 6; ++i) {
                     this.rows[i].mouseClicked(mouseX, mouseY, mouseButton);
                  }
               }
            }

         }
      }
   }

   public void mouseReleased(double mouseX, double mouseY, int button) {
   }

   public void keyPressed(int keyCode, int scanCode, int modifiers) {
      if (this.pickerOpen) {
         this.searchBar.keyPressed(keyCode, scanCode, modifiers);
      }

   }

   public void charTyped(char chr, int modifiers) {
      if (this.pickerOpen) {
         this.searchBar.charTyped(chr, modifiers);
      }

   }

   private List<String> findResults(String query) {
      List<String> all = Managers.SOUND.listSounds(Tidal.CONFIG.getKillSoundDirectory());
      List<String> out = new ArrayList(6);
      String q = query == null ? "" : query.toLowerCase();

      for(String name : all) {
         if (q.isEmpty() || name.toLowerCase().contains(q)) {
            out.add(name);
            if (out.size() >= 6) {
               break;
            }
         }
      }

      return out;
   }

   public float getComponentHeight() {
      return this.pickerHeight * (float)this.collapseAnim.getFactor();
   }
}
