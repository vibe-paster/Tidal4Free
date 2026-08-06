package net.tidal.client.impl.module.movement;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.client.impl.module.combat.AutoArmorModule;
import net.tidal.client.impl.module.impl.InventorySwapModule;
import net.tidal.eventbus.annotation.EventListener;

public class ElytraBoostModule extends InventorySwapModule {
   private boolean disabledAutoArmor;
   private boolean boosted;
   private boolean initiated;

   public ElytraBoostModule() {
      super("ElytraBoost", "Abuses minecraft mechanics to boost yourself in the air", GuiCategory.MOVEMENT);
   }

   @EventListener
   public void onTick(TickEvent.Post event) {
      if (!this.checkNull()) {
         AutoArmorModule autoArmor = AutoArmorModule.INSTANCE;
         ScreenHandler handler = mc.player.field_7498;
         boolean onGround = mc.player.method_24828();
         boolean equipped = mc.player.method_6118(EquipmentSlot.CHEST).getItem() == Items.ELYTRA;
         if (!equipped && !this.initiated) {
            int elytraSlot = this.find(Items.ELYTRA);
            if (elytraSlot != -1) {
               if (autoArmor.isEnabled()) {
                  autoArmor.disable();
                  this.disabledAutoArmor = true;
               }

               Managers.INVENTORY.pickupSlot(handler, 6);
               Managers.INVENTORY.pickupSlot(handler, InventoryUtil.getPacketSlotIndex(handler, elytraSlot));
               Managers.INVENTORY.pickupSlot(handler, 6);
            } else {
               this.sendErrorChatMessage("Couldn't find an elytra.");
               this.disable();
            }

         } else if (onGround && !this.initiated && equipped) {
            mc.player.method_6043();
            this.initiated = true;
         } else if (!onGround && equipped && !this.boosted) {
            this.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
            Vec3d velocity = mc.player.method_18798();
            mc.player.method_18800((double)0.0F, velocity.y + 2.8800000000000003, (double)0.0F);
            this.sendPacket(new PlayerMoveC2SPacket.Full(mc.player.method_23317(), mc.player.method_23318(), mc.player.method_23321(), mc.player.method_36454(), -90.0F, false, mc.player.field_5976));
            this.boosted = true;
         } else {
            int slot = autoArmor.findArmor(EquipmentSlot.CHEST);
            if (slot != -1) {
               Managers.INVENTORY.pickupSlot(handler, 6);
               Managers.INVENTORY.pickupSlot(handler, InventoryUtil.getPacketSlotIndex(handler, slot));
               Managers.INVENTORY.pickupSlot(handler, 6);
            }

            if (this.disabledAutoArmor) {
               autoArmor.enable();
            }

            this.boosted = false;
            this.initiated = false;
            this.disable();
         }
      }
   }

   public int find(Item item) {
      for(int i = 0; i <= 45; ++i) {
         ItemStack stack = mc.player.method_31548().method_5438(i);
         if (stack.getItem() == item) {
            return i;
         }
      }

      return -1;
   }
}
