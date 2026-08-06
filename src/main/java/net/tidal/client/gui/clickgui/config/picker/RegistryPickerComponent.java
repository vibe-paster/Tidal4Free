package net.tidal.client.gui.clickgui.config.picker;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FluidBlock;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.texture.Sprite;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.fluid.FluidState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.Potion;
import net.minecraft.registry.Registries;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.RegistryConfig;
import net.tidal.client.gui.Mouse;
import net.tidal.client.gui.clickgui.ClickGuiScreen;
import net.tidal.client.gui.clickgui.Frame;
import net.tidal.client.gui.clickgui.ModuleComponent;
import net.tidal.client.gui.clickgui.components.SearchComponent;
import net.tidal.client.gui.clickgui.components.ToggleComponent;
import net.tidal.client.impl.module.client.ClickGuiModule;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.impl.render.Easing;
import net.tidal.client.impl.render.Theme;

public class RegistryPickerComponent<T> extends ExpandableComponent<Collection<T>> {
   private final SearchComponent searchBar;
   private final ToggleComponent[] cells = new ToggleComponent[12];
   private final Object[] cellEntries = new Object[12];
   private float pickerHeight;

   public RegistryPickerComponent(Config<Collection<T>> config, ModuleComponent moduleComponent, Frame frame, float x, float y, float frameWidth, float frameHeight) {
      super(config, moduleComponent, frame, x, y, frameWidth, frameHeight);
      this.searchBar = new SearchComponent(frame, x, y, frameWidth, frameHeight);

      for(int i = 0; i < this.cells.length; ++i) {
         RegistryConfig<T> reg = (RegistryConfig)config;
         Object entry = this.cellEntries[i];
         this.cells[i] = new ToggleComponent(frame, 0.0F, 0.0F, 0.0F, 0.0F, reg.contains(entry), () -> {
            Object e = this.cellEntries[i];
            if (e == null) {
               return this.cells[i].getState();
            } else {
               boolean in = reg.contains(e);
               if (in) {
                  reg.remove(e);
                  return false;
               } else {
                  reg.add(e);
                  return true;
               }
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
         float cell = 22.0F * scale;
         float gap = 4.0F * scale;
         List<T> results = this.findResults(this.searchBar.getQuery());
         int slots = Math.min(results.size(), 12);
         int rows = (int)Math.ceil((double)((float)slots / 4.0F));
         rows = Math.max(rows, 1);
         float gridH = (float)rows * cell + (float)(rows - 1) * gap;
         float targetH = pad + searchH + pad + gridH + pad;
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
         float gridWCells = 4.0F * cell + 3.0F * gap;
         float gridX = panelX + (panelW - gridWCells) / 2.0F;
         float gridY = searchY + searchH + pad;
         float availableH = Math.max(0.0F, panelH - (gridY - panelY) - pad);
         this.enableScissor(context, gridX, gridY, gridX + gridWCells, gridY + availableH);

         for(int i = 0; i < this.cells.length; ++i) {
            this.cellEntries[i] = null;
         }

         for(int r = 0; r < rows; ++r) {
            for(int c = 0; c < 4; ++c) {
               int idx = r * 4 + c;
               float cellX = gridX + (float)c * (cell + gap);
               float cellY = gridY + (float)r * (cell + gap);
               ToggleComponent tg = this.cells[idx];
               tg.setX(cellX);
               tg.setY(cellY);
               tg.setWidth(cell);
               tg.setHeight(cell);
               if (idx < results.size()) {
                  T entry = (T)results.get(idx);
                  this.updateDescription(entry, tg);
                  this.cellEntries[idx] = entry;
                  tg.drawComponent(context, mouseX, mouseY, delta);
                  int ix = (int)(cellX + (cell - 16.0F) / 2.0F);
                  int iy = (int)(cellY + (cell - 16.0F) / 2.0F);
                  this.renderEntry(context, entry, ix, iy);
                  RegistryConfig<T> reg = (RegistryConfig)this.getConfig();
                  tg.setState(reg.contains(entry));
               } else {
                  tg.drawComponent(context, mouseX, mouseY, delta);
               }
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
         int cols = 4;
         int maxRows = 3;
         float pad = 4.0F * scale;
         float searchH = 14.0F * scale;
         float cell = 22.0F * scale;
         float gap = 4.0F * scale;
         float panelX = this.getTx();
         float panelY = this.getTy() + this.height + 2.0F;
         float panelW = this.width;
         float searchX = panelX + pad;
         float searchY = panelY + pad;
         float searchW = panelW - pad * 2.0F;
         if (Mouse.isHovering(mouseX, mouseY, searchX, searchY, searchW, searchH)) {
            this.searchBar.mouseClicked(mouseX, mouseY, mouseButton);
         } else {
            if (mouseButton == 0) {
               List<T> results = this.findResults(this.searchBar.getQuery());
               int slots = Math.min(results.size(), 12);
               int rows = Math.max(1, (int)Math.ceil((double)((float)slots / 4.0F)));
               float gridWCells = 4.0F * cell + 3.0F * gap;
               float gridX = panelX + (panelW - gridWCells) / 2.0F;
               float gridY = searchY + searchH + pad;
               float gridH = (float)rows * cell + (float)(rows - 1) * gap;
               if (Mouse.isHovering(mouseX, mouseY, gridX, gridY, gridWCells, gridH)) {
                  for(int i = 0; i < rows * 4; ++i) {
                     this.cells[i].mouseClicked(mouseX, mouseY, mouseButton);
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

   private void updateDescription(T entry, ToggleComponent component) {
      if (component.getHoverAnim().getState()) {
         if (entry instanceof Block) {
            Block block = (Block)entry;
            ClickGuiScreen.INSTANCE.setDescriptionText(I18n.translate(block.method_63499(), new Object[0]));
         } else {
            ItemStack stack = this.toStack(entry);
            ClickGuiScreen.INSTANCE.setDescriptionText(stack.getItem().getName().toString());
         }
      }

   }

   private List<T> findResults(String query) {
      RegistryConfig<T> regConfig = (RegistryConfig)this.getConfig();
      List<T> out = new ArrayList(12);
      if (query == null) {
         return out;
      } else {
         String q = query.toLowerCase();

         for(T entry : regConfig.getRegistry()) {
            if (entry != Blocks.AIR && entry != Items.AIR) {
               Identifier id = regConfig.getRegistry().getId(entry);
               if (id != null) {
                  String name = id.toString().toLowerCase();
                  if (q.isEmpty() || name.contains(q)) {
                     out.add(entry);
                     if (out.size() >= 12) {
                        break;
                     }
                  }
               }
            }
         }

         return out;
      }
   }

   private void renderEntry(DrawContext context, T entry, int x, int y) {
      ItemStack stack = this.toStack(entry);
      if (!stack.isEmpty()) {
         context.drawItem(stack, x, y);
      } else {
         if (entry instanceof Block) {
            Block b = (Block)entry;
            Sprite blockSprite = this.getBlockSprite(b);
            if (blockSprite != null) {
               context.drawSpriteStretched(RenderLayer::getGuiTextured, blockSprite, x, y, 16, 16);
               return;
            }
         }

         Sprite missing = mc.getBakedModelManager().getMissingBlockModel().getParticleSprite();
         context.drawSpriteStretched(RenderLayer::getGuiTextured, missing, x, y, 16, 16);
      }
   }

   private ItemStack toStack(T entry) {
      if (entry instanceof Item it) {
         return new ItemStack(it);
      } else if (entry instanceof Block b) {
         return new ItemStack(b.method_8389());
      } else if (entry instanceof Potion potion) {
         return PotionContentsComponent.createStack(Items.POTION, Registries.POTION.getEntry(potion));
      } else {
         return ItemStack.EMPTY;
      }
   }

   private Sprite getBlockSprite(Block block) {
      if (block instanceof FluidBlock) {
         FluidState fluidState = block.getDefaultState().method_26227();
         FluidRenderHandler handler = FluidRenderHandlerRegistry.INSTANCE.get(fluidState.getFluid());
         if (handler != null) {
            Sprite[] sprites = handler.getFluidSprites((BlockRenderView)null, (BlockPos)null, fluidState);
            if (sprites != null && sprites.length > 0 && sprites[0] != null) {
               return sprites[0];
            }
         }
      }

      BlockState state = block.getDefaultState();
      BakedModel model = mc.getBlockRenderManager().getModel(state);
      return model != null ? model.getParticleSprite() : null;
   }

   public float getComponentHeight() {
      return this.pickerHeight * (float)this.collapseAnim.getFactor();
   }
}
