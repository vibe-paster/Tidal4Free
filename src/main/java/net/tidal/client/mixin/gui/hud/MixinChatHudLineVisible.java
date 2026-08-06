package net.tidal.client.mixin.gui.hud;

import net.minecraft.client.gui.hud.ChatHudLine;
import net.tidal.client.impl.imixin.IChatHudLineVisible;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({ChatHudLine.Visible.class})
public class MixinChatHudLineVisible implements IChatHudLineVisible {
   @Unique
   private int messageId;

   public int getId() {
      return this.messageId;
   }

   public void setId(int id) {
      this.messageId = id;
   }
}
