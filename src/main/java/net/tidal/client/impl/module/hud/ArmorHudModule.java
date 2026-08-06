package net.tidal.client.impl.module.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.EquipmentSlot.Type;
import net.minecraft.item.ItemStack;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.impl.module.impl.hud.HudModule;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.client.util.item.ItemUtil;

public class ArmorHudModule extends HudModule {
   Config<Boolean> percent = (new BooleanConfig.Builder("Percent")).setDescription("Displays the percent of the armor piece").setDefaultValue(true).build();

   public ArmorHudModule() {
      super("Armor", "Displays your armor slots", 200.0F, 200.0F);
   }

   public void drawHudComponent(DrawContext context, float tickDelta) {
      int offset = 19;

      for(EquipmentSlot slot : EquipmentSlot.values()) {
         if (slot.getType() == Type.HUMANOID_ARMOR) {
            ItemStack stack = mc.player.method_6118(slot);
            if (!stack.isEmpty()) {
               int extra = (Boolean)this.percent.getValue() ? 8 : 3;
               context.drawItem(stack, (int)(this.getX() + this.getWidth() - (float)offset), (int)(this.getY() + (float)extra));
               context.drawStackOverlay(mc.textRenderer, stack, (int)(this.getX() + this.getWidth() - (float)offset), (int)(this.getY() + (float)extra));
               if ((Boolean)this.percent.getValue()) {
                  context.getMatrices().push();
                  context.getMatrices().translate(this.getX() + this.getWidth() - (float)offset + 17.0F, this.getY() + 1.0F, 0.0F);
                  context.getMatrices().scale(0.66F, 0.66F, 0.66F);
                  float percent = ItemUtil.getStackPercent(stack);
                  String text = String.valueOf((int)(percent * 100.0F));
                  float width = (float)this.getTextWidth(text) / 2.0F;
                  int color = ColorUtil.hslToColor(percent * 120.0F, 100.0F, 50.0F, 1.0F).getRGB();
                  this.drawText(context.getMatrices(), text, -width - 13.0F, 0.0F, color);
                  context.getMatrices().pop();
               }

               offset += 18;
            }
         }
      }

   }

   public float getWidth() {
      return 75.0F;
   }

   public float getHeight() {
      return (Boolean)this.percent.getValue() ? 25.0F : 20.0F;
   }
}
