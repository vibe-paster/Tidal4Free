package net.tidal.client.util.item;

import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;

public final class ArmorUtil {
   public static double getArmorValue(ItemStack stack) {
      double armorValue = (double)0.0F;
      if (!stack.method_57826(DataComponentTypes.ATTRIBUTE_MODIFIERS)) {
         return (double)0.0F;
      } else {
         AttributeModifiersComponent component = (AttributeModifiersComponent)stack.method_57824(DataComponentTypes.ATTRIBUTE_MODIFIERS);

         for(AttributeModifiersComponent.Entry modifier : component.modifiers()) {
            if (modifier.attribute() == EntityAttributes.ARMOR || modifier.attribute() == EntityAttributes.ARMOR_TOUGHNESS) {
               double e = modifier.modifier().value();
               double var10001;
               switch (modifier.modifier().operation()) {
                  case ADD_VALUE -> var10001 = e;
                  case ADD_MULTIPLIED_BASE -> var10001 = e * MinecraftClient.getInstance().player.method_45326(modifier.attribute());
                  case ADD_MULTIPLIED_TOTAL -> var10001 = e * armorValue;
                  default -> throw new MatchException((String)null, (Throwable)null);
               }

               armorValue += var10001;
            }
         }

         return armorValue;
      }
   }

   @Generated
   private ArmorUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
