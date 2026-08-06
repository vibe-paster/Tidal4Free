package net.tidal.client.impl.module.combat;

import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;
import lombok.Generated;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.ConfigGroup;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.network.PlayerUpdateEvent;
import net.tidal.client.impl.interact.InteractDirection;
import net.tidal.client.impl.interact.PlaceInteraction;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.client.impl.module.combat.anchor.AnchorData;
import net.tidal.client.impl.module.combat.anchor.AnchorManager;
import net.tidal.client.impl.module.combat.anchor.AnchorScanner;
import net.tidal.client.impl.module.impl.PlacerModule;
import net.tidal.client.impl.rotation.Rotation;
import net.tidal.client.impl.rotation.RotationUtil;
import net.tidal.eventbus.annotation.EventListener;

public class AnchorAuraModule extends PlacerModule {
   Config<Integer> timeout = (new NumberConfig.Builder("Timeout")).setMin(50).setDefaultValue(250).setMax(2000).setDescription("The time we will use before we consider a anchor unbreakable.").build();
   Config<Float> maxSelfPlace = (new NumberConfig.Builder("MaxSelfPlace")).setMin(0.0F).setDefaultValue(8.0F).setMax(36.0F).setDescription("If self damage is over this value a position will not be considered.").build();
   Config<Float> minDamage = (new NumberConfig.Builder("MinDamage")).setMin(0.0F).setDefaultValue(7.0F).setMax(36.0F).setDescription("Minimum damage a position needs to deal to a player to be valid").build();
   Config<Void> place;
   Config<Float> maxSelfBreak;
   Config<Float> minBreakDamage;
   Config<Void> explode;
   Config<Float> rangeConfig;
   Config<Float> anchorRangeConfig;
   Config<Boolean> ignoreTerrain;
   Config<Integer> extrapolateConfig;
   private final AnchorManager manager;
   private final Map<BlockPos, AnchorData> placed;
   private Collection<AnchorData> latestData;

   public AnchorAuraModule() {
      super("AnchorAura", "Automatically places and explodes anchors", GuiCategory.COMBAT);
      this.place = (new ConfigGroup.Builder("Place")).addAll(this.maxSelfPlace, this.minDamage).build();
      this.maxSelfBreak = (new NumberConfig.Builder("MaxSelfPlace")).setMin(0.0F).setDefaultValue(10.0F).setMax(36.0F).setDescription("If self damage is over this value a position will not be considered.").build();
      this.minBreakDamage = (new NumberConfig.Builder("MinBreakDmg")).setMin(0.0F).setDefaultValue(2.0F).setMax(36.0F).setDescription("Minimum damage a position needs to deal to a player to be valid").build();
      this.explode = (new ConfigGroup.Builder("Break")).addAll(this.maxSelfBreak, this.minBreakDamage).build();
      this.rangeConfig = (new NumberConfig.Builder("Range")).setMin(0.0F).setDefaultValue(8.0F).setMax(12.0F).setFormat("m").setDescription("Range to find targets").build();
      this.anchorRangeConfig = (new NumberConfig.Builder("AnchorRange")).setMin(0.0F).setDefaultValue(4.0F).setMax(6.0F).setFormat("m").setDescription("Range to explode anchors").build();
      this.ignoreTerrain = (new BooleanConfig.Builder("IgnoreTerrain")).setDefaultValue(true).build();
      this.extrapolateConfig = (new NumberConfig.Builder("Extrapolate")).setMin(0).setDefaultValue(0).setMax(20).setDescription("Extrapolation for movement").build();
      this.placed = new TreeMap();
      this.manager = new AnchorManager(this);
   }

   @EventListener
   public void onTick_Pre(TickEvent.Pre event) {
      this.latestData = null;
      if (!this.checkNull()) {
         this.latestData = (Collection)this.manager.getResults();
      }
   }

   @EventListener
   public void onUpdate(PlayerUpdateEvent.Pre event) {
      Iterator<Map.Entry<BlockPos, AnchorData>> it = this.placed.entrySet().iterator();

      while(it.hasNext()) {
         AnchorData data = (AnchorData)((Map.Entry)it.next()).getValue();
         if (System.currentTimeMillis() - data.getTime() > (long)(Integer)this.timeout.getValue()) {
            it.remove();
         } else if (!Managers.INTERACT.check(data.getPos())) {
            boolean[] place = this.place(data);
            if (place[1]) {
               it.remove();
               return;
            }
         }
      }

      if (this.latestData != null) {
         for(AnchorData data : this.latestData) {
            BlockPos pos = data.getPos();
            if (data.isAnchor()) {
               PlayerEntity target = data.getTarget();
               BlockState state = mc.world.method_8320(pos);
               if (state.method_26204() != Blocks.RESPAWN_ANCHOR) {
                  continue;
               }

               AnchorScanner scanner = this.manager.getScanner();
               float damage = scanner.getDamage(pos, target);
               float selfDamage = scanner.getDamage(pos, mc.player);
               if (selfDamage > (Float)this.maxSelfBreak.getValue()) {
                  continue;
               }

               if (damage > (Float)this.minBreakDamage.getValue() || damage > target.method_6032() + target.method_6067()) {
                  this.placed.put(pos, data.copy());
               }
               break;
            }

            int slot = InventoryUtil.getItemSlot(Items.RESPAWN_ANCHOR);
            if (slot != -1 && this.runSingleBlockPlacement(pos, Blocks.RESPAWN_ANCHOR, slot)) {
               this.placed.put(pos, data.copy());
            }
            break;
         }

      }
   }

   public boolean[] place(AnchorData data) {
      boolean[] result = new boolean[]{false, false};
      BlockState state = mc.world.method_8320(data.getPos());
      if (state.method_26204() != Blocks.RESPAWN_ANCHOR) {
         return result;
      } else {
         int charges = (Integer)state.method_11654(RespawnAnchorBlock.CHARGES);
         int slot;
         if (charges <= 0) {
            slot = InventoryUtil.getHotbarItem(Items.GLOWSTONE).getSlot();
         } else {
            slot = InventoryUtil.getHotbarItem((Predicate)((stack) -> !(stack.getItem() instanceof BlockItem))).getSlot();
            result[1] = true;
         }

         if (!Managers.INTERACT.startPlacement(slot)) {
            return new boolean[]{false, false};
         } else {
            PlaceInteraction placeInteraction = (new PlaceInteraction.Builder()).pos(data.getPos()).direction(InteractDirection.getInteractDirection(data.getPos(), this.isStrictDirection())).hand(Hand.MAIN_HAND).block(Blocks.RESPAWN_ANCHOR).build();
            if (placeInteraction.getDirection() == null) {
               Managers.INTERACT.endPlacement();
               return result;
            } else {
               Vec3d hitVec = placeInteraction.getInteractVec();
               if ((Boolean)this.interactConfig.getInteractRotate().getValue()) {
                  float[] rots = RotationUtil.getRotationsTo(mc.player.method_33571(), hitVec);
                  Managers.ROTATION.setSilentRotation(new Rotation(rots[0], rots[1]));
               }

               BlockHitResult bhr = new BlockHitResult(placeInteraction.getInteractVec(), placeInteraction.getDirection(), placeInteraction.getPos(), false);
               mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, bhr);
               Managers.INTERACT.endPlacement();
               result[0] = true;
               return result;
            }
         }
      }
   }

   public boolean isStrictDirection() {
      return (Boolean)this.interactConfig.getStrictDirection().getValue();
   }

   @Generated
   public Config<Integer> getTimeout() {
      return this.timeout;
   }

   @Generated
   public Config<Float> getMaxSelfPlace() {
      return this.maxSelfPlace;
   }

   @Generated
   public Config<Float> getMinDamage() {
      return this.minDamage;
   }

   @Generated
   public Config<Void> getPlace() {
      return this.place;
   }

   @Generated
   public Config<Float> getMaxSelfBreak() {
      return this.maxSelfBreak;
   }

   @Generated
   public Config<Float> getMinBreakDamage() {
      return this.minBreakDamage;
   }

   @Generated
   public Config<Void> getExplode() {
      return this.explode;
   }

   @Generated
   public Config<Float> getRangeConfig() {
      return this.rangeConfig;
   }

   @Generated
   public Config<Float> getAnchorRangeConfig() {
      return this.anchorRangeConfig;
   }

   @Generated
   public Config<Boolean> getIgnoreTerrain() {
      return this.ignoreTerrain;
   }

   @Generated
   public Config<Integer> getExtrapolateConfig() {
      return this.extrapolateConfig;
   }

   @Generated
   public AnchorManager getManager() {
      return this.manager;
   }

   @Generated
   public Map<BlockPos, AnchorData> getPlaced() {
      return this.placed;
   }

   @Generated
   public Collection<AnchorData> getLatestData() {
      return this.latestData;
   }
}
