package net.tidal.client.impl.module.combat;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.ConfigGroup;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.ac.AntiCheatMode;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.impl.interact.PlaceInteraction;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.client.impl.module.client.AntiCheatModule;
import net.tidal.client.impl.module.client.InteractionsModule;
import net.tidal.client.impl.module.combat.util.PhaseUtil;
import net.tidal.client.impl.module.impl.CombatModule;
import net.tidal.client.util.entity.PlayerUtil;
import net.tidal.client.util.world.WorldUtil;
import net.tidal.eventbus.annotation.EventListener;

public class AntiCrystalModule extends CombatModule {
   public static AntiCrystalModule INSTANCE;
   Config<Float> fireworkRange = (new NumberConfig.Builder("Range")).setMin(1.0F).setMax(6.0F).setDefaultValue(4.0F).setFormat("m").setDescription("Range to fire denial rockets").build();
   Config<Void> fireworkConfig;
   private static final long FIREWORK_REDEPLOY_COOLDOWN_MS = 500L;
   private final Map<BlockPos, Long> fireworkDeployedAt;

   public AntiCrystalModule() {
      super("AntiCrystal", "Denies crystal placements as they're set up", GuiCategory.COMBAT);
      this.fireworkConfig = (new ConfigGroup.Builder("Firework")).addAll(this.fireworkRange).setDescription("Fires a rocket into a gap the instant it's mined next to you (while not phased), denying the crystal placement that gap was opened for").build();
      this.fireworkDeployedAt = new ConcurrentHashMap();
      INSTANCE = this;
   }

   public void onEnable() {
      this.fireworkDeployedAt.clear();
   }

   @EventListener
   public void onPacketInbound(PacketEvent.Inbound event) {
      if (!this.checkNull()) {
         Packet var3 = event.getPacket();
         if (var3 instanceof BlockUpdateS2CPacket) {
            BlockUpdateS2CPacket packet = (BlockUpdateS2CPacket)var3;
            if (packet.getState().method_26215()) {
               BlockPos pos = packet.getPos().toImmutable();
               if (!PhaseUtil.isInsideBlock(mc.player) && this.isAdjacentToPlayer(pos)) {
                  this.fireAt(pos);
                  return;
               }

               return;
            }
         }

      }
   }

   private boolean isAdjacentToPlayer(BlockPos pos) {
      Box box = mc.player.method_5829();
      int feetY = MathHelper.floor(box.minY);
      if (pos.method_10264() != feetY && pos.method_10264() != feetY + 1) {
         return false;
      } else {
         int minX = MathHelper.floor(box.minX);
         int maxX = MathHelper.ceil(box.maxX) - 1;
         int minZ = MathHelper.floor(box.minZ);
         int maxZ = MathHelper.ceil(box.maxZ) - 1;
         int x = pos.method_10263();
         int z = pos.method_10260();
         boolean withinRing = x >= minX - 1 && x <= maxX + 1 && z >= minZ - 1 && z <= maxZ + 1;
         boolean insideFootprint = x >= minX && x <= maxX && z >= minZ && z <= maxZ;
         return withinRing && !insideFootprint;
      }
   }

   private void fireAt(BlockPos pos) {
      if (!(mc.player.method_5707(pos.toCenterPos()) > (double)((Float)this.fireworkRange.getValue() * (Float)this.fireworkRange.getValue()))) {
         if (!mc.world.method_8320(pos.down()).method_45474() && this.isFullBlock(pos.up())) {
            if (!this.hasLiveFireworkAt(pos)) {
               long now = System.currentTimeMillis();
               Long deployedAt = (Long)this.fireworkDeployedAt.get(pos);
               if (deployedAt == null || now - deployedAt >= 500L) {
                  int fireworkSlot = InventoryUtil.getHotbarItem(Items.FIREWORK_ROCKET).getSlot();
                  if (fireworkSlot != -1) {
                     boolean deferForEating = PlayerUtil.isEatingOrAttemptingToEat(mc.player) && AntiCheatModule.INSTANCE.getMode() == AntiCheatMode.TWO_B_TWO_T;
                     if (!deferForEating) {
                        if (this.useFirework(pos, fireworkSlot)) {
                           this.fireworkDeployedAt.put(pos, now);
                        }

                     }
                  }
               }
            }
         }
      }
   }

   private boolean isFullBlock(BlockPos pos) {
      return Block.isShapeFullCube(mc.world.method_8320(pos).method_26220(mc.world, pos));
   }

   private boolean hasLiveFireworkAt(BlockPos pos) {
      Box box = new Box((double)pos.method_10263() + 0.2, (double)pos.method_10264(), (double)pos.method_10260() + 0.2, (double)pos.method_10263() + 0.8, (double)pos.method_10264() + (double)4.0F, (double)pos.method_10260() + 0.8);
      return !WorldUtil.collectEntitiesInBox(FireworkRocketEntity.class, box, (Predicate)null).isEmpty();
   }

   private Vec3d fireworkHit(BlockPos pos) {
      Vec3d player = mc.player.method_19538();
      double x = (double)pos.method_10263() + (player.x >= (double)pos.method_10263() + (double)0.5F ? 0.15 : 0.85);
      double z = (double)pos.method_10260() + (player.z >= (double)pos.method_10260() + (double)0.5F ? 0.15 : 0.85);
      return new Vec3d(x, (double)pos.method_10264(), z);
   }

   private boolean useFirework(BlockPos pos, int fireworkSlot) {
      if (!Managers.INTERACT.startPlacement(fireworkSlot)) {
         return false;
      } else {
         PlaceInteraction interaction = PlaceInteraction.builder().pos(pos).block(Blocks.AIR).direction(Direction.UP).hand(Hand.MAIN_HAND).clientInteract(!(Boolean)InteractionsModule.INSTANCE.getNoGlitchBlocks().getValue()).build();
         interaction.setCustomHitVec(this.fireworkHit(pos));
         boolean result = Managers.INTERACT.placeBlock(interaction);
         Managers.INTERACT.endPlacement();
         return result;
      }
   }
}
