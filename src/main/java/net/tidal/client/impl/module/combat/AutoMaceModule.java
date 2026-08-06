package net.tidal.client.impl.module.combat;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.api.module.Toggleable;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.event.TickEvent;
import net.tidal.client.impl.event.entity.player.TravelEvent;
import net.tidal.client.impl.inventory.InventoryUtil;
import net.tidal.client.impl.inventory.ItemSlot;
import net.tidal.client.impl.inventory.SilentSwapType;
import net.tidal.client.impl.rotation.RotateMode;
import net.tidal.client.impl.rotation.Rotation;
import net.tidal.client.impl.rotation.RotationUtil;
import net.tidal.client.mixin.network.packet.c2s.AccessorPlayerInteractC2SPacket;
import net.tidal.eventbus.annotation.EventListener;

public class AutoMaceModule extends Toggleable {
   public static AutoMaceModule INSTANCE;
   Config<Float> targetRange = (new NumberConfig.Builder("TargetRange")).setMin(2.0F).setMax(30.0F).setDefaultValue(10.0F).setFormat("m").setDescription("Range to acquire a target").build();
   Config<Double> height = (new NumberConfig.Builder("Height")).setMin((double)3.0F).setMax((double)40.0F).setDefaultValue((double)15.0F).setFormat("m").setDescription("Height to fly above the target before diving").build();
   Config<Double> flySpeed = (new NumberConfig.Builder("FlySpeed")).setMin(0.2).setMax((double)5.0F).setDefaultValue((double)1.5F).setDescription("Speed while ascending/returning").build();
   Config<Float> attackRange = (new NumberConfig.Builder("AttackRange")).setMin(1.0F).setMax(6.0F).setDefaultValue(4.0F).setFormat("m").setDescription("Range to swing the mace once diving").build();
   Config<Float> minFallDistance = (new NumberConfig.Builder("MinFall")).setMin(0.0F).setMax(15.0F).setDefaultValue(3.0F).setFormat("m").setDescription("Minimum fall distance before attacking").build();
   Config<RotateMode> rotateConfig;
   Config<Boolean> swingConfig;
   private static final String ROTATION_ID = "AutoMace";
   private static final int CHEST_SLOT = 6;
   private static final int MAX_DIVE_TICKS = 100;
   private MaceState state;
   private PlayerEntity target;
   private boolean hasAttacked;
   private int diveTicks;

   public AutoMaceModule() {
      super("AutoMace", "Dives from above and smash-attacks with a mace, then flies back up", GuiCategory.COMBAT);
      this.rotateConfig = (new EnumConfig.Builder<RotateMode>("Rotate")).setValues(RotateMode.values()).setDefaultValue(RotateMode.NORMAL).setDescription("How to rotate toward the target while diving").build();
      this.swingConfig = (new BooleanConfig.Builder("Swing")).setDescription("Swings the hand when attacking").setDefaultValue(true).build();
      this.state = AutoMaceModule.MaceState.INACTIVE;
      INSTANCE = this;
   }

   public void onDisable() {
      this.recover();
      this.state = AutoMaceModule.MaceState.INACTIVE;
      this.target = null;
      Managers.ROTATION.releaseMotionRotation("AutoMace");
   }

   @EventListener(
      priority = 2147483634
   )
   public void onTick(TickEvent.Pre event) {
      if (!this.checkNull() && !mc.player.method_7325()) {
         if (this.state == AutoMaceModule.MaceState.INACTIVE) {
            this.target = this.acquireTarget();
         } else if (this.target == null || !this.target.method_5805() || this.target.method_31481()) {
            this.abort();
            return;
         }

         if (this.target != null) {
            if (this.state == AutoMaceModule.MaceState.INACTIVE) {
               if (!this.hasRequiredGear()) {
                  return;
               }

               this.state = AutoMaceModule.MaceState.ASCENDING;
            }

            switch (this.state.ordinal()) {
               case 1 -> this.tickAscending();
               case 2 -> this.tickDiving();
            }

         }
      }
   }

   @EventListener
   public void onTravelPre(TravelEvent.Pre event) {
      if (this.state == AutoMaceModule.MaceState.ASCENDING && !this.checkNull() && this.target != null && mc.player.method_6128()) {
         event.cancel();
         Vec3d hoverPoint = new Vec3d(this.target.method_23317(), this.target.method_23318() + (Double)this.height.getValue(), this.target.method_23321());
         Vec3d toHover = hoverPoint.subtract(mc.player.method_19538());
         Vec3d velocity = toHover.lengthSquared() < (double)0.25F ? Vec3d.ZERO : toHover.normalize().multiply((Double)this.flySpeed.getValue());
         mc.player.method_18799(velocity);
         mc.player.method_5784(MovementType.SELF, velocity);
      }
   }

   private void abort() {
      this.recover();
      this.state = AutoMaceModule.MaceState.INACTIVE;
      this.target = null;
      Managers.ROTATION.releaseMotionRotation("AutoMace");
   }

   private PlayerEntity acquireTarget() {
      return Managers.TARGETING.hasTarget() ? Managers.TARGETING.getTarget() : Managers.TARGETING.getClosestTarget((Float)this.targetRange.getValue());
   }

   private boolean hasRequiredGear() {
      return InventoryUtil.getItemSlot(Items.ELYTRA, SilentSwapType.INVENTORY) != -1 && AutoArmorModule.INSTANCE.findArmor(EquipmentSlot.CHEST) != -1 && InventoryUtil.getItem(Items.MACE).getSlot() != -1;
   }

   private void tickAscending() {
      this.equipElytra();
      if (!mc.player.method_6128()) {
         this.launchGlide();
      } else {
         double hoverY = this.target.method_23318() + (Double)this.height.getValue();
         if (mc.player.method_23318() >= hoverY - (double)0.5F) {
            this.equipChestplate();
            this.state = AutoMaceModule.MaceState.DIVING;
            this.diveTicks = 0;
            this.hasAttacked = false;
         }

      }
   }

   private void tickDiving() {
      ++this.diveTicks;
      this.updateDiveRotation();
      float fallDistance = Managers.FALL_DIST.getFallDistance();
      double distSq = mc.player.method_5858(this.target);
      if (!this.hasAttacked && distSq <= (double)((Float)this.attackRange.getValue() * (Float)this.attackRange.getValue()) && fallDistance >= (Float)this.minFallDistance.getValue()) {
         this.attackTarget();
         this.hasAttacked = true;
      }

      if (this.hasAttacked || mc.player.method_24828() || this.diveTicks > 100) {
         Managers.ROTATION.releaseMotionRotation("AutoMace");
         this.equipElytra();
         this.launchGlide();
         this.state = AutoMaceModule.MaceState.ASCENDING;
         this.hasAttacked = false;
      }

   }

   private void updateDiveRotation() {
      float[] rotations = RotationUtil.getRotationsTo(mc.player.method_33571(), this.target.method_33571());
      switch ((RotateMode)this.rotateConfig.getValue()) {
         case NORMAL:
            Managers.ROTATION.requestMotionRotation("AutoMace", rotations[0], rotations[1]);
            break;
         case SILENT:
            Managers.ROTATION.setSilentRotation(new Rotation(rotations[0], rotations[1]));
         case OFF:
      }

   }

   private void attackTarget() {
      ItemSlot maceSlot = InventoryUtil.getItem(Items.MACE);
      if (maceSlot.getSlot() != -1 && Managers.INVENTORY.startSwap(maceSlot.getSlot())) {
         boolean sprinting = mc.player.method_5624();
         if (sprinting) {
            this.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.STOP_SPRINTING));
         }

         this.sendAttackPackets(this.target, (Boolean)this.swingConfig.getValue());
         mc.player.method_7350();
         if (sprinting) {
            this.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_SPRINTING));
         }

         Managers.INVENTORY.endSwap();
      }
   }

   private void sendAttackPackets(Entity entity, boolean swing) {
      boolean sneaking = mc.player.method_5715();
      this.sendPacket(AccessorPlayerInteractC2SPacket.invokeInit(entity.method_5628(), sneaking, PlayerInteractEntityC2SPacket.ATTACK));
      if (swing) {
         mc.player.method_6104(Hand.MAIN_HAND);
      } else {
         this.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
      }

   }

   private void launchGlide() {
      if (mc.player.method_24828()) {
         mc.player.method_6043();
         Vec3d vel = mc.player.method_18798();
         mc.player.method_18800(vel.x, vel.y + 0.2, vel.z);
      }

      this.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
      mc.player.method_23669();
   }

   private void recover() {
      if (mc.player != null) {
         this.equipElytra();
         if (!mc.player.method_6128() && !mc.player.method_24828()) {
            this.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
            mc.player.method_23669();
         }

      }
   }

   private void equipElytra() {
      if (!mc.player.method_6118(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
         int slot = InventoryUtil.getItemSlot(Items.ELYTRA, SilentSwapType.INVENTORY);
         if (slot != -1) {
            Managers.INVENTORY.swap(slot, 6);
         }
      }
   }

   private void equipChestplate() {
      int slot = AutoArmorModule.INSTANCE.findArmor(EquipmentSlot.CHEST);
      if (slot != -1) {
         Managers.INVENTORY.swap(slot, 6);
         mc.player.method_23670();
      }
   }

   private static enum MaceState {
      INACTIVE,
      ASCENDING,
      DIVING;

      // $FF: synthetic method
      private static MaceState[] $values() {
         return new MaceState[]{INACTIVE, ASCENDING, DIVING};
      }
   }
}
