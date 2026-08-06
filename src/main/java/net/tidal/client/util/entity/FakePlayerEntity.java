package net.tidal.client.util.entity;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.player.PlayerEntity;
import net.tidal.client.impl.Managers;

public class FakePlayerEntity extends OtherClientPlayerEntity {
   public static final UUID FAKE_UUID = UUID.fromString("8667ba71-b85a-4004-af54-457a9734eed7");
   public static final AtomicInteger CURRENT_ID = new AtomicInteger(1000000);
   private final PlayerEntity player;

   public FakePlayerEntity(PlayerEntity player, String name) {
      super(MinecraftClient.getInstance().world, new GameProfile(FAKE_UUID, name));
      this.player = player;
      this.field_6012 = 100;
      this.method_5719(player);
      this.field_6241 = player.field_6241;
      this.field_6283 = player.field_6283;
      this.field_42108.setSpeed(player.field_42108.getSpeed());
      Byte playerModel = (Byte)player.method_5841().get(PlayerEntity.PLAYER_MODEL_PARTS);
      this.field_6011.set(PlayerEntity.PLAYER_MODEL_PARTS, playerModel);
      this.method_6127().setFrom(player.method_6127());
      this.method_5660(player.method_5715());
      this.method_5796(player.method_5681());
      this.method_18380(player.method_18376());
      this.method_6033(player.method_6032());
      this.method_31548().clone(player.getInventory());
      this.method_5838(CURRENT_ID.incrementAndGet());
   }

   public FakePlayerEntity(PlayerEntity player) {
      this(player, player.method_5477().getString());
   }

   public boolean method_5805() {
      return true;
   }

   public boolean method_29504() {
      return false;
   }

   public void spawnPlayer() {
      this.method_31482();
      MinecraftClient.getInstance().world.addEntity(this);
   }

   public void despawnPlayer() {
      MinecraftClient.getInstance().world.removeEntity(this.method_5628(), RemovalReason.DISCARDED);
      this.method_31745(RemovalReason.DISCARDED);
      Managers.TOTEM.clearTotems(this);
   }

   @Generated
   public PlayerEntity getPlayer() {
      return this.player;
   }
}
