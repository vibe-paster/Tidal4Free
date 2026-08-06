package net.tidal.client.impl.module.hud;

import java.util.Collection;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.RegistryConfig;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.client.impl.module.impl.hud.HudModule;

public class CountsHudModule extends HudModule {
   Config<Collection<Item>> selectedItems;
   private float height;

   public CountsHudModule() {
      super("Counts", "Shows the counts of selected blocks/items.", 200.0F, 200.0F);
      this.selectedItems = (new RegistryConfig.Builder("Items")).setRegistry(Registries.ITEM).setValues(Items.TOTEM_OF_UNDYING, Items.END_CRYSTAL, Items.OBSIDIAN, Items.ENDER_PEARL).setDescription("Item whitelist for counts").build();
   }

   public void drawHudComponent(DrawContext context, float tickDelta) {
      this.height = 0.0F;
      ((Collection)this.selectedItems.getValue()).forEach((item) -> this.drawCount(context, item));
   }

   public void drawCount(DrawContext context, Item item) {
      int count = InventoryUtil.getItemCount(item);
      context.drawItem(item.getDefaultStack(), (int)this.getX(), (int)(this.getY() + this.height));
      this.height += 20.0F;
      String str = String.valueOf(count);
      float textW = (float)this.getTextWidth(str) / 2.0F;
      this.drawText(context.getMatrices(), String.valueOf(count), this.getX() + 9.0F - textW, this.getY() + this.height - 8.0F);
   }

   public float getWidth() {
      return 16.0F;
   }

   public float getHeight() {
      return this.height;
   }
}
