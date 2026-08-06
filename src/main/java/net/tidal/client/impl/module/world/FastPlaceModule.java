package net.tidal.client.impl.module.world;

import net.minecraft.item.ExperienceBottleItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.impl.imixin.IMinecraftClient;
import net.tidal.eventbus.annotation.EventListener;

public class FastPlaceModule extends Toggleable {
   Config<Integer> delayConfig = (new NumberConfig.Builder("Delay")).setMin(0).setMax(4).setDefaultValue(1).setDescription("The click delay of placements").build();
   Config<Boolean> ghostFixConfig = (new BooleanConfig.Builder("GhostFix")).setDescription("Fixes items ghosting on Paper servers").setDefaultValue(false).build();

   public FastPlaceModule() {
      super("FastPlace", "Place blocks and items faster", GuiCategory.PLAYER);
   }

   @EventListener
   public void onTick(TickEvent.Pre event) {
      if (!this.checkNull()) {
         if (mc.options.useKey.isPressed() && this.checkItem(mc.player.method_6047()) && ((IMinecraftClient)mc).getItemUseCooldown() > (Integer)this.delayConfig.getValue()) {
            ((IMinecraftClient)mc).setItemUseCooldown((Integer)this.delayConfig.getValue());
         }

      }
   }

   @EventListener
   public void onPacketOutbound(PacketEvent.Outbound event) {
      if (!this.checkNull() && !this.wasSentFromClient(event.getPacket())) {
         Packet var3 = event.getPacket();
         if (var3 instanceof PlayerInteractBlockC2SPacket) {
            PlayerInteractBlockC2SPacket packet = (PlayerInteractBlockC2SPacket)var3;
            if ((Boolean)this.ghostFixConfig.getValue() && this.checkItem(mc.player.method_5998(packet.getHand()))) {
               event.cancel();
            }
         }

      }
   }

   private boolean checkItem(ItemStack stack) {
      return stack.getItem() instanceof ExperienceBottleItem;
   }
}
