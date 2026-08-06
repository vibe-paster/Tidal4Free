package net.tidal.client.impl.module.hud;

import java.awt.Color;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Formatting;
import net.tidal.client.api.config.BooleanConfig;
import net.tidal.client.api.config.Config;
import net.tidal.client.api.config.EnumConfig;
import net.tidal.client.impl.event.LoadingEvent;
import net.tidal.client.impl.module.impl.hud.DynamicEntry;
import net.tidal.client.impl.module.impl.hud.DynamicHudModule;
import net.tidal.client.impl.render.ColorUtil;
import net.tidal.eventbus.annotation.EventListener;

public class PotionsHudModule extends DynamicHudModule {
   Config<PotionColors> potionColors;
   Config<Boolean> potionIcons;
   Config<IconFacing> potionIconFacing;
   private final Map<StatusEffect, String> nameMap;

   public PotionsHudModule() {
      super("Potions", "Displays the status effects the local player has", 80, 80);
      this.potionColors = (new EnumConfig.Builder<PotionColors>("Color")).setValues(PotionsHudModule.PotionColors.values()).setDescription("The potion colors in hud").setDefaultValue(PotionsHudModule.PotionColors.DEFAULT).build();
      this.potionIcons = (new BooleanConfig.Builder("Icons")).setDescription("Shows the potion icon").setDefaultValue(false).build();
      this.potionIconFacing = (new EnumConfig.Builder<IconFacing>("Facing")).setValues(PotionsHudModule.IconFacing.values()).setDefaultValue(PotionsHudModule.IconFacing.LEFT).setDescription("Which side of the text the icon renders on").setVisible(() -> this.potionIcons.getValue()).build();
      this.nameMap = new HashMap();
   }

   public void onEnable() {
   }

   @EventListener
   public void onFinishedLoading(LoadingEvent.Finished event) {
      this.loadEntries();
   }

   public void loadEntries() {
      for(StatusEffect effect : Registries.STATUS_EFFECT) {
         RegistryEntry<StatusEffect> entry = Registries.STATUS_EFFECT.getEntry(effect);
         this.getHudEntries().add(new DynamicPotionEntry(this, entry, mc.getStatusEffectSpriteManager().getSprite(entry), () -> this.decorate(entry, effect), () -> mc.player != null && mc.player.method_6059(entry), () -> this.getPotionColor(entry, effect)));
      }

   }

   public void onDisable() {
   }

   public void sortEntries() {
      this.getHudEntries().sort(Comparator.comparing((entry) -> (String)entry.getText().get()));
   }

   public float getHitboxPaddingLeft() {
      return (Boolean)this.potionIcons.getValue() && this.potionIconFacing.getValue() == PotionsHudModule.IconFacing.LEFT ? 13.0F : 0.0F;
   }

   public float getHitboxPaddingRight() {
      return (Boolean)this.potionIcons.getValue() && this.potionIconFacing.getValue() == PotionsHudModule.IconFacing.RIGHT ? 13.0F : 0.0F;
   }

   public String decorate(RegistryEntry<StatusEffect> entry, StatusEffect effect) {
      if (mc.player.method_6112(entry) != null) {
         StatusEffectInstance instance = mc.player.method_6112(entry);
         String var10000 = effect.getName().getString();
         String decorated = var10000 + (instance.getAmplifier() > 0 ? " " + (instance.getAmplifier() + 1) : "") + " " + String.valueOf(Formatting.WHITE) + this.getPotionDuration(instance);
         this.nameMap.put(effect, decorated);
         return decorated;
      } else {
         String str = (String)this.nameMap.get(effect);
         return str == null ? effect.getName().getString() : str;
      }
   }

   private String getPotionDuration(StatusEffectInstance instance) {
      if (instance.isInfinite()) {
         return "*:*";
      } else {
         int duration = instance.getDuration();
         int mins = duration / 1200;
         int sec = duration % 1200 / 20;
         return mins + ":" + String.valueOf(sec < 10 ? "0" + sec : sec);
      }
   }

   public int getPotionColor(RegistryEntry<StatusEffect> entry, StatusEffect effect) {
      if (this.potionColors.getValue() == PotionsHudModule.PotionColors.DEFAULT) {
         return effect.getColor();
      } else if (this.potionColors.getValue() == PotionsHudModule.PotionColors.THEME) {
         return -2;
      } else {
         String id = entry.getIdAsString();
         int var10000;
         switch (id.replace("minecraft:", "")) {
            case "speed" -> var10000 = 8171462;
            case "slowness" -> var10000 = 5926017;
            case "haste" -> var10000 = 14270531;
            case "mining_fatigue" -> var10000 = 4866583;
            case "strength" -> var10000 = 9643043;
            case "instant_health" -> var10000 = 16262179;
            case "instant_damage" -> var10000 = 4393481;
            case "jump_boost" -> var10000 = 2293580;
            case "nausea" -> var10000 = 5578058;
            case "regeneration" -> var10000 = 13458603;
            case "resistance" -> var10000 = 10044730;
            case "fire_resistance" -> var10000 = 14981690;
            case "water_breathing" -> var10000 = 3035801;
            case "invisibility" -> var10000 = 8356754;
            case "blindness" -> var10000 = 2039587;
            case "night_vision" -> var10000 = 2039713;
            case "hunger" -> var10000 = 5797459;
            case "weakness" -> var10000 = 4738376;
            case "poison" -> var10000 = 5149489;
            case "wither" -> var10000 = 3484199;
            case "health_boost" -> var10000 = 16284963;
            case "absorption" -> var10000 = 2445989;
            case "saturation" -> var10000 = 16262179;
            case "glowing" -> var10000 = 9740385;
            case "levitation" -> var10000 = 13565951;
            case "luck" -> var10000 = 3381504;
            case "unluck" -> var10000 = 12624973;
            default -> var10000 = effect.getColor();
         }

         return var10000;
      }
   }

   private class DynamicPotionEntry extends DynamicEntry {
      private final RegistryEntry<StatusEffect> effect;
      private final Sprite sprite;
      private final Supplier<Integer> color;

      public DynamicPotionEntry(DynamicHudModule mod, RegistryEntry<StatusEffect> effect, Sprite sprite, Supplier<String> text, Supplier<Boolean> drawing, Supplier<Integer> color) {
         super(mod, text, drawing);
         this.effect = effect;
         this.sprite = sprite;
         this.color = color;
      }

      public void drawText(DrawContext context, String string, float x, float y) {
         MatrixStack matrices = context.getMatrices();
         StatusEffectInstance instance = PotionsHudModule.mc.player != null ? PotionsHudModule.mc.player.method_6112(this.effect) : null;
         if (this.sprite != null && (Boolean)PotionsHudModule.this.potionIcons.getValue() && (instance == null || instance.shouldShowIcon())) {
            matrices.push();
            float iconX = PotionsHudModule.this.potionIconFacing.getValue() == PotionsHudModule.IconFacing.RIGHT ? x + (float)this.getModule().getTextWidth(string) + 1.5F : x - 12.5F;
            matrices.translate(iconX, y - 2.5F, 0.0F);
            context.drawSpriteStretched(RenderLayer::getGuiTextured, this.sprite, 0, 0, 11, 11);
            matrices.pop();
         }

         int c = (Integer)this.color.get();
         if (c == -2) {
            this.getModule().drawTextTransparency(matrices, string, x, y, (float)this.yAnimation.getFactor());
         } else {
            c = ColorUtil.withTransparency(new Color(c), 1.0F);
            this.getModule().drawTextTransparency(matrices, string, x, y, c, (float)this.yAnimation.getFactor());
         }
      }
   }

   private static enum PotionColors {
      DEFAULT,
      OLD,
      THEME;

      // $FF: synthetic method
      private static PotionColors[] $values() {
         return new PotionColors[]{DEFAULT, OLD, THEME};
      }
   }

   private static enum IconFacing {
      LEFT,
      RIGHT;

      // $FF: synthetic method
      private static IconFacing[] $values() {
         return new IconFacing[]{LEFT, RIGHT};
      }
   }
}
