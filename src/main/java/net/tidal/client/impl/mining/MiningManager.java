package net.tidal.client.impl.mining;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockBreakingProgressS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.tidal.client.api.GenericFeature;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.WorldEvent;
import net.tidal.client.impl.event.entity.EntityDeathEvent;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.util.item.EnchantUtil;
import net.tidal.eventbus.EventBus;
import net.tidal.eventbus.annotation.EventListener;

public class MiningManager extends GenericFeature {
   private final ConcurrentMap<BlockPos, MiningData> miningBlocks = new ConcurrentHashMap();
   private final ItemStack maxPickaxeStack;

   public MiningManager() {
      super("Mining");
      this.maxPickaxeStack = new ItemStack(Items.NETHERITE_PICKAXE);
      EventBus.INSTANCE.subscribe(this);
   }

   @EventListener
   public void onWorldDisconnect(WorldEvent.Disconnect event) {
      this.miningBlocks.clear();
   }

   @EventListener
   public void onEntityDeath(EntityDeathEvent event) {
      if (event.getEntity() == mc.player) {
         this.miningBlocks.clear();
      }

   }

   @EventListener
   public void onTick(TickEvent.Pre event) {
      if (!this.checkNull()) {
         this.maxPickaxeStack.addEnchantment(EnchantUtil.getEntry(Enchantments.EFFICIENCY), 5);

         for(MiningData data : this.miningBlocks.values()) {
            if (!(data.getSquaredDistanceTo() > (double)36.0F) && !data.isBlockMined() && !data.hasMinedFor(40)) {
               data.tickDelta();
            } else {
               this.miningBlocks.remove(data.getBlockPos());
            }
         }

      }
   }

   @EventListener
   public void onPacketInbound(PacketEvent.Inbound event) {
      if (!this.checkNull()) {
         Packet var3 = event.getPacket();
         if (var3 instanceof BlockBreakingProgressS2CPacket) {
            BlockBreakingProgressS2CPacket packet = (BlockBreakingProgressS2CPacket)var3;
            if (this.miningBlocks.containsKey(packet.getPos())) {
               return;
            }

            Entity entity = mc.world.method_8469(packet.getEntityId());
            if (!(entity instanceof PlayerEntity)) {
               return;
            }

            PlayerEntity playerEntity = (PlayerEntity)entity;
            MiningData data = MiningData.builder().blockPos(packet.getPos()).direction(Direction.UP).maxProgress(1.0F).player(playerEntity).miningStack(this.maxPickaxeStack).build();
            if (mc.player.method_5707(data.getBlockPos().toCenterPos()) > (double)144.0F) {
               return;
            }

            long count = (long)this.getMiningCount(playerEntity);
            if (count >= 2L) {
               for(Map.Entry<BlockPos, MiningData> entry : this.miningBlocks.entrySet()) {
                  if (((MiningData)entry.getValue()).getPlayer().equals(playerEntity)) {
                     this.miningBlocks.remove(entry.getKey());
                     break;
                  }
               }
            }

            this.miningBlocks.put(packet.getPos(), data);
         }

      }
   }

   public MiningData getData(BlockPos pos) {
      return (MiningData)this.miningBlocks.get(pos);
   }

   public int getMiningCount(PlayerEntity playerEntity) {
      int count = 0;

      for(MiningData data : this.miningBlocks.values()) {
         if (data.getPlayer().equals(playerEntity)) {
            ++count;
            if (count >= 2) {
               break;
            }
         }
      }

      return count;
   }

   public float getMiningDamage(BlockPos blockPos) {
      MiningData data = (MiningData)this.miningBlocks.get(blockPos);
      return data != null ? data.getBlockDamage() : 0.0F;
   }

   public float getMiningProgress(BlockPos blockPos) {
      MiningData data = (MiningData)this.miningBlocks.get(blockPos);
      return data != null ? data.getBlockDamage() / data.getMaxProgress() : 0.0F;
   }

   public Collection<MiningData> getMiningBlocks() {
      return this.miningBlocks.values();
   }
}
