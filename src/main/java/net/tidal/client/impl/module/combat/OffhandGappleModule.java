package net.tidal.client.impl.module.combat;

import lombok.Generated;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.client.impl.module.impl.InventorySwapModule;
import net.tidal.client.util.item.ItemUtil;
import net.tidal.client.util.world.BlockUtil;
import net.tidal.eventbus.annotation.EventListener;

public class OffhandGappleModule extends InventorySwapModule {
   public static OffhandGappleModule INSTANCE;
   Config<Boolean> fastSwap = (new BooleanConfig.Builder("FastSwap")).setDescription("Uses a faster swap method").setDefaultValue(false).build();
   Config<Boolean> swordConfig = (new BooleanConfig.Builder("Swords")).setDescription("Allows gapples in offhand when holding a sword").setDefaultValue(true).build();
   Config<Boolean> toolsConfig = (new BooleanConfig.Builder("Tools")).setDescription("Allows gapples in offhand when holding a tool").setDefaultValue(true).build();
   Config<Boolean> totemConfig = (new BooleanConfig.Builder("Totems")).setDescription("Allows gapples in offhand when holding a totem").setDefaultValue(true).build();
   private boolean isGappleInOffHand;
   private int returnSlot = -1;

   public OffhandGappleModule() {
      super("OffhandGapple", "Swaps golden apples into your offhand", GuiCategory.COMBAT);
      INSTANCE = this;
   }

   public String getModuleData() {
      return String.valueOf(InventoryUtil.getItemCount(Items.ENCHANTED_GOLDEN_APPLE));
   }

   @EventListener(
      priority = 2147483645
   )
   public void onTick(TickEvent.Pre event) {
      if (!this.checkNull() && !AutoTotemModule.INSTANCE.isTotemInOffHand()) {
         ItemStack stack = mc.player.method_6047();
         this.isGappleInOffHand = this.canEatWhileHolding(stack.getItem()) && mc.options.useKey.isPressed() && !this.isTargetingNonEatInteraction();
         if (this.isGappleInOffHand && !mc.player.method_6079().getItem().equals(Items.ENCHANTED_GOLDEN_APPLE)) {
            this.returnSlot = this.swapItemWithSlot(Items.ENCHANTED_GOLDEN_APPLE, 40, (Boolean)this.fastSwap.getValue());
         }
      }
   }

   private boolean canEatWhileHolding(Item item) {
      return (Boolean)this.swordConfig.getValue() && ItemUtil.isSword(item) || (Boolean)this.toolsConfig.getValue() && ItemUtil.isTool(item) || (Boolean)this.totemConfig.getValue() && item == Items.TOTEM_OF_UNDYING;
   }

   private boolean isTargetingNonEatInteraction() {
      HitResult var2 = mc.crosshairTarget;
      if (var2 instanceof BlockHitResult blockHitResult) {
         if (blockHitResult.method_17783() == Type.BLOCK && BlockUtil.isStorageBlock(blockHitResult.getBlockPos())) {
            return true;
         }
      }

      var2 = mc.crosshairTarget;
      boolean var10000;
      if (var2 instanceof EntityHitResult entityHitResult) {
         if (entityHitResult.getEntity() instanceof ItemFrameEntity) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   @Generated
   public Config<Boolean> getFastSwap() {
      return this.fastSwap;
   }

   @Generated
   public Config<Boolean> getSwordConfig() {
      return this.swordConfig;
   }

   @Generated
   public Config<Boolean> getToolsConfig() {
      return this.toolsConfig;
   }

   @Generated
   public Config<Boolean> getTotemConfig() {
      return this.totemConfig;
   }

   @Generated
   public boolean isGappleInOffHand() {
      return this.isGappleInOffHand;
   }

   @Generated
   public int getReturnSlot() {
      return this.returnSlot;
   }

   @Generated
   public void setReturnSlot(int returnSlot) {
      this.returnSlot = returnSlot;
   }
}
