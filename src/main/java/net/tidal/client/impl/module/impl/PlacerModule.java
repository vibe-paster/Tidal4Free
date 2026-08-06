package net.tidal.client.impl.module.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.WorldEvent;
import net.tidal.client.impl.event.render.RenderWorldEvent;
import net.tidal.client.impl.interact.InteractDirection;
import net.tidal.client.impl.interact.PlaceInteraction;
import net.tidal.client.impl.module.client.AnimationsModule;
import net.tidal.client.impl.module.client.InteractionsModule;
import net.tidal.client.impl.module.client.ThemeModule;
import net.tidal.client.impl.render.BoxRender;
import net.tidal.client.impl.render.Easing;
import net.tidal.client.impl.render.animation.Animation;
import net.tidal.client.impl.rotation.RotationUtil;

public class PlacerModule extends CombatModule {
   protected final InteractionsModule interactConfig;
   protected final Config<Boolean> bloomConfig;
   protected final List<BlockPos> placements;
   protected final ConcurrentMap<BlockPos, Animation> fadeOutAnimations;
   private PendingPlacement pendingPlacement;
   private static final long EXPAND_INTRO_MS = 200L;

   public PlacerModule(String name, String description, GuiCategory category) {
      this(name, new String[0], description, category);
   }

   public PlacerModule(String name, String[] nameAliases, String description, GuiCategory category) {
      super(name, nameAliases, description, category);
      this.interactConfig = InteractionsModule.INSTANCE;
      this.bloomConfig = (new BooleanConfig.Builder("Bloom")).setDescription("Adds a radiant glow (see Animations > Bloom) around block placement previews").setDefaultValue(true).build();
      this.placements = new ArrayList();
      this.fadeOutAnimations = new ConcurrentHashMap();
      this.addListener(WorldEvent.Disconnect.class, (e) -> this.disable());
      this.addListener(RenderWorldEvent.Post.class, (e) -> this.renderBlockPlacements(e.getMatrixStack()));
   }

   public void onDisable() {
      this.pendingPlacement = null;
   }

   protected boolean requestStagedBlockPlacement(BlockPos placePos, Block block, int slot) {
      if (this.pendingPlacement == null && this.canPlaceBlock(placePos, block)) {
         Direction dir = InteractDirection.getInteractDirection(placePos, (Boolean)this.interactConfig.getStrictDirection().getValue());
         if (dir == null) {
            return false;
         } else {
            Vec3d target = PlaceInteraction.builder().pos(placePos).direction(dir).build().getInteractVec();
            float[] rots = RotationUtil.getRotationsTo(mc.player.method_33571(), target);
            this.pendingPlacement = new PendingPlacement(placePos, block, slot, rots[0], rots[1], false);
            return true;
         }
      } else {
         return false;
      }
   }

   protected float[] getPendingRotation() {
      return this.pendingPlacement != null && !this.pendingPlacement.rotated() ? new float[]{this.pendingPlacement.yaw(), this.pendingPlacement.pitch()} : null;
   }

   protected void markPendingRotationSent() {
      if (this.pendingPlacement != null) {
         this.pendingPlacement = new PendingPlacement(this.pendingPlacement.pos(), this.pendingPlacement.block(), this.pendingPlacement.slot(), this.pendingPlacement.yaw(), this.pendingPlacement.pitch(), true);
      }

   }

   protected boolean tickPendingPlacement() {
      if (this.pendingPlacement != null && this.pendingPlacement.rotated()) {
         PendingPlacement p = this.pendingPlacement;
         this.pendingPlacement = null;
         return this.runSingleBlockPlacement(p.pos(), p.block(), p.slot());
      } else {
         return false;
      }
   }

   protected boolean hasPendingPlacement() {
      return this.pendingPlacement != null;
   }

   protected boolean placeBlock(BlockPos placePos, Block block) {
      return this.placeBlock(placePos, block, !(Boolean)this.interactConfig.getNoGlitchBlocks().getValue(), (Boolean)this.interactConfig.getStrictDirection().getValue());
   }

   protected boolean placeBlock(BlockPos placePos, Block block, boolean clientInteract, boolean strictDir) {
      Direction direction = InteractDirection.getInteractDirection(placePos, strictDir);
      if (direction == null) {
         return false;
      } else {
         PlaceInteraction placeInteraction = PlaceInteraction.builder().pos(placePos).direction(direction).hand(Hand.MAIN_HAND).block(block).clientInteract(clientInteract).build();
         boolean result = Managers.INTERACT.placeBlock(placeInteraction);
         if (result) {
            this.fadeOutAnimations.put(placePos, new Animation(true, 500.0F));
         }

         return result;
      }
   }

   protected boolean runSingleBlockPlacement(BlockPos placePos, Block block, int slot) {
      if (this.canPlaceBlock(placePos, block) && Managers.INTERACT.startPlacement(slot)) {
         boolean result = this.placeBlock(placePos, block);
         Managers.INTERACT.endPlacement();
         return result;
      } else {
         return false;
      }
   }

   protected boolean placeBlockDirect(BlockPos placePos, Block block) {
      Direction direction = InteractDirection.getInteractDirection(placePos, (Boolean)this.interactConfig.getStrictDirection().getValue());
      if (direction == null) {
         return false;
      } else {
         PlaceInteraction placeInteraction = PlaceInteraction.builder().pos(placePos).direction(direction).hand(Hand.MAIN_HAND).block(block).clientInteract(!(Boolean)this.interactConfig.getNoGlitchBlocks().getValue()).build();
         boolean result = Managers.INTERACT.placeBlockDirect(placeInteraction);
         if (result) {
            this.fadeOutAnimations.put(placePos, new Animation(true, 500.0F));
         }

         return result;
      }
   }

   protected boolean runSingleBlockPlacementDirect(BlockPos placePos, Block block, int slot) {
      if (this.canPlaceBlock(placePos, block) && Managers.INTERACT.startPlacement(slot)) {
         boolean result = this.placeBlockDirect(placePos, block);
         Managers.INTERACT.endPlacement();
         return result;
      } else {
         return false;
      }
   }

   protected boolean placeBlockOffhandDirect(BlockPos placePos, Block block) {
      Direction direction = InteractDirection.getInteractDirection(placePos, (Boolean)this.interactConfig.getStrictDirection().getValue());
      if (direction == null) {
         return false;
      } else {
         PlaceInteraction placeInteraction = PlaceInteraction.builder().pos(placePos).direction(direction).hand(Hand.MAIN_HAND).block(block).clientInteract(!(Boolean)this.interactConfig.getNoGlitchBlocks().getValue()).offhandSwap(true).build();
         boolean result = Managers.INTERACT.placeBlockDirect(placeInteraction);
         if (result) {
            this.fadeOutAnimations.put(placePos, new Animation(true, 500.0F));
         }

         return result;
      }
   }

   protected boolean runSingleBlockPlacementOffhandDirect(BlockPos placePos, Block block, int slot) {
      if (this.canPlaceBlock(placePos, block) && Managers.INTERACT.startPlacement(slot)) {
         boolean result = this.placeBlockOffhandDirect(placePos, block);
         Managers.INTERACT.endPlacement();
         return result;
      } else {
         return false;
      }
   }

   protected void createPlacementsFromPositions(Block block, Collection<BlockPos> posList, double range) {
      this.placements.clear();
      if (!posList.isEmpty()) {
         for(BlockPos blockPos : posList) {
            double dist = mc.player.method_5707(blockPos.toCenterPos());
            if (!(dist > range * range) && this.canPlaceBlock(blockPos, block)) {
               this.placements.add(blockPos);
            }
         }

      }
   }

   public void renderBlockPlacements(MatrixStack matrixStack) {
      AnimationsModule.PlacementMode mode = AnimationsModule.INSTANCE.getPlacementMode();

      for(Map.Entry<BlockPos, Animation> animations : this.fadeOutAnimations.entrySet()) {
         Animation animation = (Animation)animations.getValue();
         if (animation.getFactor() <= 0.01) {
            this.fadeOutAnimations.remove(animations.getKey());
         } else {
            animation.setState(false);
            BlockPos blockPos = (BlockPos)animations.getKey();
            int color = ThemeModule.INSTANCE.getPrimaryColor().getRGB();
            float opacity = (float)(mode == AnimationsModule.PlacementMode.FLASH ? Easing.EXPO_OUT.ease(animation.getFactor()) : Easing.SMOOTH_STEP.ease(animation.getFactor()));
            Box box = mode == AnimationsModule.PlacementMode.EXPAND ? this.expandedBox(blockPos, animation) : new Box(blockPos);
            BoxRender.FILL.render(matrixStack, box, color, opacity);
            if ((Boolean)this.bloomConfig.getValue()) {
               Managers.BLOOM.glowBox(matrixStack, box, color);
            }
         }
      }

   }

   private Box expandedBox(BlockPos blockPos, Animation animation) {
      long introElapsed = (long)(((double)1.0F - animation.getLinearFactor()) * (double)animation.getLength());
      double scale = introElapsed >= 200L ? (double)1.0F : Easing.BACK_OUT.ease((double)introElapsed / (double)200.0F);
      return Box.of(blockPos.toCenterPos(), scale, scale, scale);
   }

   protected void fakePlace(BlockPos blockPos, BlockState blockState) {
      MinecraftServer server = mc.getServer();
      if (server != null) {
         Managers.INTERACT.playBlockPlaceSound(blockPos, blockState);
         server.execute(() -> {
            ServerWorld world = server.getWorld(mc.world.method_27983());
            if (world != null) {
               world.method_8652(blockPos, blockState, 11);
            }
         });
         this.fadeOutAnimations.put(blockPos, new Animation(true, 500.0F));
      }
   }

   protected boolean canPlaceBlock(BlockPos blockPos, Block block) {
      return mc.world.method_8320(blockPos).method_45474() && Managers.INTERACT.canPlaceBlock(blockPos, block) && InteractDirection.getInteractDirection(blockPos, (Boolean)this.interactConfig.getStrictDirection().getValue()) != null;
   }

   private static record PendingPlacement(BlockPos pos, Block block, int slot, float yaw, float pitch, boolean rotated) {
   }
}
