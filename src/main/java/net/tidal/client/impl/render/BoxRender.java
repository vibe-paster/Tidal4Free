package net.tidal.client.impl.render;

import java.awt.Color;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.tidal.client.impl.Managers;

public enum BoxRender {
   FILL {
      public void render(MatrixStack matrices, Box box, int color, float transparency) {
         Color color1 = new Color(color, false);
         Managers.RENDER.renderBoundingBox(matrices, box, ColorUtil.withTransparency(color1, transparency));
         Managers.RENDER.renderBox(matrices, box, ColorUtil.withTransparency(color1, 0.3F * transparency));
      }
   },
   OUTLINE {
      public void render(MatrixStack matrices, Box box, int color, float transparency) {
         Color color1 = new Color(color, false);
         Managers.RENDER.renderBoundingBox(matrices, box, ColorUtil.withTransparency(color1, transparency));
      }
   };

   public void render(MatrixStack matrices, BlockPos blockPos, int color) {
      this.render(matrices, new Box(blockPos), color);
   }

   public void render(MatrixStack matrices, BlockPos blockPos, int color, float transparency) {
      this.render(matrices, new Box(blockPos), color, transparency);
   }

   public void render(MatrixStack matrices, Box box, int color) {
      this.render(matrices, box, color, 1.0F);
   }

   public abstract void render(MatrixStack var1, Box var2, int var3, float var4);

   // $FF: synthetic method
   private static BoxRender[] $values() {
      return new BoxRender[]{FILL, OUTLINE};
   }
}
