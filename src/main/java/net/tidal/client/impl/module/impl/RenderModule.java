package net.tidal.client.impl.module.impl;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.module.render.FreecamModule;

public class RenderModule extends Toggleable {
   public RenderModule(String name, String description, GuiCategory category) {
      super(name, description, category);
   }

   public RenderModule(String name, String[] nameAliases, String description, GuiCategory category) {
      super(name, nameAliases, description, category);
   }

   protected Vec3d getCameraPos() {
      if (FreecamModule.INSTANCE.isEnabled()) {
         Vec3d freecamPos = FreecamModule.INSTANCE.getPosition();
         if (freecamPos != null) {
            return freecamPos;
         }
      }

      return mc.player.method_19538();
   }

   public void drawText(MatrixStack matrices, String text, float x, float y) {
      this.drawText(matrices, text, x, y, -1);
   }

   public void drawText(MatrixStack matrices, String text, float x, float y, int color) {
      Managers.RENDER.drawText(matrices, text, x, y, color);
   }

   public int getTextWidth(String text) {
      return (int)Managers.RENDER.getTextWidth(text);
   }

   protected void reload(boolean soft) {
      if (mc.worldRenderer != null) {
         if (soft && mc.player != null) {
            int x = (int)mc.player.method_23317();
            int y = (int)mc.player.method_23318();
            int z = (int)mc.player.method_23321();
            int d = (Integer)mc.options.getViewDistance().getValue() * 16;
            mc.worldRenderer.scheduleBlockRenders(x - d, y - d, z - d, x + d, y + d, z + d);
         } else {
            mc.worldRenderer.reload();
         }

      }
   }
}
