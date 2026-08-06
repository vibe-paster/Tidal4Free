package net.tidal.client.impl.mining;

import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.tidal.client.impl.network.NetworkHandler;

public enum MiningPackets {
   NORMAL {
      public void sendStartPackets(NetworkHandler handler, BlockPos blockPos, Direction direction) {
         handler.sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, blockPos, direction));
         handler.sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, blockPos, direction));
         handler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, blockPos, direction));
         handler.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
      }

      public void sendStopPackets(NetworkHandler handler, BlockPos blockPos, Direction direction) {
         handler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, blockPos, direction));
      }
   },
   GRIM {
      public void sendStartPackets(NetworkHandler handler, BlockPos blockPos, Direction direction) {
         handler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, blockPos, direction));
         handler.sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, blockPos, direction));
         handler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, blockPos, direction));
         handler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, blockPos, direction));
         handler.sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, blockPos, direction));
         handler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, blockPos, direction));
         handler.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
      }

      public void sendStopPackets(NetworkHandler handler, BlockPos blockPos, Direction direction) {
         handler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, blockPos, direction));
         handler.sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, blockPos, direction));
      }
   },
   GRIM_V3 {
      public void sendStartPackets(NetworkHandler handler, BlockPos blockPos, Direction direction) {
         handler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, blockPos, direction));
         handler.sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, blockPos, direction));
         handler.sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, blockPos, direction));
         handler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, blockPos, direction));
         handler.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
         handler.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
         handler.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
      }

      public void sendStopPackets(NetworkHandler handler, BlockPos blockPos, Direction direction) {
         handler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, blockPos, direction));
         handler.sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, blockPos, direction));
      }
   },
   TWO_B_TWO_T {
      public void sendStartPackets(NetworkHandler handler, BlockPos blockPos, Direction direction) {
         handler.sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, blockPos, direction));
         handler.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
      }

      public void sendStopPackets(NetworkHandler handler, BlockPos blockPos, Direction direction) {
         handler.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, blockPos, direction));
      }
   };

   public abstract void sendStartPackets(NetworkHandler var1, BlockPos var2, Direction var3);

   public abstract void sendStopPackets(NetworkHandler var1, BlockPos var2, Direction var3);

   // $FF: synthetic method
   private static MiningPackets[] $values() {
      return new MiningPackets[]{NORMAL, GRIM, GRIM_V3, TWO_B_TWO_T};
   }
}
