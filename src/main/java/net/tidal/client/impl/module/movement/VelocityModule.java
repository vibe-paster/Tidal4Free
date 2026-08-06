package net.tidal.client.impl.module.movement;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.Optional;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.ConfigGroup;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.math.NanoTimer;
import net.tidal.client.api.math.Timer;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.ac.AntiCheatMode;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.entity.PushEvent;
import net.tidal.client.impl.event.network.ExplosionEvent;
import net.tidal.client.impl.event.network.PacketEvent;
import net.tidal.client.impl.event.network.PushOutOfBlocksEvent;
import net.tidal.client.impl.imixin.IEntityVelocityUpdateS2CPacket;
import net.tidal.client.impl.imixin.IExplosionS2CPacket;
import net.tidal.client.impl.module.client.AntiCheatModule;
import net.tidal.client.impl.module.combat.util.PhaseUtil;
import net.tidal.client.impl.rotation.Rotation;
import net.tidal.client.util.input.InputUtil;
import net.tidal.client.util.text.Formatter;
import net.tidal.eventbus.annotation.EventListener;

public class VelocityModule extends Toggleable {
   Config<Boolean> cancelKnockback = (new BooleanConfig.Builder("Knockback")).setDescription("Cancels player knockback").setDefaultValue(true).build();
   Config<Boolean> cancelExplosion = (new BooleanConfig.Builder("Explosion")).setDescription("Cancels explosion knockback").setDefaultValue(true).build();
   Config<VelocityMode> modeConfig;
   Config<Boolean> onlyInBlocksConfig;
   Config<Boolean> noPushEntitiesConfig;
   Config<Boolean> noPushBlocksConfig;
   Config<Boolean> noPushLiquidsConfig;
   Config<Void> noPushGroup;
   Config<Boolean> fishhookConfig;
   Config<Integer> horizontalConfig;
   Config<Integer> verticalConfig;
   Config<Boolean> concealConfig;
   Config<Boolean> inverseConfig;
   private boolean concealVelocity;
   private final Timer grimCooldownTimer;
   private final Deque<Long> grimSyncTimestamps;
   private static final float NCP_MIN_RETAIN_PERCENT = 5.0F;

   public VelocityModule() {
      super("Velocity", new String[]{"AntiKB"}, "Prevents player knockback", GuiCategory.MOVEMENT);
      this.modeConfig = (new EnumConfig.Builder<VelocityMode>("Mode")).setValues(VelocityModule.VelocityMode.values()).setDescription("The bypass mode for anti knockback").setDefaultValue(VelocityModule.VelocityMode.NORMAL).build();
      this.onlyInBlocksConfig = (new BooleanConfig.Builder("OnlyBlocks")).setDescription("Only cancels knockback while phasing inside a block").setDefaultValue(false).build();
      this.noPushEntitiesConfig = (new BooleanConfig.Builder("Entities")).setDescription("Prevents getting pushed by other entities").setDefaultValue(false).build();
      this.noPushBlocksConfig = (new BooleanConfig.Builder("Blocks")).setDescription("Prevents being pushed out of blocks").setDefaultValue(false).build();
      this.noPushLiquidsConfig = (new BooleanConfig.Builder("Liquid")).setDescription("Prevents getting pushed by liquids").setDefaultValue(false).build();
      this.noPushGroup = (new ConfigGroup.Builder("NoPush")).addAll(this.noPushEntitiesConfig, this.noPushBlocksConfig, this.noPushLiquidsConfig).build();
      this.fishhookConfig = (new BooleanConfig.Builder("NoFishhook")).setDescription("Prevents getting knocked back by fishing hooks").setDefaultValue(false).build();
      this.horizontalConfig = (new NumberConfig.Builder("Horizontal")).setDefaultValue(0).setMin(0).setMax(100).setFormat("%").setVisible(() -> this.modeConfig.getValue() == VelocityModule.VelocityMode.NORMAL).setDescription("The horizontal velocity reduction").build();
      this.verticalConfig = (new NumberConfig.Builder("Vertical")).setDefaultValue(0).setMin(0).setMax(100).setFormat("%").setVisible(() -> this.modeConfig.getValue() == VelocityModule.VelocityMode.NORMAL).setDescription("The vertical velocity reduction").build();
      this.concealConfig = (new BooleanConfig.Builder("Conceal")).setDescription("Prevents excessive lagbacks on servers with strict movement anticheats").setVisible(() -> this.modeConfig.getValue() == VelocityModule.VelocityMode.NORMAL).setDefaultValue(false).build();
      this.inverseConfig = (new BooleanConfig.Builder("Inverse")).setDescription("Flips the sign of horizontal knockback instead of just scaling it").setVisible(() -> this.modeConfig.getValue() == VelocityModule.VelocityMode.NORMAL).setDefaultValue(false).build();
      this.grimCooldownTimer = new NanoTimer();
      this.grimSyncTimestamps = new ArrayDeque();
   }

   private float effectiveHorizontal() {
      float v = (float)(Integer)this.horizontalConfig.getValue();
      return AntiCheatModule.INSTANCE.getMode() == AntiCheatMode.NCP ? Math.max(v, 5.0F) : v;
   }

   private float effectiveVertical() {
      float v = (float)(Integer)this.verticalConfig.getValue();
      return AntiCheatModule.INSTANCE.getMode() == AntiCheatMode.NCP ? Math.max(v, 5.0F) : v;
   }

   public String getModuleData() {
      return this.modeConfig.getValue() == VelocityModule.VelocityMode.NORMAL ? String.format("H:%s%%, V:%s%%", DECIMAL.format(this.horizontalConfig.getValue()), DECIMAL.format(this.verticalConfig.getValue())) : Formatter.formatEnum(this.modeConfig.getValue());
   }

   public void onDisable() {
      this.concealVelocity = false;
      this.grimSyncTimestamps.clear();
   }

   @EventListener
   public void onPacketInbound(PacketEvent.Inbound event) {
      if (!this.checkNull()) {
         if (!(Boolean)this.onlyInBlocksConfig.getValue() || PhaseUtil.isInsideBlock(mc.player)) {
            switch (((VelocityMode)this.modeConfig.getValue()).ordinal()) {
               case 0 -> this.handleNormal(event);
               case 1 -> this.handleWalls(event);
               case 2 -> this.handleGrim(event);
            }

            Packet var3 = event.getPacket();
            if (var3 instanceof EntityStatusS2CPacket) {
               EntityStatusS2CPacket packet = (EntityStatusS2CPacket)var3;
               if (packet.getStatus() == 31 && (Boolean)this.fishhookConfig.getValue()) {
                  Entity entity = packet.getEntity(mc.world);
                  if (entity instanceof FishingBobberEntity) {
                     FishingBobberEntity hook = (FishingBobberEntity)entity;
                     if (hook.getHookedEntity() == mc.player) {
                        event.cancel();
                     }
                  }
               }
            }

         }
      }
   }

   private void handleNormal(PacketEvent.Inbound event) {
      if (event.getPacket() instanceof PlayerPositionLookS2CPacket && (Boolean)this.concealConfig.getValue()) {
         this.concealVelocity = true;
      }

      if ((Boolean)this.cancelKnockback.getValue()) {
         Packet var3 = event.getPacket();
         if (var3 instanceof EntityVelocityUpdateS2CPacket) {
            EntityVelocityUpdateS2CPacket packet = (EntityVelocityUpdateS2CPacket)var3;
            if (packet.getEntityId() == mc.player.method_5628()) {
               if (this.concealVelocity && packet.getVelocityX() == (double)0.0F && packet.getVelocityY() == (double)0.0F && packet.getVelocityZ() == (double)0.0F) {
                  this.concealVelocity = false;
                  return;
               }

               if (this.effectiveHorizontal() == 0.0F && this.effectiveVertical() == 0.0F) {
                  event.cancel();
                  return;
               }

               float horizontalSign = (Boolean)this.inverseConfig.getValue() ? -1.0F : 1.0F;
               ((IEntityVelocityUpdateS2CPacket)packet).setX((int)(packet.getVelocityX() * (double)8000.0F * ((double)this.effectiveHorizontal() / (double)100.0F) * (double)horizontalSign));
               ((IEntityVelocityUpdateS2CPacket)packet).setY((int)(packet.getVelocityY() * (double)8000.0F * ((double)this.effectiveVertical() / (double)100.0F)));
               ((IEntityVelocityUpdateS2CPacket)packet).setZ((int)(packet.getVelocityZ() * (double)8000.0F * ((double)this.effectiveHorizontal() / (double)100.0F) * (double)horizontalSign));
            }
         }
      }

      if ((Boolean)this.cancelExplosion.getValue()) {
         Packet var7 = event.getPacket();
         if (var7 instanceof ExplosionS2CPacket) {
            ExplosionS2CPacket packet = (ExplosionS2CPacket)var7;
            float horizontalSign = (Boolean)this.inverseConfig.getValue() ? -1.0F : 1.0F;
            Vec3d velocity = (Vec3d)packet.playerKnockback().orElse(Vec3d.ZERO);
            ((IExplosionS2CPacket)event.getPacket()).setPlayerKnockback(Optional.of(new Vec3d(velocity.x * (double)(this.effectiveHorizontal() / 100.0F) * (double)horizontalSign, velocity.y * (double)(this.effectiveVertical() / 100.0F), velocity.z * (double)(this.effectiveHorizontal() / 100.0F) * (double)horizontalSign)));
         }
      }

   }

   private void handleWalls(PacketEvent.Inbound event) {
      boolean phased = PhaseUtil.isFullyPhased(mc.player) || this.isCollidingWithEntities();
      Packet noInput = event.getPacket();
      if (noInput instanceof EntityDamageS2CPacket packet) {
         if (packet.entityId() == mc.player.method_5628()) {
            if (phased) {
               PlayerInput noInput = new PlayerInput(false, false, false, false, false, false, false);
               this.sendPacket(new PlayerInputC2SPacket(noInput));
               this.sendPacket(new PlayerInputC2SPacket(InputUtil.inputSprinting(noInput, true)));
            }

            return;
         }
      }

      if (phased) {
         if ((Boolean)this.cancelKnockback.getValue()) {
            noInput = event.getPacket();
            if (noInput instanceof EntityVelocityUpdateS2CPacket) {
               EntityVelocityUpdateS2CPacket packet = (EntityVelocityUpdateS2CPacket)noInput;
               if (packet.getEntityId() == mc.player.method_5628()) {
                  event.cancel();
               }
            }
         }

         if ((Boolean)this.cancelExplosion.getValue() && event.getPacket() instanceof ExplosionS2CPacket) {
            ((IExplosionS2CPacket)event.getPacket()).setPlayerKnockback(Optional.of(Vec3d.ZERO));
         }

      }
   }

   private boolean isCollidingWithEntities() {
      return !mc.world.method_8335(mc.player, mc.player.method_5829()).isEmpty();
   }

   private void handleGrim(PacketEvent.Inbound event) {
      if (event.getPacket() instanceof PlayerPositionLookS2CPacket) {
         this.grimSyncTimestamps.add(System.currentTimeMillis());
      }

      if (!this.shouldAllowRealKnockback()) {
         if ((Boolean)this.cancelKnockback.getValue()) {
            Packet var3 = event.getPacket();
            if (var3 instanceof EntityVelocityUpdateS2CPacket) {
               EntityVelocityUpdateS2CPacket packet = (EntityVelocityUpdateS2CPacket)var3;
               if (packet.getEntityId() == mc.player.method_5628()) {
                  event.cancel();
               }
            }
         }

         if ((Boolean)this.cancelExplosion.getValue()) {
            Packet var5 = event.getPacket();
            if (var5 instanceof ExplosionS2CPacket) {
               ExplosionS2CPacket packet = (ExplosionS2CPacket)var5;
               if (packet.playerKnockback().isPresent()) {
                  ((IExplosionS2CPacket)event.getPacket()).setPlayerKnockback(Optional.of(Vec3d.ZERO));
               }
            }
         }

      }
   }

   private boolean shouldAllowRealKnockback() {
      if (!mc.player.method_6128() && !this.isStandingInCobweb()) {
         return !this.grimCooldownTimer.hasPassed(200) ? true : PhaseUtil.intersectingBlocks(mc.player.method_5829()).isEmpty();
      } else {
         return true;
      }
   }

   private boolean isStandingInCobweb() {
      return mc.world.method_29546(mc.player.method_5829()).anyMatch((state) -> state.method_27852(Blocks.COBWEB));
   }

   private void tickGrim() {
      if (mc.player.field_6012 > 20 && !this.shouldAllowRealKnockback()) {
         long now = System.currentTimeMillis();
         this.grimSyncTimestamps.removeIf((timestamp) -> now - timestamp > 1000L);
         if (this.grimSyncTimestamps.size() > 2) {
            this.grimCooldownTimer.reset();
            this.grimSyncTimestamps.clear();
         } else {
            this.resyncGrimPosition();
         }
      }
   }

   private void resyncGrimPosition() {
      BlockPos anchor = (BlockPos)PhaseUtil.intersectingBlocks(mc.player.method_5829()).stream().max(Comparator.comparingDouble(this::phasedOverlapScore)).orElse((Object)null);
      if (anchor != null) {
         Rotation serverRotation = Managers.ROTATION.getServerRotation();
         this.sendPacket(new PlayerMoveC2SPacket.Full(mc.player.method_23317(), mc.player.method_23318(), mc.player.method_23321(), serverRotation.getYaw(), serverRotation.getPitch(), mc.player.method_24828(), mc.player.field_5976));
         this.sendPacket(new PlayerActionC2SPacket(Action.STOP_DESTROY_BLOCK, anchor, Direction.DOWN));
      }
   }

   private double phasedOverlapScore(BlockPos pos) {
      return mc.player.method_5829().intersection(new Box(pos)).getAverageSideLength();
   }

   @EventListener
   public void onTick(TickEvent.Post event) {
      if (!this.checkNull() && this.modeConfig.getValue() == VelocityModule.VelocityMode.GRIM_V2) {
         this.tickGrim();
      }
   }

   @EventListener
   public void onExplosion(ExplosionEvent event) {
      if ((Boolean)this.cancelExplosion.getValue()) {
         if (this.shouldCancelExplosions()) {
            event.cancel();
            if (mc.isInSingleplayer()) {
               event.setPlayerVelocity(Vec3d.ZERO);
            }
         } else if (this.modeConfig.getValue() == VelocityModule.VelocityMode.NORMAL) {
            float horizontalSign = (Boolean)this.inverseConfig.getValue() ? -1.0F : 1.0F;
            Vec3d knockback = event.getPlayerVelocity();
            double e = knockback.x * (double)(this.effectiveHorizontal() / 100.0F) * (double)horizontalSign;
            double f = knockback.y * (double)(this.effectiveVertical() / 100.0F);
            double g = knockback.z * (double)(this.effectiveHorizontal() / 100.0F) * (double)horizontalSign;
            event.cancel();
            event.setPlayerVelocity(new Vec3d(e, f, g));
         }

      }
   }

   @EventListener
   public void onPushOutOfBlocks(PushOutOfBlocksEvent event) {
      if ((Boolean)this.noPushBlocksConfig.getValue()) {
         event.cancel();
      }

   }

   @EventListener
   public void onPushEntity(PushEvent.Entity event) {
      if ((Boolean)this.noPushEntitiesConfig.getValue()) {
         event.cancel();
      }

   }

   @EventListener
   public void onPushLiquid(PushEvent.Liquid event) {
      if ((Boolean)this.noPushLiquidsConfig.getValue()) {
         event.cancel();
      }

   }

   private boolean shouldCancelExplosions() {
      boolean var10000;
      switch (((VelocityMode)this.modeConfig.getValue()).ordinal()) {
         case 0 -> var10000 = this.effectiveHorizontal() == 0.0F && this.effectiveVertical() == 0.0F;
         case 1 -> var10000 = PhaseUtil.isInsideBlock(mc.player);
         case 2 -> var10000 = !this.shouldAllowRealKnockback();
         default -> throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   private static enum VelocityMode {
      NORMAL,
      WALLS,
      GRIM_V2;

      // $FF: synthetic method
      private static VelocityMode[] $values() {
         return new VelocityMode[]{NORMAL, WALLS, GRIM_V2};
      }
   }
}
