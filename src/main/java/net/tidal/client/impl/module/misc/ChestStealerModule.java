package net.tidal.client.impl.module.misc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ShulkerBoxScreenHandler;
import net.minecraft.text.Text;
import net.minecraft.text.TextContent;
import net.minecraft.text.TranslatableTextContent;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.StringConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.combat.PvpKit;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.eventbus.annotation.EventListener;

public class ChestStealerModule extends Toggleable {
   private static ChestStealerModule INSTANCE;
   Config<String> kit = (new StringConfig.Builder("Kit")).setDescription("The kit to match against - see .kit save <name>. Falls back to the first saved kit if left blank or unmatched").setDefaultValue("").build();
   Config<Boolean> topUpStacks = (new BooleanConfig.Builder("TopUpStacks")).setDescription("Also tops up partial stacks of items you already have the right item type for").setDefaultValue(true).build();
   Config<Boolean> closeOnDone = (new BooleanConfig.Builder("CloseOnDone")).setDescription("Closes the container once the kit is fully restored").setDefaultValue(false).build();
   private boolean firedThisContainer;

   public ChestStealerModule() {
      super("ChestStealer", "Instantly restores a saved kit from an open container", GuiCategory.MISCELLANEOUS);
      INSTANCE = this;
   }

   public static ChestStealerModule getInstance() {
      return INSTANCE;
   }

   public void onDisable() {
      this.firedThisContainer = false;
   }

   @EventListener
   public void onTick(TickEvent.Pre event) {
      if (!this.checkNull() && this.isEligibleContainerOpen()) {
         if (!this.firedThisContainer) {
            this.firedThisContainer = true;
            this.rekit();
         }
      } else {
         this.firedThisContainer = false;
      }
   }

   private boolean isEligibleContainerOpen() {
      ScreenHandler handler = mc.player.field_7512;
      if (!(handler instanceof GenericContainerScreenHandler) && !(handler instanceof ShulkerBoxScreenHandler)) {
         return false;
      } else {
         return !this.isEnderChest();
      }
   }

   private boolean isEnderChest() {
      Screen var2 = mc.currentScreen;
      if (var2 instanceof HandledScreen<?> screen) {
         Text title = screen.method_25440();
         TextContent var4 = title.getContent();
         if (var4 instanceof TranslatableTextContent translatable) {
            return "container.enderchest".equals(translatable.getKey());
         } else {
            return title.getString().equalsIgnoreCase("Ender Chest");
         }
      } else {
         return false;
      }
   }

   private void rekit() {
      PvpKit activeKit = this.findKit();
      if (activeKit != null && mc.player.field_7512.getCursorStack().isEmpty()) {
         for(Move move : this.plan(activeKit)) {
            this.execute(move);
         }

         if ((Boolean)this.closeOnDone.getValue()) {
            mc.setScreen((Screen)null);
         }

      }
   }

   private PvpKit findKit() {
      PvpKit first = null;

      for(PvpKit candidate : Managers.KIT.getKits()) {
         if (first == null) {
            first = candidate;
         }

         if (candidate.getName().equalsIgnoreCase(this.kit.getValue())) {
            return candidate;
         }
      }

      return first;
   }

   private List<Move> plan(PvpKit activeKit) {
      ScreenHandler handler = mc.player.field_7512;
      int containerCount = handler.slots.size() - 36;
      Usage usage = new Usage(handler, containerCount);
      List<Move> moves = new ArrayList();
      Map<Integer, ItemStack> freshlyPlaced = new HashMap();

      for(int target = 0; target < 36; ++target) {
         Item want = activeKit.getStack(target);
         if (want != Items.AIR) {
            ItemStack current = mc.player.method_31548().method_5438(target);
            if (current.isEmpty() || current.getItem() != want) {
               int src = usage.bestSource(want);
               if (src != -1) {
                  freshlyPlaced.put(target, handler.getSlot(src).getStack());
                  moves.add(new Move(src, target, false));
                  usage.consumeAll(src);
               }
            }
         }
      }

      if ((Boolean)this.topUpStacks.getValue()) {
         for(int target = 0; target < 36; ++target) {
            Item want = activeKit.getStack(target);
            if (want != Items.AIR) {
               ItemStack current = (ItemStack)freshlyPlaced.getOrDefault(target, mc.player.method_31548().method_5438(target));
               if (!current.isEmpty() && current.getItem() == want && current.isStackable()) {
                  int need = current.getMaxCount() - current.getCount();
                  int src;
                  if (need > 0) {
                     while(need > 0 && (src = usage.bestSource(want)) != -1) {
                        int avail = usage.remaining(src);
                        moves.add(new Move(src, target, true));
                        int used = Math.min(need, avail);
                        usage.consume(src, used);
                        need -= used;
                     }
                  }
               }
            }
         }
      }

      return moves;
   }

   private void execute(Move move) {
      ScreenHandler handler = mc.player.field_7512;
      int containerCount = handler.slots.size() - 36;
      if (!move.topUp() && move.target() <= 8) {
         Managers.INVENTORY.swapSlot(handler, move.source(), move.target());
      } else {
         int targetSlot = handlerSlot(move.target(), containerCount);
         boolean targetEmpty = handler.getSlot(targetSlot).getStack().isEmpty();
         Managers.INVENTORY.pickupSlot(handler, move.source());
         Managers.INVENTORY.pickupSlot(handler, targetSlot);
         if (!targetEmpty) {
            Managers.INVENTORY.pickupSlot(handler, move.source());
         }

      }
   }

   private static int handlerSlot(int invIndex, int containerCount) {
      return invIndex <= 8 ? containerCount + 27 + invIndex : containerCount + (invIndex - 9);
   }

   private static record Move(int source, int target, boolean topUp) {
   }

   private static final class Usage {
      private final ScreenHandler handler;
      private final int containerCount;
      private final Map<Integer, Integer> remaining = new HashMap();

      Usage(ScreenHandler handler, int containerCount) {
         this.handler = handler;
         this.containerCount = containerCount;
      }

      int remaining(int slot) {
         return (Integer)this.remaining.computeIfAbsent(slot, (i) -> this.handler.getSlot(i).getStack().getCount());
      }

      int bestSource(Item want) {
         int best = -1;
         int bestCount = 0;

         for(int i = 0; i < this.containerCount; ++i) {
            ItemStack stack = this.handler.getSlot(i).getStack();
            if (!stack.isEmpty() && stack.getItem() == want) {
               int count = this.remaining(i);
               if (count > bestCount) {
                  bestCount = count;
                  best = i;
               }
            }
         }

         return best;
      }

      void consume(int slot, int amount) {
         this.remaining.put(slot, Math.max(0, this.remaining(slot) - amount));
      }

      void consumeAll(int slot) {
         this.remaining.put(slot, 0);
      }
   }
}
