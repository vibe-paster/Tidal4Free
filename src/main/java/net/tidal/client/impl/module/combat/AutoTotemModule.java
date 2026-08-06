package net.tidal.client.impl.module.combat;

import lombok.Generated;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.DeathProtectionComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.screen.ScreenHandler;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.entity.DeathProtectionEvent;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.client.impl.module.combat.util.DamageUtil;
import net.tidal.client.impl.module.impl.InventorySwapModule;
import net.tidal.eventbus.annotation.EventListener;

public class AutoTotemModule extends InventorySwapModule {
   public static AutoTotemModule INSTANCE;
   Config<ItemMode> modeConfig;
   Config<Float> healthConfig;
   Config<Boolean> damageCheck;
   Config<Boolean> instantReplace;
   Config<Boolean> fastSwap;
   Config<Boolean> mainhandTotem;
   Config<Integer> hotbarTotemSlot;
   private boolean isTotemInOffHand;
   private boolean isTotemInMainHand;
   private boolean clearedTotem;

   public AutoTotemModule() {
      super("AutoTotem", "Automatically replaces totems when you pop", GuiCategory.COMBAT);
      this.modeConfig = (new EnumConfig.Builder<ItemMode>("Mode")).setValues(AutoTotemModule.ItemMode.values()).setDefaultValue(AutoTotemModule.ItemMode.TOTEM).setDescription("The item to hold in your offhand").build();
      this.healthConfig = (new NumberConfig.Builder("Health")).setMin(0.0F).setMax(20.0F).setDefaultValue(14.0F).setDescription("Min health before swapping to totem").build();
      this.damageCheck = (new BooleanConfig.Builder("Safe")).setDescription("Swaps if potential damage will kill the player").setDefaultValue(true).build();
      this.instantReplace = (new BooleanConfig.Builder("InstantReplace")).setDescription("Instant replaces after popping a totem").setDefaultValue(false).build();
      this.fastSwap = (new BooleanConfig.Builder("FastSwap")).setDescription("Uses a faster swap method").setDefaultValue(false).build();
      this.mainhandTotem = (new BooleanConfig.Builder("MainhandTotem")).setDescription("Holds a totem in your mainhand").setDefaultValue(false).build();
      this.hotbarTotemSlot = (new NumberConfig.Builder("HotbarTotemSlot")).setMin(0).setMax(8).setDefaultValue(5).setVisible(() -> false).setDescription("The mainhand totem slot").build();
      INSTANCE = this;
   }

   public String getModuleData() {
      return String.valueOf(InventoryUtil.getItemCount(Items.TOTEM_OF_UNDYING));
   }

   @EventListener(
      priority = 2147483646
   )
   public void onTick(TickEvent.Pre event) {
      if (!this.checkNull() && this.canSwapInventory()) {
         ScreenHandler handler = mc.player.field_7512;
         float playerHealth = DamageUtil.getHealth(mc.player);
         this.isTotemInMainHand = (Boolean)this.mainhandTotem.getValue() && (double)playerHealth - DamageUtil.getCrystalDamage(mc.player) <= (double)2.0F;
         if (this.isTotemInMainHand) {
            ItemStack stack = mc.player.method_31548().method_5438((Integer)this.hotbarTotemSlot.getValue());
            if (stack.isEmpty() || stack.getItem() != Items.TOTEM_OF_UNDYING) {
               this.swapItemWithSlot(Items.TOTEM_OF_UNDYING, (Integer)this.hotbarTotemSlot.getValue(), (Boolean)this.fastSwap.getValue());
            }

            Managers.INVENTORY.setSelectedSlot((Integer)this.hotbarTotemSlot.getValue());
         }

         double potentialDamage = (double)0.5F;
         potentialDamage += (double)DamageUtil.getFallDamage(mc.player, (double)mc.player.field_6017, 1.0F);
         if ((Boolean)this.damageCheck.getValue()) {
            potentialDamage += DamageUtil.getCrystalDamage(mc.player);
         }

         this.isTotemInOffHand = (double)playerHealth - potentialDamage <= (double)(Float)this.healthConfig.getValue();
         if (this.isTotemInOffHand || !OffhandGappleModule.INSTANCE.isGappleInOffHand()) {
            Item offhandItem = mc.player.method_6079().getItem();
            Item requiredItem = this.isTotemInOffHand ? Items.TOTEM_OF_UNDYING : ((ItemMode)this.modeConfig.getValue()).getItem();
            if (!offhandItem.equals(requiredItem)) {
               int returnSlot = OffhandGappleModule.INSTANCE.getReturnSlot();
               if (offhandItem == Items.ENCHANTED_GOLDEN_APPLE && returnSlot != -1) {
                  Managers.INVENTORY.pickupSlot(handler, 45);
                  Managers.INVENTORY.pickupSlot(handler, InventoryUtil.getPacketSlotIndex(handler, returnSlot));
                  if (handler.getCursorStack().getItem().equals(requiredItem)) {
                     Managers.INVENTORY.pickupSlot(handler, 45);
                  } else {
                     this.swapItemWithSlot(requiredItem, 40, (Boolean)this.fastSwap.getValue());
                  }

               } else {
                  this.swapItemWithSlot(requiredItem, 40, (Boolean)this.fastSwap.getValue());
               }
            }
         }
      }
   }

   @EventListener
   public void onPacketInbound(PacketEvent.Inbound event) {
      if (!this.checkNull() && (Boolean)this.instantReplace.getValue()) {
         Packet var3 = event.getPacket();
         if (var3 instanceof EntityStatusS2CPacket) {
            EntityStatusS2CPacket packet = (EntityStatusS2CPacket)var3;
            if (packet.getEntity(mc.world) == mc.player && packet.getStatus() == 35) {
               ItemStack stack = mc.player.method_6079();
               DeathProtectionComponent deathProtectionComponent = (DeathProtectionComponent)stack.method_57824(DataComponentTypes.DEATH_PROTECTION);
               if (deathProtectionComponent == null) {
                  return;
               }

               stack.decrement(1);
               this.swapItemWithSlot(Items.TOTEM_OF_UNDYING, 40, (Boolean)this.fastSwap.getValue());
               this.clearedTotem = true;
            }
         }

         int offhandSlot = 45;
         Packet var8 = event.getPacket();
         if (var8 instanceof InventoryS2CPacket) {
            InventoryS2CPacket packet = (InventoryS2CPacket)var8;
            if (packet.getSyncId() == 0 && packet.getContents().size() > offhandSlot && ((ItemStack)packet.getContents().get(offhandSlot)).getItem().equals(Items.AIR) && this.clearedTotem) {
               event.cancel();
               this.clearedTotem = false;
            }
         }

      }
   }

   @EventListener
   public void onDeathProtect(DeathProtectionEvent event) {
      if ((Boolean)this.instantReplace.getValue()) {
         event.cancel();
      }

   }

   @Generated
   public boolean isTotemInOffHand() {
      return this.isTotemInOffHand;
   }

   @Generated
   public boolean isTotemInMainHand() {
      return this.isTotemInMainHand;
   }

   private static enum ItemMode {
      TOTEM(Items.TOTEM_OF_UNDYING),
      GAPPLE(Items.ENCHANTED_GOLDEN_APPLE),
      CRYSTAL(Items.END_CRYSTAL);

      private final Item item;

      @Generated
      private ItemMode(final Item item) {
         this.item = item;
      }

      @Generated
      public Item getItem() {
         return this.item;
      }

      // $FF: synthetic method
      private static ItemMode[] $values() {
         return new ItemMode[]{TOTEM, GAPPLE, CRYSTAL};
      }
   }
}
