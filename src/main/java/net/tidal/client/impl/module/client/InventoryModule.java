package net.tidal.client.impl.module.client;

import lombok.Generated;
import net.minecraft.item.FilledMapItem;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.ConfigGroup;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.module.Concurrent;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.event.gui.screen.MouseDraggedEvent;
import net.tidal.client.impl.event.gui.screen.RenderTooltipEvent;
import net.tidal.client.impl.inventory.SilentSwapType;
import net.tidal.eventbus.annotation.EventListener;

public class InventoryModule extends Concurrent {
   public static InventoryModule INSTANCE;
   Config<SilentSwapType> silentSwap;
   Config<Boolean> assumeEnchanted;
   Config<Boolean> dragQuickMove;
   Config<Boolean> mapTooltips;
   Config<Boolean> shulkerTooltips;
   Config<Void> tooltipsConfig;

   public InventoryModule() {
      super("Inventory", "Manages inventory interactions", GuiCategory.CLIENT);
      this.silentSwap = (new EnumConfig.Builder<SilentSwapType>("SilentSwap")).setValues(SilentSwapType.values()).setDescription("The mode for silent swapping to items").setDefaultValue(SilentSwapType.HOTBAR).build();
      this.assumeEnchanted = (new BooleanConfig.Builder("AssumeBestArmor")).setDescription("Assumes that all enemy armor is max enchanted").setDefaultValue(false).build();
      this.dragQuickMove = (new BooleanConfig.Builder("DragQuickMove")).setDescription("Allows you to drag quick move items in the inventory").setDefaultValue(false).build();
      this.mapTooltips = (new BooleanConfig.Builder("Maps")).setDescription("Shows contents of maps in the inventory screen").setDefaultValue(false).build();
      this.shulkerTooltips = (new BooleanConfig.Builder("Shulkers")).setDescription("Shows contents of shulkers in the inventory screen").setDefaultValue(false).build();
      this.tooltipsConfig = (new ConfigGroup.Builder("Tooltips")).addAll(this.mapTooltips, this.shulkerTooltips).setDescription("Shows extra tooltips in the inventory screen").build();
      INSTANCE = this;
   }

   @EventListener
   public void onRenderTooltip(RenderTooltipEvent event) {
      if ((Boolean)this.mapTooltips.getValue() && event.getStack().getItem() instanceof FilledMapItem) {
      }

   }

   @EventListener
   public void onMouseDragged(MouseDraggedEvent event) {
      if ((Boolean)this.dragQuickMove.getValue()) {
         event.cancel();
      }

   }

   public SilentSwapType getSilentSwapType() {
      return this.silentSwap.getValue();
   }

   @Generated
   public Config<SilentSwapType> getSilentSwap() {
      return this.silentSwap;
   }

   @Generated
   public Config<Boolean> getAssumeEnchanted() {
      return this.assumeEnchanted;
   }

   @Generated
   public Config<Boolean> getDragQuickMove() {
      return this.dragQuickMove;
   }

   @Generated
   public Config<Boolean> getMapTooltips() {
      return this.mapTooltips;
   }

   @Generated
   public Config<Boolean> getShulkerTooltips() {
      return this.shulkerTooltips;
   }

   @Generated
   public Config<Void> getTooltipsConfig() {
      return this.tooltipsConfig;
   }
}
