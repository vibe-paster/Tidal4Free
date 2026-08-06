package net.tidal.client.impl.module.combat;

import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.client.impl.inventory.ItemSlot;
import net.tidal.client.util.item.EnchantUtil;

public class MaceSpoofModule extends AuraModule {
   public static MaceSpoofModule INSTANCE;
   Config<Float> minBonusDamage = (new NumberConfig.Builder("MinDamage")).setMin(1.0F).setMax(36.0F).setDefaultValue(4.0F).setDescription("The minimum fall bonus damage before attacking").build();
   Config<Boolean> maceBreach = (new BooleanConfig.Builder("BreachSwap")).setDescription("Swaps to mace before attacking to apply breach effect").setDefaultValue(false).build();
   private static final float MIN_FALL_DISTANCE = 1.5F;

   public MaceSpoofModule() {
      super("MaceSpoof", "Automatically attacks nearby entities with a mace during a good fall-damage window", GuiCategory.COMBAT);
      INSTANCE = this;
   }

   protected ItemSlot getAuraWeaponSlot() {
      float fallDist = Managers.FALL_DIST.getFallDistance();
      if (fallDist <= 1.5F) {
         return null;
      } else {
         ItemSlot maceItem = InventoryUtil.getItem(Items.MACE);
         float damage = this.getMaceBonusDamage(fallDist, maceItem.getItemStack());
         return damage >= (Float)this.minBonusDamage.getValue() ? maceItem : null;
      }
   }

   private float getMaceBonusDamage(float fallDistance, ItemStack itemStack) {
      int densityLevel = EnchantUtil.getLevel(Enchantments.DENSITY, itemStack);
      int h = (int)Math.floor((double)Math.max(0.0F, fallDistance));
      float i = (float)h <= 3.0F ? 4.0F * (float)h : ((float)h <= 8.0F ? 12.0F + 2.0F * ((float)h - 3.0F) : 22.0F + (float)h - 8.0F);
      float damage = 6.0F + i;
      if (densityLevel > 0) {
         damage += 0.5F * (float)densityLevel * (float)h;
      }

      return damage;
   }
}
