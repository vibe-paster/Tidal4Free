package net.tidal.client.impl.module.combat;

import lombok.Generated;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.ConfigGroup;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.math.NanoTimer;
import net.tidal.client.api.math.Timer;
import net.tidal.client.api.module.GuiCategory;
import net.tidal.client.impl.Managers;
import net.tidal.client.impl.ac.AntiCheatMode;
import net.tidal.client.impl.event.WorldEvent;
import net.tidal.client.impl.event.render.RenderWorldEvent;
import net.tidal.client.impl.inventory.ItemSlot;
import net.tidal.client.impl.inventory.SwapHandler;
import net.tidal.client.impl.module.client.AntiCheatModule;
import net.tidal.client.impl.module.client.ThemeModule;
import net.tidal.client.impl.module.impl.CombatModule;
import net.tidal.client.impl.render.BoxRender;
import net.tidal.client.impl.render.Easing;
import net.tidal.client.impl.render.Interpolation;
import net.tidal.client.impl.render.animation.Animation;
import net.tidal.client.impl.rotation.ClientRotationEvent;
import net.tidal.client.impl.rotation.RotateMode;
import net.tidal.client.impl.rotation.Rotation;
import net.tidal.client.impl.rotation.RotationUtil;
import net.tidal.client.util.entity.PlayerUtil;
import org.apache.commons.lang3.mutable.MutableDouble;

public abstract class AuraModule extends CombatModule {
   Config<Float> rangeConfig = (new NumberConfig.Builder("Range")).setDefaultValue(4.0F).setMin(0.5F).setMax(6.0F).setFormat("m").setDescription("The range to attack entities").build();
   Config<Boolean> hitDelay = (new BooleanConfig.Builder("HitDelay")).setDescription("Hits only after attack delay has passed").setDefaultValue(true).build();
   Config<Boolean> multitaskConfig = (new BooleanConfig.Builder("Multitask")).setDescription("Allows you to use items while attacking").setDefaultValue(true).build();
   Config<Boolean> requireWeapon = (new BooleanConfig.Builder("RequireWeapon")).setDescription("Must be holding a weapon to attack").setDefaultValue(false).build();
   Config<Boolean> awaitCrits = (new BooleanConfig.Builder("AwaitCrits")).setDescription("Waits for a crit before attacking when in air").setDefaultValue(false).build();
   Config<Boolean> swingConfig = (new BooleanConfig.Builder("Swing")).setDescription("Swings the hand when attacking").setDefaultValue(true).build();
   Config<RotateMode> rotateConfig;
   Config<Void> targetConfig;
   Config<Boolean> autoSwap;
   Config<Boolean> silentSwap;
   Config<Boolean> swapBack;
   Config<Void> swapConfig;
   Config<Boolean> renderBox;
   Config<Void> renderConfig;
   private final SwapHandler autoSwapHandler;
   private final Timer attackDelayTimer;
   private boolean running;
   private Entity auraTarget;
   private Box targetBox;
   private final Animation fadeAnim;

   protected AuraModule(String name, String description, GuiCategory category) {
      super(name, description, category);
      this.rotateConfig = (new EnumConfig.Builder<RotateMode>("Rotate")).setValues(RotateMode.values()).setDescription("Rotates to the entity before attacking").setDefaultValue(RotateMode.OFF).build();
      this.targetConfig = (new ConfigGroup.Builder("Target")).addAll(this.targetPlayers, this.targetHostiles, this.targetPassives).build();
      this.autoSwap = (new BooleanConfig.Builder("AutoSwap")).setDescription("Automatically swaps to a weapon before attacking").setDefaultValue(false).build();
      this.silentSwap = (new BooleanConfig.Builder("SilentSwap")).setVisibilityDependant(true).setDescription("Swaps to a weapon silently").setVisible(() -> this.autoSwap.getValue()).setDefaultValue(false).build();
      this.swapBack = (new BooleanConfig.Builder("SwapBack")).setVisibilityDependant(true).setDescription("Swaps back after done").setVisible(() -> (Boolean)this.autoSwap.getValue() && !(Boolean)this.silentSwap.getValue()).setDefaultValue(false).build();
      this.swapConfig = (new ConfigGroup.Builder("Swap")).addAll(this.autoSwap, this.silentSwap).build();
      this.renderBox = (new BooleanConfig.Builder("Box")).setDescription("Renders a highlight box around the current target").setDefaultValue(true).build();
      this.renderConfig = (new ConfigGroup.Builder("Render")).addAll(this.renderBox).build();
      this.autoSwapHandler = new SwapHandler();
      this.attackDelayTimer = new NanoTimer();
      this.fadeAnim = new Animation(true, 300.0F);
      this.addListener(WorldEvent.Disconnect.class, (e) -> this.disable());
      this.addListener(ClientRotationEvent.class, this::onClientRotation, 2147483640);
      this.addListener(RenderWorldEvent.Post.class, this::onRenderWorld);
   }

   public String getModuleData() {
      return this.auraTarget != null ? this.auraTarget.method_5477().getString() : super.getModuleData();
   }

   public void onDisable() {
      this.auraTarget = null;
      this.running = false;
   }

   private void onClientRotation(ClientRotationEvent event) {
      this.running = false;
      if (!this.checkNull() && !event.isCanceled() && !mc.player.method_7325()) {
         boolean eating = PlayerUtil.isEatingOrAttemptingToEat(mc.player);
         if (!eating || (Boolean)this.multitaskConfig.getValue() && AntiCheatModule.INSTANCE.getMode() != AntiCheatMode.TWO_B_TWO_T) {
            if (!AutoCrystalModule.INSTANCE.isRunning()) {
               this.auraTarget = this.getAuraTarget();
               if (this.auraTarget != null) {
                  ItemSlot weaponSlot = this.getAuraWeaponSlot();
                  if (weaponSlot == null) {
                     this.auraTarget = null;
                  } else if (!(Boolean)this.requireWeapon.getValue() || Managers.INVENTORY.isHolding(weaponSlot.getItem(), Hand.MAIN_HAND)) {
                     float[] rotations = RotationUtil.getRotationsTo(mc.player.method_33571(), this.auraTarget.getEyePos());
                     Rotation rotation = new Rotation(rotations[0], rotations[1]);
                     if (this.rotateConfig.getValue() == RotateMode.NORMAL) {
                        event.cancel();
                        event.setYaw(rotation.getYaw());
                        event.setPitch(rotation.getPitch());
                     } else if (this.rotateConfig.getValue() == RotateMode.SILENT) {
                        Managers.ROTATION.setSilentRotation(rotation);
                     }

                     this.runAttack(this.auraTarget, weaponSlot);
                     if (this.rotateConfig.getValue() == RotateMode.SILENT) {
                        Managers.ROTATION.resetSilentRotation();
                     }

                  }
               }
            }
         }
      }
   }

   private void onRenderWorld(RenderWorldEvent.Post event) {
      if (this.auraTarget != null) {
         this.targetBox = Interpolation.getEntityRenderBox(this.auraTarget, event.getTickDelta());
      } else {
         this.fadeAnim.setState(false);
      }

      if (this.targetBox != null && (Boolean)this.renderBox.getValue()) {
         this.fadeAnim.setState(this.running);
         double scaledFactor = Easing.SMOOTH_STEP.ease((double)this.attackDelayTimer.getFactor());
         double animFactor = MathHelper.clamp((double)0.5F + scaledFactor, (double)0.0F, (double)1.0F) * this.fadeAnim.getFactor();
         int color = ThemeModule.INSTANCE.getPrimaryColor().getRGB();
         BoxRender.FILL.render(event.getMatrixStack(), this.targetBox, color, (float)animFactor);
      }

   }

   private void runAttack(Entity entity, ItemSlot weaponSlot) {
      PlayerInventory playerInventory = mc.player.method_31548();
      if (weaponSlot.getSlot() != -1) {
         if ((Boolean)this.silentSwap.getValue()) {
            if (!Managers.INVENTORY.startSwap(weaponSlot.getSlot())) {
               return;
            }
         } else if ((Boolean)this.autoSwap.getValue()) {
            this.autoSwapHandler.handleSwaps();
            if (this.autoSwapHandler.canAutoSwap()) {
               Managers.INVENTORY.setSelectedSlot(weaponSlot.getSlot());
            }
         }
      }

      this.running = true;
      ItemStack stack = weaponSlot.getItemStack() == null ? playerInventory.getMainHandStack() : weaponSlot.getItemStack();
      double attackDelay = (double)1.0F / this.getAttackSpeed(stack) * (double)20.0F;
      boolean canCrit = !(Boolean)this.awaitCrits.getValue() || mc.player.method_24828() || mc.player.method_18798().y < (double)0.0F;
      if (this.attackDelayTimer.hasPassed(attackDelay * (double)50.0F) && canCrit) {
         this.attackEntity(entity);
         this.attackDelayTimer.reset();
      }

      if ((Boolean)this.silentSwap.getValue()) {
         Managers.INVENTORY.endSwap();
      }

   }

   public void attackEntity(Entity entity) {
      boolean sprinting = mc.player.method_5624();
      if (sprinting) {
         this.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.STOP_SPRINTING));
      }

      this.sendAttackPackets(entity, (Boolean)this.swingConfig.getValue());
      mc.player.method_7350();
      if (sprinting) {
         this.sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_SPRINTING));
      }

   }

   private double getAttackSpeed(ItemStack itemStack) {
      MutableDouble attackSpeed = new MutableDouble(mc.player.method_45326(EntityAttributes.ATTACK_SPEED));
      AttributeModifiersComponent attributeModifiers = (AttributeModifiersComponent)itemStack.method_57824(DataComponentTypes.ATTRIBUTE_MODIFIERS);
      if (attributeModifiers != null) {
         attributeModifiers.applyModifiers(EquipmentSlot.MAINHAND, (entry, modifier) -> {
            if (entry == EntityAttributes.ATTACK_SPEED) {
               attackSpeed.add(modifier.value());
            }

         });
      }

      return attackSpeed.getValue();
   }

   protected abstract ItemSlot getAuraWeaponSlot();

   private Entity getAuraTarget() {
      Entity target = null;

      for(Entity entity : mc.world.getEntities()) {
         if (!entity.equals(mc.player) && entity.isAlive() && this.isValid(entity)) {
            double dist = mc.player.method_5858(entity);
            if (!(dist > (double)((Float)this.rangeConfig.getValue() * (Float)this.rangeConfig.getValue()))) {
               target = entity;
            }
         }
      }

      return target;
   }

   public boolean isValid(Entity entity) {
      return Managers.SOCIAL.isFriend(entity) ? false : super.isValid(entity);
   }

   @Generated
   public boolean isRunning() {
      return this.running;
   }
}
