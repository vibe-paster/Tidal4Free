package net.tidal.client.impl.module.client;

import lombok.Generated;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.NumberConfig;
import net.tidal.client.api.module.Concurrent;
import net.tidal.client.api.module.GuiCategory;

public class InteractionsModule extends Concurrent {
   public static InteractionsModule INSTANCE;
   Config<Boolean> multiTask = (new BooleanConfig.Builder("Multitask")).setDescription("Allow using items while interacting").setDefaultValue(true).build();
   Config<Boolean> interactRotate = (new BooleanConfig.Builder("Rotate")).setDescription("Rotates to face before interacting").setDefaultValue(false).build();
   Config<Boolean> noGlitchBlocks = (new BooleanConfig.Builder("NoGlitchBlocks")).setDescription("Only spawns blocks when server confirms").setDefaultValue(true).build();
   Config<Boolean> attackCrystals = (new BooleanConfig.Builder("AttackCrystal")).setDescription("Attacks crystals blocking placements").setDefaultValue(false).build();
   Config<Boolean> strictDirection = (new BooleanConfig.Builder("StrictDirection")).setDescription("Only places on visible faces").setDefaultValue(false).build();
   Config<Boolean> simulation = (new BooleanConfig.Builder("Simulate")).setDescription("Simulates a block placement to prevent movement flags").setDefaultValue(false).build();
   Config<Integer> bptConfig = (new NumberConfig.Builder("InteractsPer")).setMin(1).setMax(100).setDefaultValue(2).setDescription("The max interactions per interval").build();
   Config<Boolean> intervalMode = (new BooleanConfig.Builder("UseThreshold")).setDescription("Limits the placements by interval instead of tick").setDefaultValue(false).build();
   Config<Integer> interactInterval = (new NumberConfig.Builder("Interval")).setMin(50).setMax(1000).setDefaultValue(100).setFormat("ms").setDescription("The interval between interactions").setVisible(() -> this.intervalMode.getValue()).build();
   Config<Integer> interactDelay = (new NumberConfig.Builder("Delay")).setMin(0).setMax(1000).setDefaultValue(100).setFormat("ms").setDescription("The delay between interactions").build();
   Config<Integer> interactAttempts = (new NumberConfig.Builder("Limit")).setMin(0).setMax(100).setDefaultValue(20).setDescription("Max attempts to interact on blocks").build();

   public InteractionsModule() {
      super("Interactions", "Manages world interactions", GuiCategory.CLIENT);
      INSTANCE = this;
   }

   @Generated
   public Config<Boolean> getMultiTask() {
      return this.multiTask;
   }

   @Generated
   public Config<Boolean> getInteractRotate() {
      return this.interactRotate;
   }

   @Generated
   public Config<Boolean> getNoGlitchBlocks() {
      return this.noGlitchBlocks;
   }

   @Generated
   public Config<Boolean> getAttackCrystals() {
      return this.attackCrystals;
   }

   @Generated
   public Config<Boolean> getStrictDirection() {
      return this.strictDirection;
   }

   @Generated
   public Config<Boolean> getSimulation() {
      return this.simulation;
   }

   @Generated
   public Config<Integer> getBptConfig() {
      return this.bptConfig;
   }

   @Generated
   public Config<Boolean> getIntervalMode() {
      return this.intervalMode;
   }

   @Generated
   public Config<Integer> getInteractInterval() {
      return this.interactInterval;
   }

   @Generated
   public Config<Integer> getInteractDelay() {
      return this.interactDelay;
   }

   @Generated
   public Config<Integer> getInteractAttempts() {
      return this.interactAttempts;
   }
}
