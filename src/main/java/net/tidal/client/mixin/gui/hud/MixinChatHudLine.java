package net.tidal.client.mixin.gui.hud;

import net.minecraft.client.gui.hud.ChatHudLine;
import net.tidal.client.impl.imixin.IChatHudLine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({ChatHudLine.class})
public class MixinChatHudLine implements IChatHudLine {
   @Unique
   private int messageId;

   public int getId() {
      return this.messageId;
   }

   public void setId(int id) {
      this.messageId = id;
   }
}
