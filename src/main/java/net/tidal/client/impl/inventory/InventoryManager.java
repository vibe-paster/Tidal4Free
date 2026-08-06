package net.tidal.client.impl.inventory;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import lombok.Generated;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.tidal.client.impl.event.WorldEvent;
import net.tidal.client.impl.event.entity.EntityDeathEvent;
import net.tidal.client.impl.event.entity.player.InsertStackEvent;
import net.tidal.client.impl.event.item.ItemUseEvent;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.impl.event.network.SetHandEvent;
import net.tidal.client.impl.module.client.InventoryModule;
import net.tidal.client.impl.network.NetworkHandler;
import net.tidal.eventbus.EventBus;
import net.tidal.eventbus.annotation.EventListener;

public class InventoryManager extends NetworkHandler {
   private final InventoryModule inventoryConfig;
   private final Deque<SwapFrame> swapStack;
   private final SwapData.Mutable multitick;
   private final List<SwapData> trackedHotbar;
   private final List<SwapData> trackedInventory;
   private boolean usingItem;
   private int serverSlot;

   public InventoryManager() {
      super("Inventory");
      this.inventoryConfig = InventoryModule.INSTANCE;
      this.swapStack = new ArrayDeque();
      this.multitick = new SwapData.Mutable();
      this.trackedHotbar = new CopyOnWriteArrayList();
      this.trackedInventory = new CopyOnWriteArrayList();
      EventBus.INSTANCE.subscribe(this);
   }

   @EventListener
   public void onWorldDisconnect(WorldEvent.Disconnect event) {
      this.trackedInventory.clear();
      this.trackedHotbar.clear();
   }

   @EventListener
   public void onDeath(EntityDeathEvent event) {
      if (event.getEntity() == mc.player) {
         this.trackedInventory.clear();
         this.trackedHotbar.clear();
      }

   }

   @EventListener
   public void onPacketInbound(PacketEvent.Inbound event) {
      if (!this.checkNull()) {
         Packet var4 = event.getPacket();
         if (var4 instanceof UpdateSelectedSlotS2CPacket) {
            UpdateSelectedSlotS2CPacket var2 = (UpdateSelectedSlotS2CPacket)var4;
            UpdateSelectedSlotS2CPacket var10000 = var2;

            try {
               var18 = var10000.slot();
            } catch (Throwable var7) {
               throw new MatchException(var7.toString(), var7);
            }

            int slot = var18;
            this.serverSlot = slot;
         }

         Packet slot = event.getPacket();
         if (slot instanceof PlayerActionC2SPacket) {
            PlayerActionC2SPacket packet = (PlayerActionC2SPacket)slot;
            if (packet.getAction() == Action.RELEASE_USE_ITEM && this.multitick.isSwapped() && this.usingItem) {
               int slot = this.multitick.getSlotTo();
               if (this.serverSlot != slot) {
                  this.sendPacket(new UpdateSelectedSlotC2SPacket(slot));
               }

               this.usingItem = false;
            }
         }

         slot = event.getPacket();
         if (slot instanceof ScreenHandlerSlotUpdateS2CPacket) {
            ScreenHandlerSlotUpdateS2CPacket packet = (ScreenHandlerSlotUpdateS2CPacket)slot;
            if (!InventoryUtil.isInInventoryScreen()) {
               int slot = packet.getSlot();
               if (packet.getStack().isEmpty() || !PlayerInventory.isValidHotbarIndex(slot)) {
                  return;
               }

               for(SwapData data : this.trackedHotbar) {
                  if (data.getSwapTime() > 500L) {
                     this.trackedHotbar.remove(data);
                  } else if (data.getSlotTo() == slot || data.getSlotFrom() == slot) {
                     ItemStack preStack = data.getPreHotbar().getStack(slot);
                     if (!ItemStack.areItemsEqual(preStack, packet.getStack())) {
                        event.cancel();
                        return;
                     }
                  }
               }

               for(SwapData data : this.trackedInventory) {
                  if (data.getSlotTo() == slot || data.getSlotFrom() == slot) {
                     ItemStack preStack = data.getPreHotbar().getStack(slot);
                     if (!ItemStack.areItemsEqual(preStack, packet.getStack())) {
                        event.cancel();
                        return;
                     }
                  }
               }
            }
         }

      }
   }

   @EventListener
   public void onPacketOutbound(PacketEvent.Outbound event) {
      Packet var3 = event.getPacket();
      if (var3 instanceof UpdateSelectedSlotC2SPacket packet) {
         int packetSlot = packet.getSelectedSlot();
         if (this.serverSlot == packetSlot) {
            event.cancel();
            return;
         }

         this.serverSlot = packetSlot;
      }

   }

   @EventListener
   public void onSetHand(SetHandEvent event) {
      if (this.multitick.isSwapped() && this.isSilentSwapping()) {
         this.sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.method_31548().selectedSlot));
         this.usingItem = true;
      }

   }

   @EventListener
   public void onItemUseOnBlock(ItemUseEvent.Block event) {
      SwapFrame frame = (SwapFrame)this.swapStack.peek();
      if (mc.player != null && frame != null) {
         event.cancel();
         event.setItemStack(mc.player.method_31548().method_5438(frame.slotTo()));
      }

   }

   @EventListener
   public void onInsertStack(InsertStackEvent event) {
      if (!mc.isInSingleplayer() && !this.trackedInventory.isEmpty() && PlayerInventory.isValidHotbarIndex(event.getSlot())) {
         for(SwapData data : this.trackedInventory) {
            if (data.getSwapTime() <= 500L) {
               if (data.getSlotTo() == event.getSlot() || data.getSlotFrom() == event.getSlot()) {
                  event.cancel();
                  return;
               }
            } else {
               this.trackedInventory.remove(data);
            }
         }

      }
   }

   public boolean isSilentSwapping() {
      return mc.player != null && mc.player.method_31548().selectedSlot != this.serverSlot;
   }

   public void setSelectedSlot(int slot) {
      if (slot != mc.player.method_31548().selectedSlot) {
         mc.player.method_31548().setSelectedSlot(slot);
      }

      if (slot != this.serverSlot) {
         this.sendPacket(new UpdateSelectedSlotC2SPacket(slot));
      }

   }

   public boolean startSwap(int itemSlot) {
      return this.startSwap(itemSlot, this.inventoryConfig.getSilentSwapType());
   }

   public boolean startSwap(int itemSlot, SilentSwapType swapType) {
      PlayerInventory playerInventory = mc.player.method_31548();
      if (swapType == SilentSwapType.HOTBAR && !PlayerInventory.isValidHotbarIndex(itemSlot)) {
         return false;
      } else {
         SwapFrame top = (SwapFrame)this.swapStack.peek();
         int activeSlot = top == null ? playerInventory.selectedSlot : top.slotTo();
         if (activeSlot == itemSlot) {
            this.swapStack.push(new SwapFrame(activeSlot, activeSlot, swapType));
            return true;
         } else {
            HotbarCache swapCache = new HotbarCache(playerInventory, true);
            int fromSlot = this.multitick.isSwapped() && !mc.player.method_6115() ? this.multitick.getSlotTo() : activeSlot;
            this.swapStack.push(new SwapFrame(fromSlot, itemSlot, swapType));
            SwapData data = new SwapData(swapCache, itemSlot, fromSlot);
            switch (swapType) {
               case HOTBAR:
                  this.sendPacket(new UpdateSelectedSlotC2SPacket(itemSlot));
                  this.trackedHotbar.add(data);
                  break;
               case INVENTORY:
                  this.internalSwapSlot(itemSlot, fromSlot);
                  this.trackedInventory.add(data);
            }

            return true;
         }
      }
   }

   public void endSwap() {
      this.endSwap(this.inventoryConfig.getSilentSwapType());
   }

   public void endSwap(SilentSwapType swapType) {
      if (!this.swapStack.isEmpty()) {
         SwapFrame frame = (SwapFrame)this.swapStack.pop();
         if (frame.slotFrom() != frame.slotTo()) {
            PlayerInventory playerInventory = mc.player.method_31548();
            switch (frame.swapType()) {
               case HOTBAR:
                  if (this.isSilentSwapping()) {
                     SwapFrame outer = (SwapFrame)this.swapStack.peek();
                     int returnSlot = outer != null ? outer.slotTo() : (this.multitick.isSwapped() && !mc.player.method_6115() ? this.multitick.getSlotTo() : playerInventory.selectedSlot);
                     this.sendPacket(new UpdateSelectedSlotC2SPacket(returnSlot));
                  }
                  break;
               case INVENTORY:
                  this.internalSwapSlot(frame.slotTo(), frame.slotFrom());
            }

         }
      }
   }

   public boolean startMultitickSwap(int itemSlot) {
      if (this.swapStack.isEmpty() && !this.usingItem && PlayerInventory.isValidHotbarIndex(itemSlot)) {
         this.multitick.setSwapped(true);
         this.multitick.setSlotTo(itemSlot);
         if (this.serverSlot != itemSlot) {
            this.sendPacket(new UpdateSelectedSlotC2SPacket(itemSlot));
         }

         return true;
      } else {
         return false;
      }
   }

   public void endMultitickSwap() {
      if (this.multitick.isSwapped()) {
         this.usingItem = false;
         if (this.isSilentSwapping()) {
            this.sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.method_31548().selectedSlot));
         }

         this.multitick.reset();
      }
   }

   public void clickSwap(int fromSlot, int toSlot, Item item) {
      ScreenHandler handler = mc.player.field_7512;
      int slot = InventoryUtil.getPacketSlotIndex(handler, fromSlot);
      if (!handler.getCursorStack().getItem().equals(item)) {
         this.pickupSlot(handler, slot);
      }

      if (handler.getCursorStack().getItem().equals(item)) {
         this.pickupSlot(handler, toSlot);
      }

      if (!handler.getCursorStack().isEmpty()) {
         this.pickupSlot(handler, slot);
      }

   }

   public void swap(int fromSlot, int toSlot) {
      ScreenHandler handler = mc.player.field_7512;
      int slot = InventoryUtil.getPacketSlotIndex(handler, fromSlot);
      this.swapSlot(handler, slot, toSlot);
   }

   public void pickupSlot(ScreenHandler handler, int slot) {
      mc.interactionManager.clickSlot(handler.syncId, slot, 0, SlotActionType.PICKUP, mc.player);
   }

   public void swapSlot(ScreenHandler handler, int slot1, int slot2) {
      mc.interactionManager.clickSlot(handler.syncId, slot1, slot2, SlotActionType.SWAP, mc.player);
   }

   private void internalPickupSlot(int slot) {
      ScreenHandler screenHandler = mc.player.field_7498;
   }

   private void internalSwapSlot(int slot1, int slot2) {
      ScreenHandler screenHandler = mc.player.field_7498;
      ItemStack stack1 = ((Slot)screenHandler.slots.get(slot1)).getStack();
      ItemStack stack2 = ((Slot)screenHandler.slots.get(slot2)).getStack();
      Int2ObjectMap<ItemStack> int2ObjectMap = new Int2ObjectOpenHashMap();
      int2ObjectMap.put(slot1, stack2.copy());
      int2ObjectMap.put(slot2, stack1.copy());
      int slot = InventoryUtil.getPacketSlotIndex(screenHandler, slot1);
      this.sendPacket(new ClickSlotC2SPacket(screenHandler.syncId, screenHandler.getRevision(), slot, slot2, SlotActionType.SWAP, screenHandler.getCursorStack().copy(), int2ObjectMap));
   }

   public boolean isHolding(Item item, Hand hand) {
      ItemStack holdingStack = this.isSilentSwapping() && hand == Hand.MAIN_HAND ? this.getServerStack() : mc.player.method_5998(hand);
      return holdingStack.getItem().equals(item);
   }

   public ItemStack getServerStack() {
      return mc.player.method_31548().method_5438(this.serverSlot);
   }

   @Generated
   public InventoryModule getInventoryConfig() {
      return this.inventoryConfig;
   }

   @Generated
   public Deque<SwapFrame> getSwapStack() {
      return this.swapStack;
   }

   @Generated
   public SwapData.Mutable getMultitick() {
      return this.multitick;
   }

   @Generated
   public List<SwapData> getTrackedHotbar() {
      return this.trackedHotbar;
   }

   @Generated
   public List<SwapData> getTrackedInventory() {
      return this.trackedInventory;
   }

   @Generated
   public boolean isUsingItem() {
      return this.usingItem;
   }

   @Generated
   public int getServerSlot() {
      return this.serverSlot;
   }

   private static record SwapFrame(int slotFrom, int slotTo, SilentSwapType swapType) {
   }
}
