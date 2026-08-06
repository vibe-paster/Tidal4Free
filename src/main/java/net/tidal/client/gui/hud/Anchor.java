package net.tidal.client.gui.hud;

import net.minecraft.client.MinecraftClient;
import net.tidal.client.impl.module.misc.BetterChatModule;
import net.tidal.client.impl.module.render.NoRenderModule;

public enum Anchor {
   None {
      public float getX(float screenWidth, float elementWidth, float leftPadding, float rightPadding) {
         return 0.0F;
      }

      public float getY(float screenHeight, float elementHeight, float offset) {
         return offset;
      }
   },
   Top_Left {
      public float getX(float screenWidth, float elementWidth, float leftPadding, float rightPadding) {
         return leftPadding;
      }

      public float getY(float screenHeight, float elementHeight, float offset) {
         return offset;
      }
   },
   Top_Right {
      public float getX(float screenWidth, float elementWidth, float leftPadding, float rightPadding) {
         return screenWidth - elementWidth - rightPadding;
      }

      public float getY(float screenHeight, float elementHeight, float offset) {
         return !MinecraftClient.getInstance().player.method_6026().isEmpty() && !(Boolean)NoRenderModule.INSTANCE.getPotionsHud().getValue() ? offset + 25.0F : offset;
      }
   },
   Bottom_Left {
      public float getX(float screenWidth, float elementWidth, float leftPadding, float rightPadding) {
         return leftPadding;
      }

      public float getY(float screenHeight, float elementHeight, float offset) {
         return MinecraftClient.getInstance().inGameHud.getChatHud().isChatFocused() ? screenHeight - elementHeight - offset - 15.0F * (float)BetterChatModule.INSTANCE.getChatFactor() : screenHeight - elementHeight - offset;
      }
   },
   Bottom_Right {
      public float getX(float screenWidth, float elementWidth, float leftPadding, float rightPadding) {
         return screenWidth - elementWidth - rightPadding;
      }

      public float getY(float screenHeight, float elementHeight, float offset) {
         return MinecraftClient.getInstance().inGameHud.getChatHud().isChatFocused() ? screenHeight - elementHeight - offset - 15.0F * (float)BetterChatModule.INSTANCE.getChatFactor() : screenHeight - elementHeight - offset;
      }
   },
   Middle {
      public float getX(float screenWidth, float elementWidth, float leftPadding, float rightPadding) {
         return screenWidth / 2.0F - elementWidth / 2.0F;
      }

      public float getY(float screenHeight, float elementHeight, float offset) {
         return offset;
      }
   };

   public abstract float getX(float var1, float var2, float var3, float var4);

   public abstract float getY(float var1, float var2, float var3);

   // $FF: synthetic method
   private static Anchor[] $values() {
      return new Anchor[]{None, Top_Left, Top_Right, Bottom_Left, Bottom_Right, Middle};
   }
}
