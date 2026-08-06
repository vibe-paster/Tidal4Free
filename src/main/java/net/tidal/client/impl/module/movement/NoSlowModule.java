package net.tidal.client.impl.module.movement;

import net.minecraft.block.Blocks;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.ingame.SignEditScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.entity.SlowMovementEvent;
import net.tidal.client.impl.event.network.MovementFactorEvent;
import net.tidal.client.impl.event.network.PlayerUpdateEvent;
import net.tidal.client.impl.imixin.IKeyBinding;
import net.tidal.eventbus.annotation.EventListener;

public class NoSlowModule extends Toggleable {
   Config<ItemMode> itemMode;
   Config<Boolean> blockingConfig;
   Config<Boolean> sneakingConfig;
   Config<Boolean> crawlingConfig;
   Config<Boolean> soulSandConfig;
   Config<Boolean> honeyConfig;
   Config<Boolean> inventoryMoveConfig;

   public NoSlowModule() {
      super("NoSlow", new String[]{"NoSlowdown"}, "Prevents client from slowing the player", GuiCategory.MOVEMENT);
      this.itemMode = (new EnumConfig.Builder<ItemMode>("Item")).setValues(NoSlowModule.ItemMode.values()).setDescription("Removes the slowdown from consuming items").setDefaultValue(NoSlowModule.ItemMode.NORMAL).build();
      this.blockingConfig = (new BooleanConfig.Builder("Blocking")).setDescription("Removes the slowdown from blocking with a shield").setDefaultValue(false).build();
      this.sneakingConfig = (new BooleanConfig.Builder("Sneaking")).setDescription("Removes the slowdown from sneaking").setDefaultValue(false).build();
      this.crawlingConfig = (new BooleanConfig.Builder("Crawling")).setDescription("Removes the slowdown from crawling").setDefaultValue(false).build();
      this.soulSandConfig = (new BooleanConfig.Builder("SoulSand")).setDescription("Removes the slowdown when walking on soul sand").setDefaultValue(false).build();
      this.honeyConfig = (new BooleanConfig.Builder("Honey")).setDescription("Removes the slowdown when walking on honey").setDefaultValue(false).build();
      this.inventoryMoveConfig = (new BooleanConfig.Builder("InventoryMove")).setDescription("Allows the player to move while inventories or menus are open").setDefaultValue(true).build();
   }

   @EventListener
   public void onTickPre(TickEvent.Pre event) {
      if (!this.checkNull()) {
         if ((Boolean)this.inventoryMoveConfig.getValue() && mc.currentScreen != null && !(mc.currentScreen instanceof ChatScreen) && !(mc.currentScreen instanceof SignEditScreen) && !(mc.currentScreen instanceof DeathScreen)) {
            long handle = mc.getWindow().getHandle();
            KeyBinding[] keys = new KeyBinding[]{mc.options.jumpKey, mc.options.forwardKey, mc.options.backKey, mc.options.rightKey, mc.options.leftKey};

            for(KeyBinding binding : keys) {
               binding.setPressed(InputUtil.isKeyPressed(handle, ((IKeyBinding)binding).getBoundKey().getCode()));
            }
         }

      }
   }

   @EventListener
   public void onPlayerUpdate(PlayerUpdateEvent.Pre event) {
      if (this.itemMode.getValue() == NoSlowModule.ItemMode.GRIM_V2 && this.shouldCancelSlowedDown()) {
         if (mc.player.method_6058() == Hand.OFF_HAND && !this.canUseItem(mc.player.method_6047())) {
            this.sendSequencedPacket((id) -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, id, mc.player.method_36454(), mc.player.method_36455()));
         } else if (!this.canUseItem(mc.player.method_6079())) {
            this.sendSequencedPacket((id) -> new PlayerInteractItemC2SPacket(Hand.OFF_HAND, id, mc.player.method_36454(), mc.player.method_36455()));
         }
      }

   }

   @EventListener
   public void onItemSlowdown(MovementFactorEvent.Item event) {
      if (this.shouldCancelSlowedDown()) {
         event.cancel();
      }

   }

   @EventListener
   public void onSlowdown(MovementFactorEvent.Slowdown event) {
      if ((Boolean)this.sneakingConfig.getValue() && mc.player.method_5715() || (Boolean)this.crawlingConfig.getValue() && mc.player.method_20448()) {
         event.cancel();
      }

   }

   @EventListener
   public void onSlowMovement(SlowMovementEvent.Block event) {
      if ((Boolean)this.soulSandConfig.getValue() && event.getBlock() == Blocks.SOUL_SAND || (Boolean)this.honeyConfig.getValue() && event.getBlock() == Blocks.HONEY_BLOCK) {
         event.cancel();
      }

   }

   private boolean canUseItem(ItemStack stack) {
      return stack.method_57353().contains(DataComponentTypes.FOOD) || stack.getItem() == Items.BOW || stack.getItem() == Items.CROSSBOW || stack.getItem() == Items.SHIELD || stack.getItem() == Items.ENDER_PEARL;
   }

   public boolean shouldCancelSlowedDown() {
      if (this.itemMode.getValue() == NoSlowModule.ItemMode.GRIM_V3 && !this.canBypassGrimUseTime()) {
         return false;
      } else {
         return mc.player.method_6115() && this.itemMode.getValue() != NoSlowModule.ItemMode.OFF || mc.player.method_6039() && (Boolean)this.blockingConfig.getValue();
      }
   }

   private boolean canBypassGrimUseTime() {
      return mc.player.method_6014() < 5 || mc.player.method_6048() > 1 && mc.player.method_6048() % 2 != 0;
   }

   private static enum ItemMode {
      NORMAL,
      STRICT,
      GRIM_V2,
      GRIM_V3,
      OFF;

      // $FF: synthetic method
      private static ItemMode[] $values() {
         return new ItemMode[]{NORMAL, STRICT, GRIM_V2, GRIM_V3, OFF};
      }
   }
}
