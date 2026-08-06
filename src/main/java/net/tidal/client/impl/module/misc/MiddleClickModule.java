package net.tidal.client.impl.module.misc;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.InputEvent;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.client.util.world.RaytraceUtil;
import net.tidal.eventbus.annotation.EventListener;

public class MiddleClickModule extends Toggleable {
   Config<Boolean> pearlConfig = (new BooleanConfig.Builder("Pearl")).setDescription("Middle click to throw a pearl").setDefaultValue(true).build();
   Config<Boolean> friendConfig = (new BooleanConfig.Builder("Friend")).setDescription("Middle click to friend a player").setDefaultValue(false).build();
   Config<Boolean> fireworkConfig = (new BooleanConfig.Builder("Firework")).setDescription("Middle click to boost an elytra using a firework").setDefaultValue(false).build();

   public MiddleClickModule() {
      super("MiddleClick", "Middle click to perform an action", GuiCategory.MISCELLANEOUS);
   }

   @EventListener
   public void onInput(InputEvent.Mouse event) {
      if (!this.checkNull()) {
         if (event.getButton() == 2 && event.getAction() == 1) {
            HitResult raytrace = RaytraceUtil.raycastFromCamera(mc.player.method_55755());
            if (raytrace != null && raytrace.getType() == Type.ENTITY) {
               EntityHitResult hitResult = (EntityHitResult)raytrace;
               Entity var5 = hitResult.getEntity();
               if (var5 instanceof PlayerEntity) {
                  PlayerEntity player = (PlayerEntity)var5;
                  if ((Boolean)this.friendConfig.getValue()) {
                     Managers.SOCIAL.toggleFriend(player.method_5477().getString());
                     return;
                  }
               }
            }

            if (mc.player.method_6128() && (Boolean)this.fireworkConfig.getValue()) {
               this.useItem(Items.FIREWORK_ROCKET);
               return;
            }

            if ((Boolean)this.pearlConfig.getValue()) {
               this.useItem(Items.ENDER_PEARL);
            }
         }

      }
   }

   private void useItem(Item item) {
      int slot = InventoryUtil.getItemSlot(item);
      if (slot != -1 && Managers.INVENTORY.startSwap(slot)) {
         mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
         Managers.INVENTORY.endSwap();
      }
   }
}
