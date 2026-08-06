package net.tidal.client.impl.module.combat;

import java.time.Instant;
import java.util.BitSet;
import net.minecraft.item.Items;
import net.minecraft.network.encryption.NetworkEncryptionUtils.SecureRandomUtil;
import net.minecraft.network.message.LastSeenMessageList;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.client.impl.module.combat.util.DamageUtil;
import net.tidal.eventbus.annotation.EventListener;

public class AutoDisconnectModule extends Toggleable {
   Config<Float> healthConfig = (new NumberConfig.Builder("Health")).setMin(0.0F).setMax(19.0F).setDefaultValue(5.0F).setDescription("Min health before disconnecting").build();
   Config<Integer> totemsConfig = (new NumberConfig.Builder("Totems")).setMin(0).setMax(5).setDefaultValue(1).setDescription("Min totems in inventory before disconnecting").build();
   Config<Float> invincibilityTime = (new NumberConfig.Builder("SpawnInvincibility")).setMin(0.0F).setMax(10.0F).setDefaultValue(0.0F).setFormat("s").setDescription("The invincibility time when logging into a server").build();
   Config<Boolean> illegalDisconnect = (new BooleanConfig.Builder("IllegalDisconnect")).setDescription("Disconnects from the server by kicking you").setDefaultValue(false).build();
   Config<Boolean> autoDisable = (new BooleanConfig.Builder("AutoDisable")).setDescription("Disables after disconnecting").setDefaultValue(false).build();

   public AutoDisconnectModule() {
      super("AutoDisconnect", "Tactical log", GuiCategory.COMBAT);
   }

   @EventListener
   public void onTick(TickEvent.Post event) {
      if (!this.checkNull()) {
         int totems = InventoryUtil.getItemCount(Items.TOTEM_OF_UNDYING);
         if (totems <= (Integer)this.totemsConfig.getValue()) {
            float health = DamageUtil.getHealth(mc.player);
            if (!(health > (Float)this.healthConfig.getValue())) {
               String logMessage = String.format("[AutoDisconnect] disconnected with %d totems and %d hearts remaining.", totems, (int)health);
               this.disconnectFromServer(logMessage);
               if ((Boolean)this.autoDisable.getValue()) {
                  this.disable();
               }

            }
         }
      }
   }

   private void disconnectFromServer(String disconnectReason) {
      if (!(Boolean)this.illegalDisconnect.getValue()) {
         Managers.NETWORK.disconnect(disconnectReason);
      } else {
         this.sendPacket(new ChatMessageC2SPacket("§", Instant.now(), SecureRandomUtil.nextLong(), (MessageSignatureData)null, new LastSeenMessageList.Acknowledgment(1, new BitSet(2))));
      }
   }
}
