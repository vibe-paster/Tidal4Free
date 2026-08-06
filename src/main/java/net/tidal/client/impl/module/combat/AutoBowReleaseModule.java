package net.tidal.client.impl.module.combat;

import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.eventbus.annotation.EventListener;

public class AutoBowReleaseModule extends Toggleable {
   Config<Boolean> crossbowConfig = (new BooleanConfig.Builder("Crossbow")).setDescription("Automatically releases crossbow when fully charged").setDefaultValue(false).build();
   Config<Integer> ticksConfig = (new NumberConfig.Builder("Ticks")).setMin(3).setMax(20).setDefaultValue(5).setDescription("Ticks before releasing the bow charge").build();

   public AutoBowReleaseModule() {
      super("AutoBowRelease", new String[]{"AutoBow", "FastBow"}, "Automatically releases a charged bow", GuiCategory.COMBAT);
   }

   @EventListener
   public void onTick(TickEvent.Pre event) {
      if (!this.checkNull()) {
         ItemStack mainhand = mc.player.method_6047();
         if (mainhand.getItem() == Items.BOW) {
            if (mc.player.method_6048() >= (Integer)this.ticksConfig.getValue()) {
               this.sendPacket(new PlayerActionC2SPacket(Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN));
               mc.player.method_6075();
            }
         } else if ((Boolean)this.crossbowConfig.getValue() && mainhand.getItem() == Items.CROSSBOW && (float)mc.player.method_6048() / (float)CrossbowItem.getPullTime(mc.player.method_6047(), mc.player) > 1.0F) {
            this.sendPacket(new PlayerActionC2SPacket(Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN));
            mc.player.method_6075();
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
         }

      }
   }
}
